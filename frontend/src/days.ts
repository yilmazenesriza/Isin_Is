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
