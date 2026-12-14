import { initGPTInterceptor } from "../chat_gpt/gpt_interceptor.js";
import { countWebviewTokens } from "../chat_gpt/tiktoken_counter.js";
import { calculateWaterConsumption } from "../ecologits_calculator.js";
import { sendToNative } from "../bridge_to_app.js";

/* here we call interceptor and give him a lot of instructions on what to do
as the interception just started and as it's over

immediate action after the job is over is launching the processing of what we got
during the interception and it's dispatch to kotlin*/

function normalizeGPTModelSlug(slug) {
  if (!slug) return "gpt-6-luna";

  const s = String(slug).toLowerCase().trim();

  // 5.6 family
  if (s === "gpt-5-6-thinking" || s === "gpt-5-6-sol" || s === "gpt-5.6-thinking" || s === "gpt-5.6-sol") {
    return "gpt-5.6-sol";
  }
  if (s === "gpt-5-6" || s === "gpt-5.6" || s === "gpt-5.6-luna") {
    return "gpt-5.6-luna";
  }

  // Astra family
  if (s === "gpt-6-pro" || s === "gpt-6-astra") {
    return "gpt-6-astra";
  }

  // Terra family
  if (s === "gpt-6-1" || s === "gpt-6-1-terra" || s === "gpt-6-terra") {
    return "gpt-6.1-terra";
  }

  // Sol family
  if (s === "gpt-6-thinking" || s === "gpt-6-2" || s === "gpt-6-2-thinking" || s === "gpt-6-sol") {
    return "gpt-6-sol";
  }

  if (s === "gpt-6-3-pro" || s === "gpt-6-3-astra"|| s === "gpt-6-2-pro") {
      return "gpt-6.2-astra";
    }

  // Luna / default
  if (s === "gpt-6" || s === "gpt-6-luna") {
    return "gpt-6-luna";
  }

  return s;
}

initGPTInterceptor({

// what to do when ai response is ready
  onResponseComplete: ({ text, modelSlug, meta, latencyMs }) => {
  try {

    const outputTokenCount = countWebviewTokens(text);
    const requestLatencySeconds = typeof latencyMs === "number" ? latencyMs / 1000 : null;
    const modelName = normalizeGPTModelSlug(modelSlug);

    const waterConsumption = calculateWaterConsumption({
          provider: "openai",
          modelName: modelName,
          outputTokenCount: outputTokenCount,
          requestLatency: requestLatencySeconds
        });

    sendToNative({
          provider: "openai",
          model: modelName,
          tokens: outputTokenCount,
          latencyMs: typeof latencyMs === "number" ? Math.round(latencyMs) : 0,
          waterConsumption: waterConsumption
        });

  } catch (error) {
    console.error("[ChatGPT Pipeline Error]:", error);
  }
}
});