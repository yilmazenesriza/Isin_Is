import { useState, type FormEvent } from "react";
import { api } from "../api";
import { BotChallenge, emptyChallenge } from "../components/BotChallenge";

const CONTACT_EMAIL = "isinis@isinis.com.tr";

export function ContactPage() {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [done, setDone] = useState("");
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
    setDone("");
    try {
      const result = await api.contact(name, email, message, challenge.id, challenge.answer, challenge.website);
      setDone(result.message);
      setMessage("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "İleti gönderilemedi.");
    } finally {
      setBusy(false);
      renewChallenge();
    }
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">İletişim</p>
          <h1>Bize ulaşın</h1>
          <p className="lede">
            Soru, öneri veya bir sorun için yazabilirsin. E-posta adresimiz{" "}
            <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a>.
          </p>
        </div>
      </header>
      <form className="panel contact-form" onSubmit={onSubmit}>
        {error && <p className="banner">{error}</p>}
        {done && <p className="banner ok">{done}</p>}
        <label>Ad<input value={name} onChange={(event) => setName(event.target.value)} required maxLength={120} /></label>
        <label>E-posta<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
        <label>Mesaj<textarea value={message} onChange={(event) => setMessage(event.target.value)} required minLength={10} maxLength={2000} rows={6} /></label>
        <BotChallenge value={challenge} onChange={setChallenge} reloadKey={challengeRound} />
        <p className="quiet">Formdaki ad, e-posta ve mesaj yanıt için işlenir. İçerik uygulama veritabanına yazılmaz; isinis.com.tr posta kutusuna e-posta olarak gider. Sağlık, kimlik veya şifre yazma. Ayrıntı: <a href="/kvkk">KVKK aydınlatma metni</a>.</p>
        <button className="scan" type="submit" disabled={busy}>{busy ? "Gönderiliyor…" : "Gönder"}</button>
      </form>
    </div>
  );
}
