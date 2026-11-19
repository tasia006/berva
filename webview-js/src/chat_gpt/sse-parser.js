// Создаём объект для хранения сообщения.
function createCapture(message, startedAt) {
  return {
    messageId: message.id,
    startedAt,

    channel: message.channel,

    parts: Array.isArray(message.content?.parts)
      ? message.content.parts.map(part =>
          typeof part === "string" ? part : ""
        )
      : [""],

    status: message.status,
    endTurn: message.end_turn === true,
    completed: false,
  };
}


// Применяем изменение к сохранённому сообщению.
function applyPatch(capture, patch) {
  if (!capture || !patch) return;

  // Проверяем, относится ли изменение к части текста.
  const contentMatch = patch.p?.match(
    /^\/message\/content\/parts\/(\d+)$/
  );

  if (
    contentMatch &&
    typeof patch.v === "string"
  ) {
    const index = Number(contentMatch[1]);

    if (patch.o === "append") {
      capture.parts[index] =
        (capture.parts[index] || "") + patch.v;

    } else if (
      patch.o === "replace" ||
      patch.o === "add"
    ) {
      capture.parts[index] = patch.v;
    }
  }

  // Обновляем статус сообщения.
  if (patch.p === "/message/status") {
    capture.status = patch.v;
  }

  // Обновляем признак завершения хода.
  if (
    patch.p === "/message/end_turn" &&
    patch.v === true
  ) {
    capture.endTurn = true;
  }
}


// Преобразуем собранное сообщение в готовый результат.
function finishCapture(capture, reason, onCapture) {
  if (!capture || capture.completed) return;

  // Защищаемся от повторной финализации.
  capture.completed = true;

  const text = capture.parts.join("");

  if (!text.trim()) {
    console.warn("[GPT Capture] Финальный текст пустой");
    return;
  }

  const result = {
    messageId: capture.messageId,
    channel: capture.channel,
    text,

    latencyMs: Math.round(
      performance.now() - capture.startedAt
    ),

    completionReason: reason,
  };

  // Сохраняем последний результат глобально.
  window.__GPTCaptureLatest = result;

  console.log("[GPT Capture] Ответ получен!");
  console.log("Текст:", result.text);
  console.log("Длина текста:", result.text.length);
  console.log("Время генерации:", result.latencyMs, "мс");
  console.log("Результат целиком:", result);

  // Позже здесь можно подключить передачу результата в Kotlin.
  if (typeof onCapture === "function") {
    try {
      onCapture(result);
    } catch (error) {
      console.error(
        "[GPT Capture] Ошибка обработки готового результата:",
        error
      );
    }
  }
}


// Создаём обработчик SSE-событий для конкретного запроса.
export function createEventHandler(startedAt, options = {}) {
  let capture = null;

  return function handleEvent(event) {

    // Проверяем, не завершился ли поток.
    if (event.data === "[DONE]") {
      finishCapture(capture, "DONE", options.onCapture);
      return;
    }

    // Получаем данные события.
    let data;

    try {
      data = JSON.parse(event.data);
    } catch {
      return;
    }

    // Нас интересуют только delta-события.
    if (event.type !== "delta") return;

    // Проверяем, появилось ли новое сообщение ассистента.
    const message = data?.v?.message;

    if (
      message?.author?.role === "assistant" &&
      message?.channel === "final"
    ) {
      // Не создаём объект заново для уже известного сообщения.
      if (
        !capture ||
        capture.messageId !== message.id
      ) {
        capture = createCapture(
          message,
          startedAt
        );

        console.log(
          "[GPT Capture] Найден финальный ответ:",
          message.id
        );
      }
    }

    // Обрабатываем массив изменений.
    if (Array.isArray(data?.v)) {
      for (const patch of data.v) {
        applyPatch(capture, patch);
      }
    }

    // Обрабатываем одиночное изменение.
    else if (
      typeof data?.p === "string" &&
      data?.o
    ) {
      applyPatch(capture, data);
    }
  };
}