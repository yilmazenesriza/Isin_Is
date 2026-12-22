import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../auth";
import { loginPath, registerPath } from "../next";
import type { ReactNode } from "react";

export function MembershipGate({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  const here = `${location.pathname}${location.search}`;

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (!user) {
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">Üyelik</p>
            <h1>Sorgulamak için üye ol</h1>
            <p className="lede">
              İlanlar senin profilinle karşılaştırılır ve sonuçlar hesabında durur. Üyelik ücretsizdir.
              Profil taslağın bu tarayıcıda kalır; üye olunca kaydedilir.
            </p>
          </div>
        </header>
        <div className="workflow-actions">
          <Link className="scan" to={registerPath(here)}>Üye ol</Link>
          <Link className="ghost" to={loginPath(here)}>Giriş yap</Link>
        </div>
      </div>
    );
  }
  return children;
}
