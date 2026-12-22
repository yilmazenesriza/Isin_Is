export function sanitizeDecimal(raw: string, fractionDigits = 5): string {
  const cleaned = raw.replace(/[^\d.,]/g, "");
  const separatorAt = cleaned.search(/[.,]/);
  if (separatorAt < 0) {
    return cleaned;
  }
  const head = cleaned.slice(0, separatorAt);
  const separator = cleaned[separatorAt];
  const tail = cleaned.slice(separatorAt + 1).replace(/[.,]/g, "").slice(0, fractionDigits);
  return `${head}${separator}${tail}`;
}

export function sanitizeInteger(raw: string): string {
  return sanitizeDecimal(raw);
}

export function decimalValue(raw: string): number | null {
  const text = raw.trim();
  if (text === "" || text === "," || text === ".") {
    return null;
  }
  const body = /[.,]$/.test(text) ? text.slice(0, -1) : text;
  const normalized = body.replace(",", ".");
  if (!/^\d+(\.\d+)?$/.test(normalized)) {
    return null;
  }
  const value = Number(normalized);
  return Number.isFinite(value) ? value : null;
}

export function integerValue(raw: string): number | null {
  const head = sanitizeInteger(raw).split(/[.,]/)[0];
  if (head === "") {
    return null;
  }
  const value = Number(head);
  return Number.isFinite(value) ? value : null;
}
