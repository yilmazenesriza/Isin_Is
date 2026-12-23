import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { api } from "../api";
import { BotChallenge, emptyChallenge } from "../components/BotChallenge";
import { Brand } from "../components/Brand";

export function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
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
    setMessage("");
    try {
      const result = await api.forgotPassword(email, challenge.id, challenge.answer, challenge.website);
      setMessage(result.message);
    } catch (err) {
      setError(err instanceof Error ? err.message : "İstek tamamlanamadı.");
    } finally {
      setBusy(false);
      renewChallenge();
    }
  }

  return (
    <div className="auth-shell">
      <form className="auth-card" onSubmit={onSubmit}>
        <Brand />
        <h1>Şifremi unuttum</h1>
        <p className="lede">Hesabının e-postasını yaz. Kayıtlıysa sıfırlama bağlantısı gelir.</p>
        {error && <p className="banner">{error}</p>}
        {message && <p className="banner ok">{message}</p>}
        <label>E-posta<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
        <BotChallenge value={challenge} onChange={setChallenge} reloadKey={challengeRound} />
        <button className="scan" type="submit" disabled={busy}>{busy ? "Gönderiliyor…" : "Bağlantı gönder"}</button>
        <p className="quiet"><Link to="/giris">Girişe dön</Link></p>
      </form>
    </div>
  );
}
