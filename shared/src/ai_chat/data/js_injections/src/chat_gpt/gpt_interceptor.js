import { getRequestInfo } from "./request-info.js";
import { parseResponseStream } from "./response-parser.js";
import { createEventHandler } from "./sse-parser.js";

// to later pass mistakes to kotlin
function reportError(code, message, error = null) {
  console.error(`[GPTJS] ${code}: ${message}`, error || "");
}

export function initGPTInterceptor(options = {}) {
//  "use strict";
  const SCRIPT_VERSION = 1;
  const DEBUG = Boolean(window.__BERVA_DEBUG__);

  const onResponseComplete = options.onResponseComplete;
  const onRequestStart = options.onRequestStart;


// logging
  function log(...args) {
    if (DEBUG) {
      console.log("[GPTCaptureJS]", ...args);
    }
  }

  log("script launched. version:", SCRIPT_VERSION);

// if the interceptor is already installed we do nothing
  if (window.__GPTCaptureFetchInstalled === true) {
    log("fetch interceptor is already installed");
    return;
  }

// saving original fetcj to a variable
  const originalFetch = window.fetch;

  if (typeof originalFetch !== "function") {
    reportError("FETCH_NOT_AVAILABLE", "Fetch API wasn't found");
    return;
  }

// overriding fetch
  window.fetch = function (...args) {
    let info = null;

    try {
//    args contains relative address (like /backend-api/f/conversation, [0])
//    and request parameters like { method: "POST", body: "...", [1}
      info = getRequestInfo(args, {
//      location.href contains the full address of the current page
        pageUrl: location.href,
        now: () => performance.now(),
      });
    } catch (e) {
      reportError("REQUEST_INFO_FAILED", "failed to parse request info", e);
    }

    const responsePromise = originalFetch.apply(this, args);

// if request doesn't fit the parameters just return responsePromise
    if (!info) {
      return responsePromise;
    }

    if (typeof onRequestStart === "function") {
          try {
            info.meta = onRequestStart();
          } catch (e) {
            log("error at onRequestStart:", e);
          }
        }

      let responseCopy;

      try {
        responseCopy = response.clone();
      } catch (error) {
        reportError("RESPONSE_CLONE_FAILED", "failed to create answer copy", error);
        return response;
      }

      const handleEvent = createEventHandler(info.startedAt, {
              onCapture: (result) => {
                if (typeof onResponseComplete === "function") {
                  onResponseComplete({
                    ...result,
                    meta: info.meta
                  });
                }
              },
      });

      parseResponseStream(responseCopy, {
        onEvent: handleEvent,
      }).catch((error) => {
        reportError("RESPONSE_PARSING_FAILED", "failed at processing the response", error);
      });

      return response;
    });
  };

  window.__GPTCaptureFetchInstalled = true;

  log("fetch interceptor successfully installed");
}
