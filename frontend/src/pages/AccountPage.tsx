import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";

export function AccountPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function download() {
    setError("");
    try {
      const data = await api.exportAccount();
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "isinis-verilerim.json";
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Veriler indirilemedi.");
    }
  }

  async function onDelete(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.deleteAccount(email);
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
        <p>Hesap, profil ve eşleşme özetin JSON dosyası olarak iner.</p>
        <button className="scan" type="button" onClick={download}>Verilerimi indir</button>
      </section>
      <section className="panel">
        <h2>Hesabı sil</h2>
        <p>Silme geri alınamaz. Ayrıntılar <Link to="/hesap-silme">hesap silme</Link> sayfasındadır.</p>
        <form className="contact-form" onSubmit={onDelete}>
          <label>Onay için e-postanı yaz
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          <button className="ghost" type="submit" disabled={busy}>{busy ? "Siliniyor…" : "Hesabımı sil"}</button>
        </form>
      </section>
    </div>
  );
}
