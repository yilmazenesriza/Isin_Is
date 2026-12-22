import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../auth";

const links = [
  { to: "/", label: "Profil" },
  { to: "/sorgula", label: "Sorgulama" },
  { to: "/ilanlar", label: "Eşleşen ilanlar" }
];

export function Shell() {
  const { user, logout } = useAuth();

  return (
    <div className="shell">
      <header className="top">
        <a className="brand" href="/">İşin İş</a>
        <nav>
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} end={link.to === "/"}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        <div className="account">
          <span>{user?.email}</span>
          <button className="ghost" type="button" onClick={() => logout()}>Çıkış</button>
        </div>
      </header>
      <main>
        <Outlet />
      </main>
      <footer className="foot">
        Resmî bir kurum değildir. Şartlar ilan metninden okunur; başvurmadan önce ilanın kendi sayfasını kontrol et.
      </footer>
    </div>
  );
}
