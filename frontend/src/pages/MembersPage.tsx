import { useEffect, useState, type FormEvent } from "react";
import { Navigate } from "react-router-dom";
import { api, type AdminMember, type AdminMemberDetail } from "../api";
import { useAuth } from "../auth";
import { AdminNav } from "../components/AdminNav";

function when(value: string | null) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "—";
  return date.toLocaleString("tr-TR", { dateStyle: "short", timeStyle: "short" });
}

export function MembersPage() {
  const { user, loading } = useAuth();
  const [query, setQuery] = useState("");
  const [rows, setRows] = useState<AdminMember[]>([]);
  const [detail, setDetail] = useState<AdminMemberDetail | null>(null);
  const [email, setEmail] = useState("");
  const [fullName, setFullName] = useState("");
  const [admin, setAdmin] = useState(false);
  const [active, setActive] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  async function load(search = query) {
    const list = await api.adminMembers(search.trim());
    setRows(list);
  }

  useEffect(() => {
    if (!user?.admin) return;
    load("").catch((err: Error) => setError(err.message));
    // İlk yüklemede arama kutusu boş.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user]);

  async function onSearch(event: FormEvent) {
    event.preventDefault();
    setError("");
    setMessage("");
    try {
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Üyeler alınamadı.");
    }
  }

  async function openMember(id: number) {
    setError("");
    setMessage("");
    try {
      const member = await api.adminMember(id);
      setDetail(member);
      setEmail(member.email);
      setFullName(member.fullName);
      setAdmin(member.admin);
      setActive(member.active);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Üye açılamadı.");
    }
  }

  async function onSave(event: FormEvent) {
    event.preventDefault();
    if (!detail) return;
    setSaving(true);
    setError("");
    setMessage("");
    try {
      const saved = await api.saveAdminMember(detail.id, { email, fullName, admin, active });
      setDetail(saved);
      setEmail(saved.email);
      setFullName(saved.fullName);
      setAdmin(saved.admin);
      setActive(saved.active);
      setMessage("Üye kaydedildi.");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Kayıt olmadı.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (!user?.admin) {
    return <Navigate to="/hesap" replace />;
  }

  const locked = Boolean(detail && (detail.protectedAdmin || detail.self));

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Yönetim</p>
          <h1>Üye yönetimi</h1>
          <p className="lede">Üye bilgilerini gör, e-posta veya adı güncelle, üyeyi admin yap. Aktif hesap giriş yapabilir. Çevrimiçi, açık oturumu olan üyedir.</p>
        </div>
      </header>
      <AdminNav />
      {message && <p className="banner ok">{message}</p>}
      {error && <p className="banner">{error}</p>}
      <form className="filters" onSubmit={onSearch}>
        <label>E-posta veya ad
          <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="ara" />
        </label>
        <button className="scan compact" type="submit">Ara</button>
      </form>
      <div className="panel member-table-wrap">
        <table className="member-table">
          <thead>
            <tr>
              <th>Üye</th>
              <th>Rol</th>
              <th>Hesap</th>
              <th>Oturum</th>
              <th>Son giriş</th>
              <th>Son çıkış</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 && (
              <tr><td colSpan={7}>Üye bulunamadı.</td></tr>
            )}
            {rows.map((row) => (
              <tr key={row.id}>
                <td>
                  <strong>{row.fullName || "Adsız"}</strong>
                  <span>{row.email}</span>
                </td>
                <td>{row.admin ? "Admin" : "Üye"}</td>
                <td>{row.active ? "Aktif" : "Pasif"}</td>
                <td>{row.online ? "Çevrimiçi" : "Çevrimdışı"}</td>
                <td>{when(row.lastLoginAt)}</td>
                <td>{when(row.lastLogoutAt)}</td>
                <td><button className="ghost tiny" type="button" onClick={() => openMember(row.id)}>Aç</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {detail && (
        <form className="panel" onSubmit={onSave}>
          <h2>{detail.fullName || detail.email}</h2>
          <div className="grid">
            <label>E-posta
              <input value={email} onChange={(event) => setEmail(event.target.value)} disabled={detail.protectedAdmin} />
            </label>
            <label>Ad
              <input value={fullName} onChange={(event) => setFullName(event.target.value)} />
            </label>
            <label className="check">
              <input type="checkbox" checked={admin} disabled={locked} onChange={(event) => setAdmin(event.target.checked)} />
              Admin
            </label>
            <label className="check">
              <input type="checkbox" checked={active} disabled={locked} onChange={(event) => setActive(event.target.checked)} />
              Hesap aktif
            </label>
          </div>
          {detail.protectedAdmin && <p>Ana admin hesabının rolü, durumu ve e-postası kilitli.</p>}
          {detail.self && !detail.protectedAdmin && <p>Kendi rolünü ve hesap durumunu buradan değiştiremezsin.</p>}
          <dl className="facts member-facts">
            <div><dt>Oturum</dt><dd>{detail.online ? "Çevrimiçi" : "Çevrimdışı"}</dd></div>
            <div><dt>Son giriş</dt><dd>{when(detail.lastLoginAt)}</dd></div>
            <div><dt>Son çıkış</dt><dd>{when(detail.lastLogoutAt)}</dd></div>
            <div><dt>Kayıt</dt><dd>{when(detail.createdAt)}</dd></div>
            <div><dt>Şehir</dt><dd>{detail.city || "—"}</dd></div>
            <div><dt>Bölüm</dt><dd>{detail.department || "—"}</dd></div>
            <div><dt>E-posta doğrulama</dt><dd>{detail.emailVerified ? "Doğrulandı" : "Bekliyor"}</dd></div>
            <div><dt>Giriş yolu</dt><dd>{detail.google ? "Google" : "Şifre"}</dd></div>
          </dl>
          <button className="scan" type="submit" disabled={saving}>{saving ? "Kaydediliyor…" : "Kaydet"}</button>
          <h3>Giriş ve çıkışlar</h3>
          {detail.logins.length === 0 ? <p>Henüz giriş kaydı yok. Bu liste bu güncellemeden sonraki girişlerle dolar.</p> : (
            <div className="member-table-wrap">
              <table className="member-table">
                <thead>
                  <tr><th>Giriş</th><th>Çıkış</th></tr>
                </thead>
                <tbody>
                  {detail.logins.map((row) => (
                    <tr key={row.loginAt}>
                      <td>{when(row.loginAt)}</td>
                      <td>{row.logoutAt ? when(row.logoutAt) : "Açık oturum"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </form>
      )}
    </div>
  );
}
