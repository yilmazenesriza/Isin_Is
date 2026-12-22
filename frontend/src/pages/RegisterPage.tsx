import { useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { RedirectIfAuthed, useAuth } from "../auth";
import { Brand } from "../components/Brand";
import { applyProfileDraft } from "../draft";
import { loginPath, safeInternalPath } from "../next";

export function RegisterPage() {
  const { refresh, googleEnabled } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const next = safeInternalPath(params.get("next"));
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [privacy, setPrivacy] = useState(false);
  const [terms, setTerms] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!privacy || !terms) {
      setError("Kayıt için aydınlatma metnini okuman ve kullanım koşullarını kabul etmen gerekir.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await api.register(email, password, privacy, terms);
      await refresh();
      await applyProfileDraft().catch(() => undefined);
      navigate(next, { replace: true });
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
          <Brand />
          <h1>Kayıt ol</h1>
          <p className="lede">E-posta ve en az 8 karakterlik bir şifre yeterli. Bu hesap kişisel çalışma alanında da kullanılır.</p>
          {error && <p className="banner">{error}</p>}
          <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Şifre<input type="password" autoComplete="new-password" value={password} onChange={(event) => setPassword(event.target.value)} minLength={8} required /></label>
          <label className="check">
            <input type="checkbox" checked={privacy} onChange={(event) => setPrivacy(event.target.checked)} />
            <span><Link to="/kvkk">KVKK aydınlatma metnini</Link> okudum.</span>
          </label>
          <label className="check">
            <input type="checkbox" checked={terms} onChange={(event) => setTerms(event.target.checked)} />
            <span><Link to="/kosullar">Kullanım koşullarını</Link> kabul ediyorum.</span>
          </label>
          <button className="scan" type="submit" disabled={busy}>{busy ? "Kaydediliyor…" : "Hesap oluştur"}</button>
          <button
            className="ghost google"
            type="button"
            disabled={busy}
            onClick={async () => {
              setError("");
              if (!privacy || !terms) {
                setError("Kayıt için aydınlatma metnini okuman ve kullanım koşullarını kabul etmen gerekir.");
                return;
              }
              if (!googleEnabled) {
                setError("Google ile üye olmak için GOOGLE_CLIENT_ID ve GOOGLE_CLIENT_SECRET tanımlanmalı.");
                return;
              }
              try {
                await api.consentIntent(privacy, terms);
                sessionStorage.setItem("isinis_next", next);
                window.location.href = "/oauth2/authorization/google";
              } catch (err) {
                setError(err instanceof Error ? err.message : "Onay kaydedilemedi.");
              }
            }}
          >
            Google ile devam et
          </button>
          <p className="quiet">Zaten hesabın var mı? <Link to={loginPath(next === "/" ? null : next)}>Giriş yap</Link></p>
        </form>
      </div>
    </RedirectIfAuthed>
  );
}
