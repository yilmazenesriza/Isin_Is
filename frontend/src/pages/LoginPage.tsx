import { useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { RedirectIfAuthed, useAuth } from "../auth";
import { Brand } from "../components/Brand";
import { applyProfileDraft } from "../draft";
import { registerPath, safeInternalPath } from "../next";

export function LoginPage() {
  const { refresh, googleEnabled } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const next = safeInternalPath(params.get("next"));
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(params.get("hata") === "google" ? "Google ile giriş tamamlanamadı." : "");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const session = await api.login(email, password);
      await refresh();
      await applyProfileDraft().catch(() => undefined);
      navigate(session.privacyAccepted && session.termsAccepted ? next : "/onay", { replace: true });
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
          <Brand />
          <h1>Giriş yap</h1>
          <p className="lede">Aynı hesap İşin İş ve kişisel çalışma alanında geçerlidir.</p>
          {error && <p className="banner">{error}</p>}
          <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Şifre<input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
          <button className="scan" type="submit" disabled={busy}>{busy ? "Giriş yapılıyor…" : "Giriş yap"}</button>
          {googleEnabled ? (
            <a
              className="ghost google"
              href="/oauth2/authorization/google"
              onClick={() => sessionStorage.setItem("isinis_next", next)}
            >
              Google ile devam et
            </a>
          ) : (
            <button
              className="ghost google"
              type="button"
              onClick={() => setError("Google ile giriş için GOOGLE_CLIENT_ID ve GOOGLE_CLIENT_SECRET tanımlanmalı.")}
            >
              Google ile devam et
            </button>
          )}
          <p className="quiet"><Link to="/sifremi-unuttum">Şifremi unuttum</Link></p>
          <p className="quiet">Hesabın yok mu? <Link to={registerPath(next === "/" ? null : next)}>Kayıt ol</Link></p>
        </form>
      </div>
    </RedirectIfAuthed>
  );
}
