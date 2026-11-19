const DEFAULT_MODEL = "gpt-5.6-luna";

export function detectGPTModel() {
  try {
    // TODO: check the selector on a laptop with a subscription
    const modelSelector = document.querySelector('[data-testid="model-selector-button"]');

    if (modelSelector) {
          const modelName = modelSelector.textContent.trim();
          if (modelName) {
            return modelName;
          }
        }
  } catch (error) {
    console.warn("[GPT Model Detector Warning]:", error);
  }

  return DEFAULT_FREE_MODEL;
}