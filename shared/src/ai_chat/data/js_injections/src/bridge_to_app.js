export function sendToNative(data) {
  try {

    if (!data) return;

    const payload = {
      type: "AI_RESPONSE",
      timestamp: Date.now(),
      ...data
    };

    const jsonString = JSON.stringify(payload);

    // проверка моста в андроид
    if (window.WebViewBridge && typeof window.WebViewBridge.postMessage === "function") {
      window.WebViewBridge.postMessage(jsonString);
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
      return;
    }

    if (window.__BERVA_DEBUG__) {
          console.warn("[NativeBridge] WebViewBridge not found in window object.");
        }

  } catch (error) {
    if (window.__BERVA_DEBUG__) {
          console.error("[NativeBridge] Failed to post message to native code:", error.name || error);
        }
  }
}