import { useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { RedirectIfAuthed, useAuth } from "../auth";
import { BotChallenge, emptyChallenge } from "../components/BotChallenge";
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
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [challenge, setChallenge] = useState(emptyChallenge);
  const [challengeRound, setChallengeRound] = useState(0);

  function renewChallenge() {
    setChallenge(emptyChallenge());
    setChallengeRound((round) => round + 1);
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const session = await api.login(email, password, challenge.id, challenge.answer, challenge.website);
      await refresh();
      await applyProfileDraft().catch(() => undefined);
      navigate(session.privacyAccepted && session.termsAccepted ? next : "/onay", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Giriş yapılamadı.");
      renewChallenge();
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
          {notice && <p className="banner ok">{notice}</p>}
          <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Şifre<input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
          <BotChallenge value={challenge} onChange={setChallenge} reloadKey={challengeRound} />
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
              onClick={() => setError("Google ile giriş şu an kullanılamıyor.")}
            >
              Google ile devam et
            </button>
          )}
          <p className="quiet">
            <button
              className="ghost"
              type="button"
              disabled={busy}
              onClick={async () => {
                setBusy(true);
                setNotice("");
                setError("");
                try {
                  const result = await api.resendVerification(email, challenge.id, challenge.answer, challenge.website);
                  setNotice(result.message);
                } catch (err) {
                  setError(err instanceof Error ? err.message : "Bağlantı gönderilemedi.");
                } finally {
                  setBusy(false);
                  renewChallenge();
                }
              }}
            >
              Doğrulama bağlantısını yeniden gönder
            </button>
          </p>
          <p className="quiet"><Link to="/sifremi-unuttum">Şifremi unuttum</Link></p>
          <p className="quiet">Hesabın yok mu? <Link to={registerPath(next === "/" ? null : next)}>Kayıt ol</Link></p>
        </form>
      </div>
    </RedirectIfAuthed>
  );
}
