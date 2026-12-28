import { NavLink } from "react-router-dom";

export function AdminNav() {
  return (
    <nav className="admin-nav">
      <NavLink to="/yonetim" end>Ayarlar</NavLink>
      <NavLink to="/yonetim/uyeler">Üye yönetimi</NavLink>
    </nav>
  );
}
