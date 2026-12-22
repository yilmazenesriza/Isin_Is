import type { Match, Profile, QueryRun } from "./types";

export interface SessionUser {
  email: string;
  google: boolean;
  password: boolean;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, {
    credentials: "include",
    headers: { "Content-Type": "application/json", ...(init?.headers ?? {}) },
    ...init
  });
  if (response.status === 204) {
    return undefined as T;
  }
  const body = await response.json().catch(() => ({}));
  if (response.status === 401) {
    throw new Error(body.message || "Giriş yapman gerekiyor.");
  }
  if (!response.ok) {
    throw new Error(body.message || "İstek tamamlanamadı.");
  }
  return body as T;
}

export const api = {
  me: () => request<SessionUser>("/api/auth/me"),
  providers: () => request<{ google: boolean }>("/api/auth/providers"),
  register: (email: string, password: string) =>
    request<SessionUser>("/api/auth/register", { method: "POST", body: JSON.stringify({ email, password }) }),
  login: (email: string, password: string) =>
    request<SessionUser>("/api/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }),
  logout: () => request<{ message: string }>("/api/auth/logout", { method: "POST" }),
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
