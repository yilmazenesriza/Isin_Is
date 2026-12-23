import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { Brand } from "../components/Brand";

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const [token, setToken] = useState(() => {
    const hash = window.location.hash.startsWith("#") ? window.location.hash.slice(1) : window.location.hash;
    return new URLSearchParams(hash).get("token") || params.get("token") || "";
  });
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (token && window.location.hash) {
      window.history.replaceState(null, "", "/sifre-yenile");
    }
  }, [token]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.resetPassword(token, password);
      navigate("/giris", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Şifre güncellenemedi.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-shell">
      <form className="auth-card" onSubmit={onSubmit}>
        <Brand />
        <h1>Yeni şifre</h1>
        <p className="lede">E-postadaki bağlantıdaki kod burada durur. Yeni şifren en az 8 karakter olsun ve harf ile rakam içersin.</p>
        {error && <p className="banner">{error}</p>}
        <label>Sıfırlama kodu<input value={token} onChange={(event) => setToken(event.target.value)} required /></label>
        <label>Yeni şifre<input type="password" autoComplete="new-password" value={password} onChange={(event) => setPassword(event.target.value)} minLength={8} required /></label>
        <button className="scan" type="submit" disabled={busy}>{busy ? "Kaydediliyor…" : "Şifreyi kaydet"}</button>
        <p className="quiet"><Link to="/giris">Girişe dön</Link></p>
      </form>
    </div>
  );
}
