import { Tiktoken } from "js-tiktoken/lite";
import o200k_base from "js-tiktoken/ranks/o200k_base";

const encoder = new Tiktoken(o200k_base);

// считает только для видимого ТЕКСТА
export function countWebviewTokens(text) {
  if (typeof text !== "string") {
    throw new TypeError("в tiktoken передан невалидный объект");
  }
  return encoder.encode(text).length;
}