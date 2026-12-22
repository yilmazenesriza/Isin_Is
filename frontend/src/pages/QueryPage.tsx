import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, type QueryLimit } from "../api";
import { SOURCE_LABEL, type Profile, type QueryRun } from "../types";

const STATUS_LABEL: Record<string, string> = {
  TAMAM: "Tamam",
  HATA: "Hata",
  ATLANDI: "Atlandı"
};

function waitLabel(seconds: number): string {
  const hours = Math.floor(seconds / 3600);
  const minutes = Math.ceil((seconds % 3600) / 60);
  if (hours > 0 && minutes > 0) {
    return `${hours} saat ${minutes} dakika`;
  }
  if (hours > 0) {
    return `${hours} saat`;
  }
  return `${Math.max(1, minutes)} dakika`;
}

export function QueryPage() {
  const [profile, setProfile] = useState<Profile | null>(null);
  const [query, setQuery] = useState<QueryRun | null>(null);
  const [limit, setLimit] = useState<QueryLimit | null>(null);
  const [running, setRunning] = useState(false);
  const [error, setError] = useState("");
  const [checked, setChecked] = useState(false);

  useEffect(() => {
    Promise.all([api.profile(), api.latestQuery(), api.queryLimit()])
      .then(([nextProfile, nextQuery, nextLimit]) => {
        setProfile(nextProfile);
        setQuery(nextQuery);
        setLimit(nextLimit);
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setChecked(true));
  }, []);

  async function scan() {
    setRunning(true);
    setError("");
    try {
      setQuery(await api.query());
      setLimit(await api.queryLimit());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Sorgulama tamamlanamadı.");
      api.queryLimit().then(setLimit).catch(() => undefined);
    } finally {
      setRunning(false);
    }
  }

  const waiting = Boolean(limit && !limit.admin && limit.remainingSeconds > 0);

  return (
    <div className="page">
      <header className="mast">
        <div>
          <p className="eyebrow">2. Sorgulama</p>
          <h1>İlanları tara</h1>
          <p className="lede">
            Kamu kaynakları arka planda da taranıp katalogda tutulur. Sorgula, kaynakları yeniler, profilinle
            kadro kadro karşılaştırır ve önceki eşleşme listesini yenisiyle değiştirir. Aynı ilan bir kez görünür.
            {limit && !limit.admin && limit.cooldownMinutes > 0
              ? ` Üyeler ${limit.cooldownMinutes >= 60 && limit.cooldownMinutes % 60 === 0
                ? `${limit.cooldownMinutes / 60} saatte bir`
                : `${limit.cooldownMinutes} dakikada bir`} sorgulayabilir.`
              : ""}
          </p>
        </div>
        <button className="scan" type="button" onClick={scan} disabled={running || !profile?.ready || waiting}>
          {running ? "Taranıyor…" : waiting ? "Bekle" : "Sorgula"}
        </button>
      </header>

      {error && <p className="banner">{error}</p>}
      {waiting && limit && (
        <p className="banner">Yeni sorgulama için {waitLabel(limit.remainingSeconds)} beklemen gerekiyor.</p>
      )}

      {checked && !profile?.ready && (
        <section className="callout">
          <h2>Önce profilini kaydet</h2>
          <p>Bölüm, meslek, KPSS, yetenek veya anahtar kelime olmadan eşleştirme yapılmaz.</p>
          <Link to="/">Profil sekmesine git</Link>
        </section>
      )}

      {running && (
        <p className="wait">
          Kariyer Kapısı, Kamu İlan, Resmî Gazete, ÇŞB, ilan.gov.tr, İŞKUR, TÜBİTAK, LinkedIn ve Kariyer.net okunuyor. Bu bir dakika sürebilir.
        </p>
      )}

      {query && (
        <>
          <section className="stats">
            <div><b>{query.totalMatchCount}</b><span>Eşleşen ilan</span></div>
            <div><b>{query.sources.reduce((sum, source) => sum + source.fetched, 0)}</b><span>Okunan ilan</span></div>
            <div><b>{query.sources.filter((source) => source.status === "TAMAM").length}</b><span>Ulaşılabilen kaynak</span></div>
          </section>
          <section className="sources">
            {query.sources.map((source) => (
              <article key={source.source} className={source.status === "HATA" ? "bad" : ""}>
                <header>
                  <strong>{SOURCE_LABEL[source.source]}</strong>
                  <span>{STATUS_LABEL[source.status] ?? source.status}</span>
                </header>
                <p>{source.message}</p>
                <small>{source.fetched} ilan okundu · {source.matched} eşleşme</small>
              </article>
            ))}
          </section>
          <p className="after-scan">
            <Link to="/ilanlar">Eşleşen ilanları aç</Link>
          </p>
        </>
      )}
    </div>
  );
}
