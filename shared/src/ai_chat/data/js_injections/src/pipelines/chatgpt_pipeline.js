import { initGPTInterceptor } from "../chat_gpt/gpt_interceptor.js";
import { countWebviewTokens } from "../chat_gpt/tiktoken_counter.js";
import { calculateWaterConsumption } from "../ecologits_calculator.js";
import { sendToNative } from "../bridge_to_app.js";
import { detectGPTModel } from "../chat_gpt/model-detector.js";

/* короче тут мы вызываем перехватчик и даём огромные инструкции что делаеть
когда перехват только начался и как только он кончился

буквально действие сразу после окончания работы это запуск обработки того
что мы получили при перехвате и его отправка в котлин*/

initGPTInterceptor({

// что делать в момент клика "отправить"
  onRequestStart: () => {
    return {
      modelName: detectGPTModel()
    };
  },

// что делать когда ответ нейросети готов
  onResponseComplete: ({ text, meta, latencyMs }) => {
  try {

    const outputTokenCount = countWebviewTokens(text);
    const requestLatencySeconds = typeof latencyMs === "number" ? latencyMs / 1000 : null;
    const modelName  = detectGPTModel();

    const waterConsumption = calculateWaterConsumption({
          provider: "openai",
          modelName: modelName || "gpt-5.6-luna",
          outputTokenCount: outputTokenCount,
          requestLatency: requestLatencySeconds
        });

    sendToNative({
          provider: "openai",
          model: modelName,
          tokens: outputTokenCount,
          latencyMs: typeof latencyMs === "number" ? Math.round(latencyMs) : 0,
          waterConsumption: waterConsumption,
//          if debug mode is on passes text too
          ...(window.__BERVA_DEBUG__ === true ? { text: text } : {})
        });

  } catch (error) {
    console.error("[ChatGPT Pipeline Error]:", error);
  }
}
});