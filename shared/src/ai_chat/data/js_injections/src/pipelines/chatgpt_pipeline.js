import { initGPTInterceptor } from "../chat_gpt/gpt_interceptor.js";
import { countWebviewTokens } from "../chat_gpt/tiktoken_counter.js";
import { calculateWaterConsumption } from "../ecologits_calculator.js";
import { sendToNative } from "../bridge_to_app.js";
import { detectGPTModel } from "../chat_gpt/model-detector.js";

/* here we call interceptor and give him a lot of instructions on what to do
as the interception just started and as it's over

immediate action after the job is over is launching the processing of what we got
during the interception and it's dispatch to kotlin*/

initGPTInterceptor({

// what to do as the "send" was pressed
  onRequestStart: () => {
    return {
      modelName: detectGPTModel()
    };
  },

// what to do when ai response is ready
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