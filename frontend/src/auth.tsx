import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { trackSignupIfPending } from "./ads";
import { api, type SessionUser } from "./api";
import { applyProfileDraft } from "./draft";
import { safeInternalPath } from "./next";

interface AuthState {
  user: SessionUser | null;
  loading: boolean;
  googleEnabled: boolean;
  refresh: () => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null);
  const [loading, setLoading] = useState(true);
  const [googleEnabled, setGoogleEnabled] = useState(false);
  const navigate = useNavigate();

  async function refresh() {
    try {
      setUser(await api.me());
    } catch {
      setUser(null);
    }
  }

  useEffect(() => {
    Promise.all([
      api.me().then(setUser).catch(() => setUser(null)),
      api.providers().then((providers) => setGoogleEnabled(providers.google)).catch(() => setGoogleEnabled(false))
    ]).finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!user) return;
    if (user.privacyAccepted && user.termsAccepted) {
      trackSignupIfPending();
    }
    applyProfileDraft().catch(() => undefined);
    const next = safeInternalPath(sessionStorage.getItem("isinis_next"), "");
    if (!next) return;
    sessionStorage.removeItem("isinis_next");
    navigate(next, { replace: true });
  }, [user, navigate]);

  const value = useMemo<AuthState>(() => ({
    user,
    loading,
    googleEnabled,
    refresh,
    logout: async () => {
      await api.logout().catch(() => undefined);
      setUser(null);
    }
  }), [user, loading, googleEnabled]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) {
    throw new Error("AuthProvider missing");
  }
  return value;
}

export function RedirectIfAuthed({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  const next = safeInternalPath(new URLSearchParams(location.search).get("next"));
  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (user) {
    if (!user.privacyAccepted || !user.termsAccepted) {
      return <Navigate to="/onay" replace />;
    }
    return <Navigate to={next} replace />;
  }
  return children;
}
