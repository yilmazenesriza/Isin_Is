import { useState, type FormEvent } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { RedirectIfAuthed, useAuth } from "../auth";

export function LoginPage() {
  const { refresh, googleEnabled } = useAuth();
  const [params] = useSearchParams();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(params.get("hata") === "google" ? "Google ile giriş tamamlanamadı." : "");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.login(email, password);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Giriş yapılamadı.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <RedirectIfAuthed>
      <div className="auth-shell">
        <form className="auth-card" onSubmit={onSubmit}>
          <a className="brand" href="/giris">İşin İş</a>
          <h1>Giriş yap</h1>
          <p className="lede">Profilin ve eşleşmelerin yalnızca senin hesabında durur.</p>
          {error && <p className="banner">{error}</p>}
          <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Şifre<input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
          <button className="scan" type="submit" disabled={busy}>{busy ? "Giriş yapılıyor…" : "Giriş yap"}</button>
          {googleEnabled && (
            <a className="ghost google" href="/oauth2/authorization/google">Google ile devam et</a>
          )}
          <p className="quiet">Hesabın yok mu? <Link to="/kayit">Kayıt ol</Link></p>
        </form>
      </div>
    </RedirectIfAuthed>
  );
}
