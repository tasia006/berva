import { llmImpacts, isRangeValue } from "@ecologits/ecologits.js";

/**
 * Рассчитывает водный след (Water Consumption Footprint) для LLM запроса.
 *
 * @param {Object} params
 * @param {string} params.provider - провайдер модели
 * @param {string} params.modelName - название модели
 * @param {number} params.outputTokenCount - количество выходных токенов
 * @param {number} params.requestLatency - время ответа в СЕКУНДАХ
 * @param {string} [params.electricityMixZone] - (опционально) ISO 3166-1 alpha-3 код зоны электросети (например, "USA", "FRA", "SWE")
 *
 * @returns {{ value: number, min: number, max: number, unit: string } | null}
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

    // обработка ошибок
    if (impacts.hasErrors || !impacts.wcf) {
      console.warn(
        `[EcoLogits Calculator] Could not calculate impacts for ${provider}/${modelName}:`,
        impacts.errors
      );
      return null;
    }

    const wcf = impacts.wcf;
    let value = 0;
    let min = 0;
    let max = 0;

    if (isRangeValue(wcf.value)) {
      min = wcf.value.min;
      max = wcf.value.max;
      value = wcf.value.mean;
    } else {
      value = Number(wcf.value);
      min = value;
      max = value;
    }

    return {
      value,
      min,
      max,
      unit: wcf.unit
    };
  } catch (error) {
    console.error("[EcoLogits Calculator Exception]:", error);
    return null;
  }
}