export function sendToNative(data) {
  try {
    const payload = {
      type: "AI_RESPONSE",
      timestamp: Date.now(),
      ...data
    };

    const jsonString = JSON.stringify(payload);

    // проверка моста в андроид
    if (window.WebViewBridge && typeof window.WebViewBridge.postMessage === "function") {
      window.WebViewBridge.postMessage(jsonString);
      console.log("[NativeBridge] Успешно отправлено в Android:", payload);
      return;
    }

    // проверяем мост в айос
    if (
      window.webkit &&
      window.webkit.messageHandlers &&
      window.webkit.messageHandlers.WebViewBridge &&
      typeof window.webkit.messageHandlers.WebViewBridge.postMessage === "function"
    ) {
      window.webkit.messageHandlers.WebViewBridge.postMessage(jsonString);
      console.log("[NativeBridge] Успешно отправлено в iOS:", payload);
      return;
    }

    console.warn("[NativeBridge] Мост WebViewBridge не найден в window", payload);
  } catch (error) {
    console.error("[NativeBridge Error]:", error);
  }
}