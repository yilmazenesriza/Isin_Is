import { Link, NavLink, Navigate, Outlet, useLocation } from "react-router-dom";
import { workflowEnterUrl, workflowLogoutUrl } from "../apps";
import { useAuth } from "../auth";
import { Brand } from "./Brand";

const OPEN_WHEN_PENDING = new Set(["/hakkimizda", "/kvkk", "/gizlilik", "/kosullar", "/mesafeli-satis", "/teslimat-iade", "/cerez", "/hesap-silme", "/iletisim", "/yazilar", "/is-ilanlari", "/kamu-is-ilanlari", "/ozel-sektor-is-ilanlari", "/kpss-personel-alimi", "/part-time-is-ilanlari", "/uzaktan-is-ilanlari"]);

function canReadWhenPending(pathname: string) {
  return OPEN_WHEN_PENDING.has(pathname) || pathname.startsWith("/yazilar/");
}

export function Shell() {
  const { user, logout } = useAuth();
  const location = useLocation();
  if (user && (!user.privacyAccepted || !user.termsAccepted) && !canReadWhenPending(location.pathname)) {
    return <Navigate to="/onay" replace />;
  }

  return (
    <div className="shell">
      <header className="top">
        <Brand />
        <nav>
          {!user && <NavLink to="/" end>Nasıl çalışır</NavLink>}
          <NavLink to="/profil">Profil</NavLink>
          <NavLink to="/sorgula">Sorgulama</NavLink>
          <NavLink to="/ilanlar">Eşleşen ilanlar</NavLink>
          <NavLink to="/merkezi-atama">Merkezi atama</NavLink>
          <NavLink to="/cv-analizi">CV Analizi</NavLink>
          {user
            ? <a href={workflowEnterUrl("/")}>Kişisel Çalışma ve İş Takibi</a>
            : <NavLink to="/calisma">Kişisel Çalışma ve İş Takibi</NavLink>}
          <NavLink to="/yazilar">Yazılar</NavLink>
          <NavLink to="/iletisim">Bize ulaşın</NavLink>
        </nav>
        <div className="account">
          {user ? (
            <>
              <NavLink to="/hesap">Hesap</NavLink>
              {user.admin && <NavLink to="/yonetim">Yönetim</NavLink>}
              <span>{user.email}</span>
              <button
                className="ghost"
                type="button"
                onClick={() => {
                  logout().finally(() => {
                    window.location.replace(workflowLogoutUrl());
                  });
                }}
              >
                Çıkış
              </button>
            </>
          ) : (
            <>
              <a className="ghost" href="/giris">Giriş</a>
              <a className="scan compact" href="/kayit">Üye ol</a>
            </>
          )}
        </div>
      </header>
      <main>
        <Outlet />
      </main>
      <footer className="foot">
        Resmî bir kurum değildir. Şartlar ilan metninden okunur; başvurmadan önce ilanın kendi sayfasını kontrol et.
        {" "}
        <Link to="/is-ilanlari">İş ilanları</Link>
        {" · "}
        <Link to="/kamu-is-ilanlari">Kamu iş ilanları</Link>
        {" · "}
        <Link to="/kpss-personel-alimi">KPSS personel alımı</Link>
        {" · "}
        <Link to="/yazilar">Yazılar</Link>
        {" · "}
        <Link to="/hakkimizda">Hakkımızda</Link>
        {" · "}
        <Link to="/iletisim">Bize ulaşın</Link>
        {" · "}
        <a href="mailto:isinis@isinis.com.tr">isinis@isinis.com.tr</a>
        {" · "}
        <Link to="/kvkk">KVKK</Link>
        {" · "}
        <Link to="/gizlilik">Gizlilik</Link>
        {" · "}
        <Link to="/kosullar">Koşullar</Link>
        {" · "}
        <Link to="/mesafeli-satis">Mesafeli satış</Link>
        {" · "}
        <Link to="/teslimat-iade">Teslimat ve iade</Link>
        {" · "}
        <Link to="/cerez">Çerezler</Link>
        {" · "}
        <Link to="/hesap-silme">Hesap silme</Link>
      </footer>
    </div>
  );
}
