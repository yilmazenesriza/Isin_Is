import type { Match, Profile, QueryRun } from "./types";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, {
    headers: { "Content-Type": "application/json", ...(init?.headers ?? {}) },
    ...init
  });
  if (response.status === 204) {
    return undefined as T;
  }
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(body.message || "İstek tamamlanamadı.");
  }
  return body as T;
}

export const api = {
  profile: () => request<Profile>("/api/profile"),
  saveProfile: (profile: Profile) =>
    request<Profile>("/api/profile", { method: "PUT", body: JSON.stringify(profile) }),
  query: () => request<QueryRun>("/api/queries", { method: "POST" }),
  latestQuery: () => request<QueryRun | null>("/api/queries/latest"),
  matches: (params?: { source?: string; sector?: string }) => {
    const query = new URLSearchParams();
    if (params?.source) query.set("source", params.source);
    if (params?.sector) query.set("sector", params.sector);
    const suffix = query.toString() ? `?${query}` : "";
    return request<Match[]>(`/api/matches${suffix}`);
  },
  match: (id: string) => request<Match>(`/api/matches/${id}`)
};
