const PART_PATH = /^\/message\/content\/parts\/(\d+)$/;


function deltaDecoder() {
  let path = "";
  let op = "";

  function decode(raw, out = []) {
    if (!raw || typeof raw !== "object") return out;

    if (typeof raw.p === "string") path = raw.p;
    if (typeof raw.o === "string") op = raw.o;

    if (Array.isArray(raw.v)) {
      for (const nested of raw.v) decode(nested, out);
      return out;
    }

    if (!("v" in raw)) return out;

    out.push({ path, op, value: raw.v });
    return out;
  }

  return decode;
}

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
function applyOperation(capture, { path, op, value }) {
  if (!capture) return;

  const contentMatch = PART_PATH.exec(path);

  if (contentMatch && typeof value === "string") {
    const index = Number(contentMatch[1]);

    if (op === "append") {
      capture.parts[index] = (capture.parts[index] ?? "") + value;
    } else if (op === "replace" || op === "add") {
      capture.parts[index] = value;
    }
    return;
  }

  // Обновляем статус сообщения.
  if (path === "/message/status") {
      capture.status = value;
      return;
    }

  // Обновляем признак завершения хода.
  if (path === "/message/end_turn" && value === true) {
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

  const decode = deltaDecoder();

  return function handleEvent(event) {

    // Проверяем, не завершился ли поток.
    if (event.data === "[DONE]") {
      finishCapture(capture, "DONE", options.onCapture);
      return;
    }

    // Нас интересуют только delta-события.
    if (event.type !== "delta") return;

    // Получаем данные события.
    let data;

    try {
          data = JSON.parse(event.data);
        } catch (error) {
          // Не глотаем молча: потерянное событие = потерянный текст.
          if (options.debug) {
            console.warn(
              "[GPT Capture] Не удалось разобрать delta-событие:",
              event.data
            );
          }
          return;
        }

    const operations = decode(data);

    for (const operation of operations) {

      // Появилось новое сообщение ассистента?
      const message = operation.value?.message;

      if (
        message?.author?.role === "assistant" &&
        message?.channel === "final" &&
        (!capture || capture.messageId !== message.id)
      ) {
        capture = createCapture(message, startedAt);

        console.log(
          "[GPT Capture] Найден финальный ответ:",
          message.id
        );
        continue;
      }

      applyOperation(capture, operation);
    }
  };
}