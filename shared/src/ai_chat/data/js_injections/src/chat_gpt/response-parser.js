export async function parseResponseStream(response, options) {
  if (!response.body) {
    throw new Error("Тело ответа отсутствует");
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder();

  let buffer = "";

  try {
    while (true) {
//    value - кусок данных, done - bool завершен ли поток
      const { value, done } = await reader.read();

// если завершён выходим из цикла
      if (done) {
        break;
      }

// добавляем в буфер декодированные данные
      buffer += decoder.decode(value, {
        stream: true,
      });

      let match;

// символы в regex типа \n\n означают конец некоторого куска данных, прим.: buffer = 'data: {"text": "Привет"}\n\ndata: {"text": "мир"}\n\n'
      while ((match = /\r\n\r\n|\n\n|\r\r/.exec(buffer)) !== null) {

//      берём первый кусочек (от 0 до индекса на которм совпадение с regex)
        const rawEvent = buffer.slice(0, match.index);

//      очищаем буфер от того что уже прочитали
        buffer = buffer.slice(match.index + match[0].length);

        const event = parseSSEEvent(rawEvent);

        if (event) {
          options.onEvent(event);
        }
      }
    }

    // Завершаем декодирование оставшихся байтов
    buffer += decoder.decode();

    // Обрабатываем последнее событие, если оно осталось
    if (buffer.trim()) {
      const event = parseSSEEvent(buffer);

      if (event) {
        options.onEvent(event);
      }
    }
  } catch (error) {
    await reader.cancel(error).catch(() => {});
    throw error;
  } finally {
    reader.releaseLock();
  }
}

function parseSSEEvent(rawEvent) {

// очищаем от разных возможных переносов
  const lines = rawEvent
    .replace(/\r\n/g, "\n")
    .replace(/\r/g, "\n")
    .split("\n");

// по спецификации SSE если тип события явно не указан, он по умолчанию равен "message"
  let eventType = "message";

//  сюда будем складывать все куски данных
  const dataLines = [];

  for (const line of lines) {
//  если строка начинается с ":" это комментарий от сервера, пропускаем, если пустая строка - тоже
    if (line.startsWith(":") || line === "") {
      continue;
    }

// каждая строчка в SSE устроена по принципу Ключ: Значение
    const separatorIndex = line.indexOf(":");

//  всё, что до двоеточия - название поля
    const field = separatorIndex === -1 ? line : line.slice(0, separatorIndex);

// всё что после - само значение
    let value = separatorIndex === -1 ? "" : line.slice(separatorIndex + 1);

// стандарт SSE требует ставить пробел после двоеточия, пропускаем
    if (value.startsWith(" ")) {
      value = value.slice(1);
    }

// если есть тип события - меняем дефолтный
    if (field === "event") {
      eventType = value;
    }

// добавляем строку в массив
    if (field === "data") {
      dataLines.push(value);
    }
  }

  if (dataLines.length === 0) {
    return null;
  }

  return {
    type: eventType,
    data: dataLines.join("\n"),
  };
}
