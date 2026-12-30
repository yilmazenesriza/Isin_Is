import type { Match, MerkeziAtama, MerkeziNitelik, MerkeziPreferences, Profile, QueryRun } from "./types";

export interface SessionUser {
  email: string;
  google: boolean;
  password: boolean;
  privacyAccepted: boolean;
  termsAccepted: boolean;
  admin: boolean;
  reauthReady: boolean;
}

export interface QueryLimit {
  admin: boolean;
  cooldownMinutes: number;
  nextAllowedAt: string | null;
  remainingSeconds: number;
  guest?: boolean;
  guestQueryUsed?: boolean;
}

export interface SubscriptionView {
  priceTry: number;
  paid: boolean;
  until: string | null;
  cancelAtPeriodEnd: boolean;
  interested: boolean;
  checkoutOpen: boolean;
  testMode: boolean;
  adminTrial: boolean;
}

export interface AdminMember {
  id: number;
  email: string;
  fullName: string;
  city: string;
  admin: boolean;
  active: boolean;
  online: boolean;
  emailVerified: boolean;
  google: boolean;
  createdAt: string | null;
  lastLoginAt: string | null;
  lastLogoutAt: string | null;
  subscriptionUntil: string | null;
  self: boolean;
  protectedAdmin: boolean;
}

export interface AdminLogin {
  loginAt: string;
  logoutAt: string | null;
}

export interface AdminMemberDetail extends AdminMember {
  department: string;
  privacyAcceptedAt: string | null;
  termsAcceptedAt: string | null;
  logins: AdminLogin[];
}

export interface NotificationView {
  entitled: boolean;
  email: string;
  matchAlerts: boolean;
  deadlineAlerts: boolean;
  lastMatchAlertAt: string | null;
  lastDeadlineAlertAt: string | null;
}

export interface CvAnalysis {
  summary: string;
  strengths: string[];
  gaps: string[];
  readability: string;
  suggestions: string[];
  occupation: string;
  department: string;
  city: string;
  skills: string[];
}

export interface DigestView {
  enabled: boolean;
  hour: number;
  minute: number;
  time: string;
  email: string;
  lastDigestAt: string | null;
  canChange: boolean;
  changedToday: boolean;
  publishedWindow: string;
  workplaceModes: string[];
  sources: string[];
}

function csrfToken(): string {
  const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
  return match ? decodeURIComponent(match[1]) : "";
}

async function ensureCsrf(): Promise<void> {
  if (csrfToken()) return;
  await fetch("/api/auth/providers", { credentials: "include" });
}

async function request<T>(path: string, init?: RequestInit, acceptConflict = false): Promise<T> {
  const method = (init?.method ?? "GET").toUpperCase();
  if (method !== "GET" && method !== "HEAD") {
    await ensureCsrf();
  }
  const response = await fetch(path, {
    credentials: "include",
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(method !== "GET" && method !== "HEAD" ? { "X-XSRF-TOKEN": csrfToken() } : {}),
      ...(init?.headers ?? {})
    }
  });
  if (response.status === 204) {
    return undefined as T;
  }
  const body = await response.json().catch(() => ({}));
  if (response.status === 401) {
    throw new Error(body.message || "Giriş yapman gerekiyor.");
  }
  if (acceptConflict && response.status === 409 && body.conflict) {
    return body as T;
  }
  if (!response.ok) {
    throw new Error(body.message || "İstek tamamlanamadı.");
  }
  return body as T;
}

export const api = {
  me: () => request<SessionUser>("/api/auth/me"),
  providers: () => request<{ google: boolean }>("/api/auth/providers"),
  challenge: () => request<{ id: string; question: string }>("/api/auth/challenge"),
  register: (email: string, password: string, acceptPrivacy: boolean, acceptTerms: boolean, challengeId: string, challengeAnswer: string, website: string) =>
    request<{ message: string }>("/api/auth/register", { method: "POST", body: JSON.stringify({ email, password, acceptPrivacy, acceptTerms, challengeId, challengeAnswer, website }) }),
  verifyEmail: (token: string) =>
    request<{ message: string }>("/api/auth/verify-email", { method: "POST", body: JSON.stringify({ token }) }),
  resendVerification: (email: string, challengeId: string, challengeAnswer: string, website: string) =>
    request<{ message: string }>("/api/auth/resend-verification", { method: "POST", body: JSON.stringify({ email, challengeId, challengeAnswer, website }) }),
  consentIntent: (acceptPrivacy: boolean, acceptTerms: boolean) =>
    request<{ message: string }>("/api/auth/consent-intent", { method: "POST", body: JSON.stringify({ acceptPrivacy, acceptTerms }) }),
  acceptLegal: () => request<SessionUser>("/api/auth/accept-legal", { method: "POST" }),
  exportAccount: (email: string, password: string) =>
    request<Record<string, unknown>>("/api/account/export", { method: "POST", body: JSON.stringify({ email, password }) }),
  deleteAccount: (email: string, password: string) =>
    request<{ message: string }>("/api/account", { method: "DELETE", body: JSON.stringify({ email, password }) }),
  login: (email: string, password: string, challengeId: string, challengeAnswer: string, website: string) =>
    request<SessionUser>("/api/auth/login", { method: "POST", body: JSON.stringify({ email, password, challengeId, challengeAnswer, website }) }),
  logout: () => request<{ message: string }>("/api/auth/logout", { method: "POST" }),
  forgotPassword: (email: string, challengeId: string, challengeAnswer: string, website: string) =>
    request<{ message: string }>("/api/auth/forgot-password", { method: "POST", body: JSON.stringify({ email, challengeId, challengeAnswer, website }) }),
  resetPassword: (token: string, password: string) =>
    request<{ message: string }>("/api/auth/reset-password", { method: "POST", body: JSON.stringify({ token, password }) }),
  contact: (name: string, email: string, message: string, challengeId: string, challengeAnswer: string, website: string) =>
    request<{ message: string }>("/api/contact", { method: "POST", body: JSON.stringify({ name, email, message, challengeId, challengeAnswer, website }) }),
  reauthIntent: () => request<{ message: string }>("/api/account/reauth-intent", { method: "POST" }),
  changePassword: (currentPassword: string, newPassword: string) =>
    request<{ message: string }>("/api/account/password", { method: "POST", body: JSON.stringify({ currentPassword, newPassword }) }),
  subscription: () => request<SubscriptionView>("/api/account/subscription"),
  subscriptionInterest: () => request<SubscriptionView>("/api/account/subscription-interest", { method: "POST" }),
  subscriptionCheckout: (name: string, phone: string, address: string) =>
    request<{ iframeToken: string; merchantOid: string }>("/api/account/subscription-checkout", {
      method: "POST",
      body: JSON.stringify({ name, phone, address })
    }),
  subscriptionCancel: () => request<SubscriptionView>("/api/account/subscription-cancel", { method: "POST" }),
  notifications: () => request<NotificationView>("/api/account/notifications"),
  saveNotifications: (matchAlerts: boolean, deadlineAlerts: boolean) =>
    request<NotificationView>("/api/account/notifications", {
      method: "PUT",
      body: JSON.stringify({ matchAlerts, deadlineAlerts })
    }),
  sendNotifications: () =>
    request<{ sent: boolean; fresh: number; closing: number; message: string }>("/api/account/notifications/send", {
      method: "POST"
    }),
  digest: () => request<DigestView>("/api/account/digest"),
  saveDigest: (enabled: boolean, hour: number, minute: number, publishedWindow: string, workplaceModes: string[], sources: string[]) =>
    request<DigestView>("/api/account/digest", {
      method: "PUT",
      body: JSON.stringify({ enabled, hour, minute, publishedWindow, workplaceModes, sources })
    }),
  ssoTicket: () => request<{ ticket: string }>("/api/sso/ticket", { method: "POST" }),
  profile: () => request<Profile>("/api/profile"),
  saveProfile: (profile: Profile) =>
    request<Profile>("/api/profile", { method: "PUT", body: JSON.stringify(profile) }),
  query: (sources: string[], publishedWindow: string, workplaceModes: string[]) =>
    request<QueryRun>("/api/queries", { method: "POST", body: JSON.stringify({ sources, publishedWindow, workplaceModes }) }),
  latestQuery: () => request<QueryRun | null>("/api/queries/latest"),
  queryLimit: () => request<QueryLimit>("/api/queries/limit"),
  adminSettings: () => request<{ queryCooldownMinutes: number }>("/api/admin/settings"),
  saveAdminSettings: (queryCooldownMinutes: number) =>
    request<{ queryCooldownMinutes: number }>("/api/admin/settings", {
      method: "PUT",
      body: JSON.stringify({ queryCooldownMinutes })
    }),
  sendAdminAlert: () =>
    request<{ sent: boolean; fresh: number; closing: number; message: string }>("/api/admin/subscription-alert", {
      method: "POST"
    }),
  adminMembers: (query?: string) => {
    const params = new URLSearchParams();
    if (query) params.set("q", query);
    const suffix = params.toString() ? `?${params}` : "";
    return request<AdminMember[]>(`/api/admin/members${suffix}`);
  },
  adminMember: (id: number) => request<AdminMemberDetail>(`/api/admin/members/${id}`),
  saveAdminMember: (id: number, body: { email: string; fullName: string; admin: boolean; active: boolean }) =>
    request<AdminMemberDetail>(`/api/admin/members/${id}`, { method: "PUT", body: JSON.stringify(body) }),
  matches: (params?: { source?: string; sector?: string }) => {
    const query = new URLSearchParams();
    if (params?.source) query.set("source", params.source);
    if (params?.sector) query.set("sector", params.sector);
    const suffix = query.toString() ? `?${query}` : "";
    return request<Match[]>(`/api/matches${suffix}`);
  },
  match: (id: string) => request<Match>(`/api/matches/${id}`),
  merkeziAtama: () => request<MerkeziAtama>("/api/merkezi-atama"),
  merkeziPreferences: () => request<MerkeziPreferences>("/api/merkezi-atama/tercihler"),
  saveMerkeziPreferences: (account: string, codes: string[], revision: number) =>
    request<MerkeziPreferences>("/api/merkezi-atama/tercihler", {
      method: "PUT",
      keepalive: true,
      body: JSON.stringify({ account, codes, revision })
    }, true),
  mergeMerkeziPreferences: (account: string, codes: string[]) =>
    request<MerkeziPreferences>("/api/merkezi-atama/tercihler/aktar", {
      method: "POST",
      body: JSON.stringify({ account, codes })
    }),
  merkeziNitelikler: () => request<MerkeziNitelik[]>("/api/merkezi-atama/nitelikler"),
  cvAnalysisStatus: () => request<{ ready: boolean }>("/api/cv-analysis"),
  analyzeCv: async (text: string, file: File | null, targetJob: string) => {
    await ensureCsrf();
    const body = new FormData();
    if (file) body.set("file", file);
    else body.set("text", text);
    if (targetJob.trim()) body.set("targetJob", targetJob.trim());
    const response = await fetch("/api/cv-analysis", {
      method: "POST",
      credentials: "include",
      headers: { "X-XSRF-TOKEN": csrfToken() },
      body
    });
    const payload = await response.json().catch(() => ({}));
    if (response.status === 401) {
      throw new Error(payload.message || "Giriş yapman gerekiyor.");
    }
    if (!response.ok) {
      throw new Error(payload.message || "CV analizi tamamlanamadı.");
    }
    return payload as CvAnalysis;
  }
};
