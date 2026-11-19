const ALLOWED_ORIGINS = new Set(["https://chatgpt.com"]);

const ALLOWED_ENDPOINTS = new Set([
  //    '/backend-api/conversation',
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

// по официальному стандарту HTTP (RFC) любой запрос без указанного метода считается GET-запросом
  const method = String(config.method || "GET").toUpperCase();

  if (method !== "POST") {
    return null;
  }

  let page;
  let parsedUrl;

  try {
//  может быть полным или относительным
    page = new URL(options.pageUrl);

//    склеиваем так чтобы было наверняка правильно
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
