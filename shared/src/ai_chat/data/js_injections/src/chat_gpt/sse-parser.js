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

// creating an object to hold the message
function createCapture(message, startedAt) {
  return {
    messageId: message.id,
    modelSlug: message.metadata?.model_slug || null,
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

// applying changes to the message saved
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

  // updating message status
  if (path === "/message/status") {
      capture.status = value;
      return;
    }

  // updating the indication of the end of a move
  if (path === "/message/end_turn" && value === true) {
    capture.endTurn = true;
  }
}


// converting built message to the result
function finishCapture(capture, reason, onCapture, options = {}) {
  if (!capture || capture.completed) return;

  capture.completed = true;

  const text = capture.parts.join("");

  if (!text.trim()) {
    console.warn("[GPT Capture] Final text is empty");
    return;
  }

  const result = {
    messageId: capture.messageId,
    modelSlug: capture.modelSlug,
    channel: capture.channel,
    text,

    latencyMs: Math.round(
      performance.now() - capture.startedAt
    ),

    completionReason: reason,
  };

//  saving the newest result globally
  window.__GPTCaptureLatest = result;

  if (options.debug || window.__BERVA_DEBUG__) {
    console.log("[GPT Capture] Response received!");
  }

  if (typeof onCapture === "function") {
    try {
      onCapture(result);
    } catch (error) {
      console.error(
        "[GPT Capture] Error processing capture result:",
        error
      );
    }
  }
}


// creating an SSE-event processor for the specific request
export function createEventHandler(startedAt, options = {}) {
  let capture = null;

  const decode = deltaDecoder();

  return function handleEvent(event) {

//    checking if the flow is over
    if (event.data === "[DONE]") {
      finishCapture(capture, "DONE", options.onCapture, options);
      return;
    }

//  we only need delta events
    if (event.type !== "delta") return;

//    we recieve event data
    let data;

    try {
          data = JSON.parse(event.data);
        } catch (error) {
          if (options.debug) {
            console.warn(
              "[GPT Capture] Failed to parse delta event:",
              event.data
            );
          }
          return;
        }

    const operations = decode(data);

    for (const operation of operations) {

//       is there any new message from ai?
      const message = operation.value?.message;

      if (
        message?.author?.role === "assistant" &&
        message?.channel === "final" &&
        (!capture || capture.messageId !== message.id)
      ) {
        capture = createCapture(message, startedAt);

        if (options.debug || window.__BERVA_DEBUG__) {
          console.log("[GPT Capture] Response received!");
        }

        continue;
      }

      applyOperation(capture, operation);
    }
  };
}