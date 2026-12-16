import { NavLink, Outlet } from "react-router-dom";

const links = [
  { to: "/", label: "Profil" },
  { to: "/sorgula", label: "Sorgulama" },
  { to: "/ilanlar", label: "Eşleşen ilanlar" }
];

export function Shell() {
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
