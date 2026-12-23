import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";

export function AccountPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const needsPassword = Boolean(user?.password);
  const needsGoogle = Boolean(user?.google) && !needsPassword;
  const googleReady = Boolean(user?.reauthReady);

  async function download(event: FormEvent) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const data = await api.exportAccount(email, password);
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "isinis-verilerim.json";
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Veriler indirilemedi.");
    } finally {
      setBusy(false);
    }
  }

  async function onDelete(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.deleteAccount(email, password);
      await logout();
      navigate("/", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Hesap silinemedi.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Hesap</p>
          <h1>Verilerin ve hesabın</h1>
          <p className="lede">Kayıtlı e-posta: {user?.email}. Verilerini indirebilir veya hesabını silebilirsin.</p>
        </div>
      </header>
      {error && <p className="banner">{error}</p>}
      <section className="panel">
        <h2>Verilerimi indir</h2>
        <p>Hesap, profil ve eşleşme özetin JSON dosyası olarak iner. Onay için e-postanı{needsPassword ? " ve şifreni" : ""} yaz.{needsGoogle ? " Yalnız Google hesabında önce Google ile yeniden doğrula." : ""}</p>
        {needsGoogle && !googleReady && (
          <button
            className="ghost"
            type="button"
            onClick={async () => {
              setError("");
              try {
                await api.reauthIntent();
                window.location.href = "/oauth2/authorization/google";
              } catch (err) {
                setError(err instanceof Error ? err.message : "Google doğrulaması başlatılamadı.");
              }
            }}
          >
            Google ile doğrula
          </button>
        )}
        {needsGoogle && googleReady && <p className="banner ok">Google doğrulaması tamam. İşleme devam edebilirsin.</p>}
        <form className="contact-form" onSubmit={download}>
          <label>E-posta
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          {needsPassword && (
            <label>Şifre
              <input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
            </label>
          )}
          <button className="scan" type="submit" disabled={busy}>{busy ? "Hazırlanıyor…" : "Verilerimi indir"}</button>
        </form>
      </section>
      <section className="panel">
        <h2>Hesabı sil</h2>
        <p>Silme geri alınamaz. Ayrıntılar <Link to="/hesap-silme">hesap silme</Link> sayfasındadır.</p>
        <form className="contact-form" onSubmit={onDelete}>
          <label>Onay için e-postanı yaz
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          {needsPassword && (
            <label>Şifre
              <input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
            </label>
          )}
          <button className="ghost" type="submit" disabled={busy}>{busy ? "Siliniyor…" : "Hesabımı sil"}</button>
        </form>
      </section>
    </div>
  );
}
