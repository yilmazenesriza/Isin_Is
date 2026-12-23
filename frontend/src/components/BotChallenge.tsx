import { useEffect, useState } from "react";
import { api } from "../api";

export interface ChallengeState {
  id: string;
  answer: string;
  website: string;
}

export function BotChallenge({ value, onChange, reloadKey = 0 }: { value: ChallengeState; onChange: (value: ChallengeState) => void; reloadKey?: number }) {
  const [question, setQuestion] = useState("");
  const [error, setError] = useState("");

  async function load() {
    setError("");
    try {
      const challenge = await api.challenge();
      setQuestion(challenge.question);
      onChange({ id: challenge.id, answer: "", website: "" });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Doğrulama sorusu alınamadı.");
    }
  }

  useEffect(() => {
    load().catch(() => undefined);
  }, [reloadKey]);

  return (
    <div className="challenge">
      <label>Doğrulama: {question || "soru yükleniyor"}
        <input
          inputMode="numeric"
          value={value.answer}
          onChange={(event) => onChange({ ...value, answer: event.target.value })}
          required
        />
      </label>
      <label className="hp" aria-hidden="true">
        Website
        <input tabIndex={-1} autoComplete="off" value={value.website} onChange={(event) => onChange({ ...value, website: event.target.value })} />
      </label>
      <button className="ghost" type="button" onClick={() => load()}>Yeni soru</button>
      {error && <p className="banner">{error}</p>}
    </div>
  );
}

export function emptyChallenge(): ChallengeState {
  return { id: "", answer: "", website: "" };
}
