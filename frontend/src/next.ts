export function safeInternalPath(value: string | null | undefined, fallback = "/") {
  if (!value || !value.startsWith("/") || value.startsWith("//") || value.startsWith("/\\") || value.includes("\\") || value.includes("://")) {
    return fallback;
  }
  return value;
}

export function loginPath(next?: string | null) {
  const target = safeInternalPath(next, "");
  return target ? `/giris?next=${encodeURIComponent(target)}` : "/giris";
}

export function registerPath(next?: string | null) {
  const target = safeInternalPath(next, "");
  return target ? `/kayit?next=${encodeURIComponent(target)}` : "/kayit";
}
