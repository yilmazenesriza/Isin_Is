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
    const copy = gateCopy(location.pathname);
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">Üyelik</p>
            <h1>{copy.title}</h1>
            <p className="lede">{copy.lede}</p>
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

function gateCopy(pathname: string) {
  if (pathname === "/calisma" || pathname === "/workflow") {
    return {
      title: "İş takibi için üye ol",
      lede: "Beğendiğin ilanı kişisel çalışma ve iş takibine eklersin. Başvuru sürecin aynı hesapta durur. Üyelik ücretsizdir."
    };
  }
  if (pathname.startsWith("/odeme")) {
    return {
      title: "Ödeme için üye ol",
      lede: "Ücretli plan hesabına bağlanır. Üye olduktan sonra ödemeye devam edebilirsin."
    };
  }
  if (pathname === "/cv-analizi") {
    return {
      title: "CV analizi için üye ol",
      lede: "CV metni analiz için Google Gemini’ye gider, saklanmaz ve işverene gönderilmez. Üyelik ücretsizdir."
    };
  }
  if (pathname.startsWith("/yonetim")) {
    return {
      title: "Yönetim için giriş yap",
      lede: "Bu bölüm yönetici hesabına açıktır."
    };
  }
  return {
    title: "Hesabın için üye ol",
    lede: "Hesap ayarların, günlük ilan maili ve üyelik bilgilerin burada durur. Üyelik ücretsizdir."
  };
}
