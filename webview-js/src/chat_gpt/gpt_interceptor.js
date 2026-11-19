import { getRequestInfo } from "./request-info.js";
import { parseResponseStream } from "./response-parser.js";
import { createEventHandler } from "./sse-parser.js";

// для ошибок, чтобы не нарушать работу гпт и потом передавать в котлин
function reportError(code, message, error = null) {
  console.error(`[GPTJS] ${code}: ${message}`, error || "");

  // Позже здесь появится передача события в Kotlin.
}

export function initGPTInterceptor(options = {}) {
  "use strict";
  const SCRIPT_VERSION = 1;
  const DEBUG = true;

  const onResponseComplete = options.onResponseComplete;
  const onRequestStart = options.onRequestStart;


// логирование
  function log(...args) {
    if (DEBUG) {
      console.log("[GPTCaptureJS]", ...args);
    }
  }

  log("Скрипт запущен. Версия:", SCRIPT_VERSION);

// если перехватчик уже установлен то ничего не делаем
  if (window.__GPTCaptureFetchInstalled === true) {
    log("Перехватчик fetch уже установлен");
    return;
  }

// сохраняем оригинальный фетч в переменную
  const originalFetch = window.fetch;

  if (typeof originalFetch !== "function") {
    reportError("FETCH_NOT_AVAILABLE", "Fetch API не найден");
    return;
  }

// переопределяем фетч
  window.fetch = function (...args) {
    let info = null;

    try {
//    args содержит относительный адрес (типа /backend-api/f/conversation, [0])
//    и настройки запрсоа типа { method: "POST", body: "...", [1}
      info = getRequestInfo(args, {
//      location.href содержит полный адрес текущей страницы
        pageUrl: location.href,
        now: () => performance.now(),
      });
    } catch (e) {
      reportError("REQUEST_INFO_FAILED", "Ошибка при разборе информации о запросе", e);
    }

    const responsePromise = originalFetch.apply(this, args);

// если запрос не подходит под параметры просто возвращаем responsePromise
    if (!info) {
      return responsePromise;
    }

    if (typeof onRequestStart === "function") {
          try {
            info.meta = onRequestStart();
          } catch (e) {
            log("Ошибка в onRequestStart:", e);
          }
        }

    log("Запрос ChatGPT:", info.url);
    log("Время начала:", info.startedAt);

    return responsePromise.then((response) => {
      log("HTTP status:", response.status);

      let responseCopy;

      try {
        responseCopy = response.clone();
      } catch (error) {
        reportError("RESPONSE_CLONE_FAILED", "Не удалось создать копию ответа", error);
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
        reportError("RESPONSE_PARSING_FAILED", "Ошибка при обработке потока ответа", error);
      });

      return response;
    });
  };

  window.__GPTCaptureFetchInstalled = true;

  log("Перехватчик fetch успешно установлен");
}
