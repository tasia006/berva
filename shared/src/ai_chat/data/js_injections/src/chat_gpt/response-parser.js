export async function parseResponseStream(response, options) {
  if (!response.body) {
    throw new Error("Response body is missing");
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder();

  let buffer = "";

  try {
    while (true) {
//    value is a piece of datd, done - bool if the flow is over
      const { value, done } = await reader.read();

// if done, exit the loop
      if (done) {
        break;
      }

// adding decoded data to the buffer
      buffer += decoder.decode(value, {
        stream: true,
      });

      let match;

// regex symbols like \n\n mean the end of some piece of data, e.g.: buffer = 'data: {"text": "hello"}\n\ndata: {"text": "world"}\n\n'
      while ((match = /\r\n\r\n|\n\n|\r\r/.exec(buffer)) !== null) {

//      we take the first piece (from 0 to index where it matches the regex)
        const rawEvent = buffer.slice(0, match.index);

//      we clean the buffer from what we read
        buffer = buffer.slice(match.index + match[0].length);

        const event = parseSSEEvent(rawEvent);

        if (event) {
          options.onEvent(event);
        }
      }
    }

//     finishing decoding of the bytes left
    buffer += decoder.decode();

//  processing the last event if there is one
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

// cleaning up from possible line break
  const lines = rawEvent
    .replace(/\r\n/g, "\n")
    .replace(/\r/g, "\n")
    .split("\n");

// according to the SSE specification if event type was not specified, it's "message" by the default
  let eventType = "message";

//  here we put all the data pieces
  const dataLines = [];

  for (const line of lines) {
//  if string starts with the ":" it's a comment and should be skipped. same for an empty string
    if (line.startsWith(":") || line === "") {
      continue;
    }

// every string in SSE is key-value
    const separatorIndex = line.indexOf(":");

//  everything before the colon is a field name
    const field = separatorIndex === -1 ? line : line.slice(0, separatorIndex);

// everything after - the value
    let value = separatorIndex === -1 ? "" : line.slice(separatorIndex + 1);

// SSE standart requires to put a space after a colon, so we skip it
    if (value.startsWith(" ")) {
      value = value.slice(1);
    }

// if there's an event type we change the default one
    if (field === "event") {
      eventType = value;
    }

// adding a string to the array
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
