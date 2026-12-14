import { Tiktoken } from "js-tiktoken/lite";
import o200k_base from "js-tiktoken/ranks/o200k_base";

const encoder = new Tiktoken(o200k_base);

// only counts for VISIBLE TEXT
export function countWebviewTokens(text) {
  if (typeof text !== "string") {
    throw new TypeError("Invalid text input passed to tiktoken");
  }
  return encoder.encode(text).length;
}