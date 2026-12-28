import { useEffect, useState, type FormEvent } from "react";
import { api, type CvAnalysis } from "../api";

export function CvAnalysisPage() {
  const [text, setText] = useState("");
  const [targetJob, setTargetJob] = useState("");
  const [file, setFile] = useState<File | null>(null);
  const [ready, setReady] = useState<boolean | null>(null);
  const [result, setResult] = useState<CvAnalysis | null>(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.cvAnalysisStatus()
      .then((status) => setReady(status.ready))
      .catch(() => setReady(false));
  }, []);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!file && text.trim().length < 80) {
      setError("PDF yükle veya CV metnini yapıştır.");
      return;
    }
    setBusy(true);
    setError("");
    setResult(null);
    try {
      setResult(await api.analyzeCv(text, file, targetJob));
    } catch (err) {
      setError(err instanceof Error ? err.message : "CV analizi tamamlanamadı.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">CV Analizi</p>
          <h1>Yapay zeka ile CV’ni incele</h1>
          <p className="lede">PDF yükle veya metni yapıştır. Analiz Google Gemini ile yapılır. CV saklanmaz, işverene gönderilmez. Sonuç bir işe alım kararı değildir.</p>
        </div>
      </header>
      {ready === false && <p className="banner">CV analizi şu an kullanılamıyor. Biraz sonra yeniden dene.</p>}
      {error && <p className="banner">{error}</p>}
      <form className="panel cv-form" onSubmit={onSubmit}>
        <label>PDF
          <input
            type="file"
            accept="application/pdf,.pdf"
            onChange={(event) => setFile(event.target.files?.[0] ?? null)}
          />
        </label>
        <label>veya CV metni
          <textarea
            rows={10}
            value={text}
            onChange={(event) => setText(event.target.value)}
            placeholder="CV metnini buraya yapıştır. PDF yüklersen bu alan kullanılmaz."
          />
        </label>
        <label>Hedef ilan, isteğe bağlı
          <textarea
            rows={4}
            value={targetJob}
            onChange={(event) => setTargetJob(event.target.value)}
            placeholder="Başvuracağın ilanın şartlarını yapıştırırsan öneriler o ilana göre yazılır."
          />
        </label>
        <button className="scan" type="submit" disabled={busy || ready === false}>
          {busy ? "İnceleniyor…" : "CV’yi analiz et"}
        </button>
      </form>
      {result && (
        <div className="cv-result">
          <section className="panel">
            <h2>Özet</h2>
            <p>{result.summary}</p>
            {result.readability && <p>{result.readability}</p>}
          </section>
          <ResultList title="Güçlü yanlar" items={result.strengths} />
          <ResultList title="Eksik veya net olmayanlar" items={result.gaps} />
          <ResultList title="Öneriler" items={result.suggestions} />
          <section className="panel">
            <h2>CV’den okunanlar</h2>
            <p>Meslek: {result.occupation || "Belirtilmemiş"}</p>
            <p>Bölüm: {result.department || "Belirtilmemiş"}</p>
            <p>Şehir: {result.city || "Belirtilmemiş"}</p>
            {result.skills.length > 0 && <p>Yetenekler: {result.skills.join(", ")}</p>}
          </section>
        </div>
      )}
    </div>
  );
}

function ResultList({ title, items }: { title: string; items: string[] }) {
  if (items.length === 0) return null;
  return (
    <section className="panel">
      <h2>{title}</h2>
      <ul>
        {items.map((item) => <li key={item}>{item}</li>)}
      </ul>
    </section>
  );
}
