/**
 * kamuilan.sbb.gov.tr returns a 404 page when the Referer is not the site itself,
 * so those links are opened through the backend, which sends the right header.
 */
export function openUrl(url: string): string {
  if (!url.startsWith("https://")) {
    return "#";
  }
  return url.startsWith("https://kamuilan.sbb.gov.tr/ilanDetay.aspx")
    ? `/api/open?url=${encodeURIComponent(url)}`
    : url;
}
