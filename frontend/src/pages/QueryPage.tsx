import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { api, type QueryLimit } from "../api";
import { useAuth } from "../auth";
import { Notice } from "../components/Notice";
import { registerPath } from "../next";
import { PUBLISHED_OPTIONS, publishedLabel, queryWhen, type PublishedWindow } from "../days";
import { ALL_SOURCES, loadStartWorkplaces } from "../startSearch";
import { SOURCE_LABEL, type JobSource, type MerkeziAtama, type Profile, type QueryRun } from "../types";
import { ALL_WORKPLACES, parseWorkplaceModes, WORKPLACE_OPTIONS, workplaceSummary, type WorkplaceMode } from "../workplace";

const STATUS_LABEL: Record<string, string> = {
  TAMAM: "Tamam",
  HATA: "Hata",
  ATLANDI: "Atlandı"
};

function waitLabel(seconds: number): string {
  const totalMinutes = Math.max(1, Math.ceil(seconds / 60));
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  if (hours > 0 && minutes > 0) {
    return `${hours} saat ${minutes} dakika`;
  }
  if (hours > 0) {
    return `${hours} saat`;
  }
  return `${minutes} dakika`;
}

function pause(ms: number) {
  return new Promise((resolve) => window.setTimeout(resolve, ms));
}

export function QueryPage() {
  const { user } = useAuth();
  const [profile, setProfile] = useState<Profile | null>(null);
  const [query, setQuery] = useState<QueryRun | null>(null);
  const [limit, setLimit] = useState<QueryLimit | null>(null);
  const [running, setRunning] = useState(false);
  const [error, setError] = useState("");
  const [hint, setHint] = useState("");
  const [checked, setChecked] = useState(false);
  const [atama, setAtama] = useState<MerkeziAtama | null>(null);
  const [picked, setPicked] = useState<JobSource[]>(ALL_SOURCES);
  const [published, setPublished] = useState<PublishedWindow>("");
  const [workplaces, setWorkplaces] = useState<WorkplaceMode[]>(ALL_WORKPLACES);
  const watching = useRef(false);
  const alive = useRef(true);

  useEffect(() => {
    api.merkeziAtama().then(setAtama).catch(() => undefined);
  }, []);

  useEffect(() => {
    alive.current = true;
    Promise.all([api.profile(), api.latestQuery(), api.queryLimit()])
      .then(([nextProfile, nextQuery, nextLimit]) => {
        if (!alive.current) return;
        setProfile(nextProfile);
        setQuery(nextQuery);
        setLimit(nextLimit);
        if (nextQuery?.publishedWindow === "1d" || nextQuery?.publishedWindow === "7d"
          || nextQuery?.publishedWindow === "30d" || nextQuery?.publishedWindow === "90d"
          || nextQuery?.publishedWindow === "180d" || nextQuery?.publishedWindow === "365d") {
          setPublished(nextQuery.publishedWindow);
        }
        if (nextQuery) {
          setWorkplaces(parseWorkplaceModes(nextQuery.workplaceModes));
        } else {
          setWorkplaces(loadStartWorkplaces());
        }
        if (nextQuery?.status === "RUNNING") {
          setRunning(true);
          void watch();
        }
      })
      .catch((err: Error) => {
        if (alive.current) setError(err.message);
      })
      .finally(() => {
        if (alive.current) setChecked(true);
      });
    return () => {
      alive.current = false;
    };
  }, []);

  async function watch() {
    if (watching.current) return;
    watching.current = true;
    try {
      while (alive.current) {
        await pause(1500);
        if (!alive.current) return;
        const latest = await api.latestQuery();
        if (!alive.current) return;
        setQuery(latest);
        if (!latest || latest.status !== "RUNNING") {
          if (latest?.status === "FAILED") {
            setError("Sorgulama tamamlanamadı. Yeniden deneyebilirsin.");
          }
          setLimit(await api.queryLimit());
          setRunning(false);
          return;
        }
      }
    } catch (err) {
      if (alive.current) {
        setError(err instanceof Error ? err.message : "Sorgulama tamamlanamadı.");
        setRunning(false);
      }
    } finally {
      watching.current = false;
    }
  }

  async function scan() {
    setError("");
    if (!profile?.ready) {
      setHint("profile");
      return;
    }
    if (workplaces.length === 0) {
      setHint("workplace");
      return;
    }
    if (picked.length === 0) {
      setHint("source");
      return;
    }
    if (waiting) {
      setHint("wait");
      return;
    }
    setHint("");
    setRunning(true);
    try {
      const started = await api.query(picked, published, workplaces);
      setQuery(started);
      if (started.status === "RUNNING") {
        await watch();
      } else {
        setLimit(await api.queryLimit());
        setRunning(false);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Sorgulama tamamlanamadı.");
      api.queryLimit().then(setLimit).catch(() => undefined);
      setRunning(false);
    }
  }

  const guestUsed = Boolean(limit?.guest && limit.guestQueryUsed);
  const waiting = guestUsed || Boolean(limit && !limit.admin && !limit.guest && limit.remainingSeconds > 0);
  const allSelected = picked.length === ALL_SOURCES.length;

  function toggleAll() {
    setPicked(allSelected ? [] : ALL_SOURCES);
  }

  function toggleSource(source: JobSource) {
    setPicked((current) => current.includes(source)
      ? current.filter((item) => item !== source)
      : [...current, source]);
  }

  function toggleWorkplace(mode: WorkplaceMode) {
    setWorkplaces((current) => current.includes(mode)
      ? current.filter((item) => item !== mode)
      : [...current, mode]);
  }

  return (
    <div className="page">
      <header className="mast">
        <div>
          <p className="eyebrow">2. Sorgulama</p>
          <h1>İlanları tara</h1>
          <p className="lede">
            Kaynaklar arka planda da taranıp katalogda tutulur. Sorgula, kaynakları yeniler, profilinle
            kadro kadro karşılaştırır ve önceki eşleşme listesini yenisiyle değiştirir. Aynı ilan bir kez görünür.
            {!user
              ? " Kayıt olmadan bir kez sorgulayabilirsin. Sonuçları hesapta tutmak ve yeniden taramak için üye ol."
              : limit && !limit.admin && limit.cooldownMinutes > 0
                ? ` Üyeler ${limit.cooldownMinutes >= 60 && limit.cooldownMinutes % 60 === 0
                  ? `${limit.cooldownMinutes / 60} saatte bir`
                  : `${limit.cooldownMinutes} dakikada bir`} sorgulayabilir.`
                : ""}
          </p>
        </div>
        <div className="mast-actions">
          {guestUsed
            ? <Link className="scan" to={registerPath("/sorgula")}>Üye ol</Link>
            : (
              <button className="scan" type="button" onClick={scan} disabled={running || !checked}>
                {running ? "Taranıyor…" : "Sorgula"}
              </button>
            )}
          {query && query.status !== "RUNNING"
            ? <Link className="scan" to="/ilanlar">Eşleşen ilanları aç</Link>
            : (
              <button className="scan" type="button" onClick={() => setHint("query-first")}>
                Eşleşen ilanları aç
              </button>
            )}
        </div>
      </header>

      {hint === "query-first" && (
        <Notice title="Önce sorgulama yapınız">
          Eşleşen ilanları görmek için önce Sorgula düğmesine bas.
        </Notice>
      )}
      {hint === "profile" && (
        <Notice title="Önce profilini doldurmalısın" actionTo="/profil" actionLabel="Profili doldur">
          Şehir, bölüm, meslek, yetenek veya anahtar kelime kaydetmen yeterli. Sonra ilanları tarayabilirsin.
        </Notice>
      )}
      {hint === "workplace" && (
        <Notice title="Çalışma düzeni seç">
          Taramadan önce İş Yerinde, Uzaktan veya Hibrit seçeneklerinden en az birini işaretle.
        </Notice>
      )}
      {hint === "source" && (
        <Notice title="Kaynak seç">
          Taramadan önce en az bir kaynak işaretle.
        </Notice>
      )}
      {error && (
        <Notice tone="error" title="Sorgulama tamamlanamadı">{error}</Notice>
      )}
      {guestUsed && (
        <Notice title="Bir kerelik hakkını kullandın" actionTo={registerPath("/sorgula")} actionLabel="Üye ol">
          Sonuçları görmeye devam edebilirsin. Yeniden taramak için üye ol.
        </Notice>
      )}
      {(hint === "wait" || waiting) && !guestUsed && limit && (
        <Notice title="Biraz beklemen gerekiyor">
          Yeni sorgulama için {waitLabel(limit.remainingSeconds)} beklemen gerekiyor.
        </Notice>
      )}
      {atama?.catalogReady && (
        <Notice
          title={atama.profileReady ? `${atama.matchedCount} merkezi atama kadrosu` : "Merkezi atama açık"}
          actionTo="/merkezi-atama"
          actionLabel="Kadroları gör"
        >
          {atama.organization} {atama.code}. Tercihler {atama.preferenceStartLabel} – {atama.preferenceEndLabel}.
        </Notice>
      )}
      {checked && !profile?.ready && hint !== "profile" && (
        <Notice title="Önce profilini doldurmalısın" actionTo="/profil" actionLabel="Profili doldur">
          Şehir, bölüm, meslek, yetenek veya anahtar kelime kaydetmen yeterli. KPSS isteğe bağlıdır.
        </Notice>
      )}

      <section className="panel source-pick">
        <label className="query-window">
          Yayın tarihi
          <select
            value={published}
            disabled={running}
            onChange={(event) => setPublished(event.target.value as PublishedWindow)}
          >
            {PUBLISHED_OPTIONS.map((option) => (
              <option key={option.value || "all"} value={option.value}>{option.label}</option>
            ))}
          </select>
        </label>
        <p className="quiet pick-title">Çalışma düzeni</p>
        <div className="license-row workplace-row">
          {WORKPLACE_OPTIONS.map((option) => (
            <label key={option.value} className="check">
              <input
                type="checkbox"
                checked={workplaces.includes(option.value)}
                disabled={running}
                onChange={() => toggleWorkplace(option.value)}
              />
              {option.label}
            </label>
          ))}
        </div>
        <p className="quiet pick-title">Kaynaklar</p>
        <label className="check">
          <input type="checkbox" checked={allSelected} onChange={toggleAll} />
          Tümünü seç
        </label>
        <div className="license-row">
          {ALL_SOURCES.map((source) => (
            <label key={source} className="check">
              <input type="checkbox" checked={picked.includes(source)} onChange={() => toggleSource(source)} />
              {SOURCE_LABEL[source]}
            </label>
          ))}
        </div>
      </section>

      {checked && (
        <p className="quiet last-query">
          {query
            ? `Son sorgulama: ${queryWhen(query.finishedAt ?? query.startedAt)} · ${publishedLabel(query.publishedWindow)} · ${workplaceSummary(query.workplaceModes)}`
            : "Henüz sorgulama yapılmadı."}
        </p>
      )}

      {running && (
        <p className="wait">
          Kariyer Kapısı, Kamu İlan, Resmî Gazete, ÇŞB, ilan.gov.tr, İŞKUR, TÜBİTAK, LinkedIn ve Kariyer.net okunuyor. Bu birkaç dakika sürebilir. Başka sekmeye geçsen de tarama sürer.
        </p>
      )}

      {query && query.status !== "RUNNING" && (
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
        </>
      )}
    </div>
  );
}
