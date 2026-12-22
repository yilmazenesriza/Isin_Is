const WORKFLOW_URL = (import.meta.env.VITE_WORKFLOW_URL || "http://localhost").replace(/\/$/, "");

export function workflowUrl(path = "/", params?: Record<string, string | undefined | null>) {
  const url = new URL(path, `${WORKFLOW_URL}/`);
  if (params) {
    for (const [key, value] of Object.entries(params)) {
      if (value) url.searchParams.set(key, value);
    }
  }
  return url.toString();
}

export function workflowEnterUrl(next = "/") {
  return workflowUrl("/sso/basla", { next });
}

export function workflowLogoutUrl() {
  return workflowUrl("/sso/cikis", { back: "1" });
}

export function workflowJobUrl(job: {
  organization?: string | null;
  title?: string | null;
  city?: string | null;
  url?: string | null;
  score?: number;
}) {
  const next = new URL("/jobs", "http://workflow.local");
  const params = {
    company: job.organization || "",
    role: job.title || "",
    location: job.city || "",
    url: job.url || "",
    notes: job.score != null ? `İşin İş eşleşmesi · skor ${job.score}` : "İşin İş üzerinden eklendi"
  };
  for (const [key, value] of Object.entries(params)) {
    if (value) next.searchParams.set(key, value);
  }
  return workflowEnterUrl(`${next.pathname}${next.search}`);
}
