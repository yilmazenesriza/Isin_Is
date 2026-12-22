import { useEffect, useState } from "react";
import { Navigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { workflowUrl } from "../apps";
import { useAuth } from "../auth";
import { loginPath, safeInternalPath } from "../next";

export function SsoContinuePage() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();
  const next = safeInternalPath(params.get("next"));
  const [error, setError] = useState("");

  useEffect(() => {
    if (loading || !user) return;
    api.ssoTicket()
      .then((body) => {
        window.location.replace(workflowUrl("/sso", { ticket: body.ticket, next }));
      })
      .catch((err: Error) => setError(err.message));
  }, [loading, user, next]);

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (!user) {
    return <Navigate to={loginPath(`/sso/devam?next=${encodeURIComponent(next)}`)} replace />;
  }
  return (
    <div className="page">
      {error ? <p className="banner">{error}</p> : <p className="wait">Kişisel çalışma alanına geçiliyor…</p>}
    </div>
  );
}
