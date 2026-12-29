import { Link, NavLink, Navigate, Outlet, useLocation } from "react-router-dom";
import { workflowEnterUrl, workflowLogoutUrl } from "../apps";
import { useAuth } from "../auth";
import { Brand } from "./Brand";
import { Breadcrumbs } from "./Breadcrumbs";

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
          {!user && <NavLink to="/profil" title="İş ilanı için profil yaz">Nasıl çalışır</NavLink>}
          <NavLink to="/profil" title="İş ilanı için profil yaz">Profil</NavLink>
          <NavLink to="/sorgula" title="İş ilanı sorgula">Sorgulama</NavLink>
          <NavLink to="/ilanlar" title="Eşleşen iş ilanları">Eşleşen ilanlar</NavLink>
          <NavLink to="/merkezi-atama" title="KPSS merkezi atama kadroları">Merkezi atama</NavLink>
          <NavLink to="/cv-analizi" title="Yapay zeka CV analizi">CV Analizi</NavLink>
          {user
            ? <a href={workflowEnterUrl("/")} title="Kişisel çalışma ve iş takibi">Kişisel Çalışma ve İş Takibi</a>
            : <NavLink to="/calisma" title="Kişisel çalışma ve iş takibi">Kişisel Çalışma ve İş Takibi</NavLink>}
          <NavLink to="/yazilar" title="İş arama yazıları">Yazılar</NavLink>
          <NavLink to="/iletisim" title="Bize ulaşın">Bize ulaşın</NavLink>
        </nav>
        <div className="account">
          {user ? (
            <>
              <NavLink to="/hesap" title="Hesap">Hesap</NavLink>
              {user.admin && <NavLink to="/yonetim" title="Site ayarları">Yönetim</NavLink>}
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
              <a className="ghost" href="/giris" title="Giriş yap">Giriş</a>
              <a className="scan compact" href="/kayit" title="Ücretsiz üye ol">Üye ol</a>
            </>
          )}
        </div>
      </header>
      <main>
        <Breadcrumbs />
        <Outlet />
      </main>
      <footer className="foot">
        Resmî bir kurum değildir. Şartlar ilan metninden okunur; başvurmadan önce ilanın kendi sayfasını kontrol et.
        {" "}
        <Link to="/is-ilanlari" title="Meslek ve şehre göre iş ilanları">İş ilanları</Link>
        {" · "}
        <Link to="/kamu-is-ilanlari" title="Kamu iş ilanları">Kamu iş ilanları</Link>
        {" · "}
        <Link to="/kpss-personel-alimi" title="KPSS personel alımı">KPSS personel alımı</Link>
        {" · "}
        <Link to="/yazilar" title="İş arama yazıları">Yazılar</Link>
        {" · "}
        <Link to="/hakkimizda" title="İşin İş hakkında">Hakkımızda</Link>
        {" · "}
        <Link to="/iletisim" title="Bize ulaşın">Bize ulaşın</Link>
        {" · "}
        <a href="mailto:isinis@isinis.com.tr" title="İşin İş e-posta">isinis@isinis.com.tr</a>
        {" · "}
        <Link to="/kvkk" title="KVKK aydınlatma metni">KVKK</Link>
        {" · "}
        <Link to="/gizlilik" title="Gizlilik">Gizlilik</Link>
        {" · "}
        <Link to="/kosullar" title="Kullanım koşulları">Koşullar</Link>
        {" · "}
        <Link to="/mesafeli-satis" title="Mesafeli satış sözleşmesi">Mesafeli satış</Link>
        {" · "}
        <Link to="/teslimat-iade" title="Teslimat ve iade">Teslimat ve iade</Link>
        {" · "}
        <Link to="/cerez" title="Çerezler">Çerezler</Link>
        {" · "}
        <Link to="/hesap-silme" title="Hesap silme">Hesap silme</Link>
      </footer>
    </div>
  );
}
