import { llmImpacts, isRangeValue } from "@ecologits/ecologits.js";

/**
 * calculates Water Consumption Footprint for LLM request.
 *
 * @param {Object} params
 * @param {string} params.provider - model provider
 * @param {string} params.modelName - model name
 * @param {number} params.outputTokenCount - output tokens amount
 * @param {number} params.requestLatency - output latency (seconds)
 * @param {string} [params.electricityMixZone] - (ptional) ISO 3166-1 alpha-3 electricity zone code (like, "USA", "FRA", "SWE")
 *
 * @returns {{ mean: number, min: number, max: number, unit: string } | null}
 */
export function calculateWaterConsumption({
  provider,
  modelName,
  outputTokenCount,
  requestLatency,
  electricityMixZone
} = {}) {
  try {

    if (!provider || typeof provider !== "string") {
      console.warn("[EcoLogits Calculator] Missing or invalid parameter: 'provider' is required.");
      return null;
    }

    if (!modelName || typeof modelName !== "string") {
      console.warn("[EcoLogits Calculator] Missing or invalid parameter: 'modelName' is required.");
      return null;
    }

    if (typeof outputTokenCount !== "number" || isNaN(outputTokenCount) || outputTokenCount < 0) {
      console.warn("[EcoLogits Calculator] Invalid parameter: 'outputTokenCount' must be a non-negative number.");
      return null;
    }

    if (typeof requestLatency !== "number" || isNaN(requestLatency) || requestLatency < 0) {
      console.warn("[EcoLogits Calculator] Invalid parameter: 'requestLatency' must be a non-negative number in seconds.");
      return null;
    }

    const impacts = llmImpacts({
      provider,
      modelName,
      outputTokenCount,
      requestLatency,
      ...(electricityMixZone ? { electricityMixZone } : {})
    });

    // error handling
    if (impacts.hasErrors || !impacts.wcf) {
      console.warn(
        `[EcoLogits Calculator] Could not calculate impacts for ${provider}/${modelName}:`,
        impacts.errors
      );
      return null;
    }

    const wcf = impacts.wcf;
    let mean = 0;
    let min = 0;
    let max = 0;

    if (isRangeValue(wcf.value)) {
      min = wcf.value.min;
      max = wcf.value.max;
      mean = wcf.value.mean;
    } else {
      mean = Number(wcf.value);
      min = mean;
      max = mean;
    }

    return {
      mean,
      min,
      max,
      unit: wcf.unit
    };
  } catch (error) {
    console.error("[EcoLogits Calculator Exception]:", error);
    return null;
  }
}