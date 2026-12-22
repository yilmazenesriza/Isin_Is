export function daysLeft(deadline: string | null): string | null {
  if (!deadline) {
    return null;
  }
  const end = new Date(`${deadline}T23:59:59`);
  if (Number.isNaN(end.getTime())) {
    return null;
  }
  const days = Math.ceil((end.getTime() - Date.now()) / 86_400_000);
  if (days < 0) {
    return "Süresi geçti";
  }
  if (days === 0) {
    return "Son gün";
  }
  return `${days} gün kaldı`;
}

export function isExpired(deadline: string | null): boolean {
  return daysLeft(deadline) === "Süresi geçti";
}

export type PublishedWindow = "" | "1d" | "7d" | "30d" | "90d" | "180d" | "365d";

const WINDOW_DAYS: Record<Exclude<PublishedWindow, "">, number> = {
  "1d": 1,
  "7d": 7,
  "30d": 30,
  "90d": 90,
  "180d": 180,
  "365d": 365
};

export function publishedWithin(publishedAt: string | null, window: PublishedWindow): boolean {
  if (!window) {
    return true;
  }
  if (!publishedAt) {
    return false;
  }
  const published = Date.parse(`${publishedAt}T00:00:00+03:00`);
  if (Number.isNaN(published)) {
    return false;
  }
  const maxDays = WINDOW_DAYS[window];
  const ageDays = (Date.now() - published) / 86_400_000;
  return ageDays <= maxDays + 1;
}
