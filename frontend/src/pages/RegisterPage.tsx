import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { api } from "../api";
import { RedirectIfAuthed, useAuth } from "../auth";

export function RegisterPage() {
  const { refresh, googleEnabled } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.register(email, password);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Kayıt olmadı.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <RedirectIfAuthed>
      <div className="auth-shell">
        <form className="auth-card" onSubmit={onSubmit}>
          <a className="brand" href="/kayit">İşin İş</a>
          <h1>Kayıt ol</h1>
          <p className="lede">E-posta ve en az 8 karakterlik bir şifre yeterli. İstersen Google ile de açabilirsin.</p>
          {error && <p className="banner">{error}</p>}
          <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Şifre<input type="password" autoComplete="new-password" value={password} onChange={(event) => setPassword(event.target.value)} minLength={8} required /></label>
          <button className="scan" type="submit" disabled={busy}>{busy ? "Kaydediliyor…" : "Hesap oluştur"}</button>
          {googleEnabled && (
            <a className="ghost google" href="/oauth2/authorization/google">Google ile devam et</a>
          )}
          <p className="quiet">Zaten hesabın var mı? <Link to="/giris">Giriş yap</Link></p>
        </form>
      </div>
    </RedirectIfAuthed>
  );
}
