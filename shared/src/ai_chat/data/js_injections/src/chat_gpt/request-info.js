const ALLOWED_ORIGINS = new Set(["https://chatgpt.com"]);

const ALLOWED_ENDPOINTS = new Set([
      '/backend-api/conversation',
  "/backend-api/f/conversation",
]);

export function getRequestInfo(args, options) {

//  /backend-api/f/conversation
  const resource = args[0];

//  { method: "POST", body: "..." }
  const config = args[1] || {};

  let requestUrl;
  let requestMethod;

  if (typeof resource !== "string") {
    return null;
  }

// according to the official HTTP standart (RFC) any request which doesn't specify the metod
// is considered to be a GET method
  const method = String(config.method || "GET").toUpperCase();

  if (method !== "POST") {
    return null;
  }

  let page;
  let parsedUrl;

  try {
//  can be full or relative
    page = new URL(options.pageUrl);

//    we stick them together to make sure url is correct
    parsedUrl = new URL(resource, page.href);
  } catch (e){
    return null;
  }

  if (
    !ALLOWED_ORIGINS.has(page.origin) ||
    !ALLOWED_ORIGINS.has(parsedUrl.origin) ||
    !ALLOWED_ENDPOINTS.has(parsedUrl.pathname)
  ) {
    return null;
  }

  return {
    url: parsedUrl.href,
    method: method,
    startedAt: options.now(),
  };
}
