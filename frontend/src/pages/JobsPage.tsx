import { useEffect, useMemo, useState } from "react";
import { api } from "../api";
import { useAuth } from "../auth";
import { JobCard } from "../components/JobCard";
import { Notice } from "../components/Notice";
import { registerPath } from "../next";
import { isExpired, PUBLISHED_OPTIONS, publishedWithin, type PublishedWindow } from "../days";
import { SOURCE_LABEL, type JobSource, type Match, type MerkeziAtama, type Sector } from "../types";
import { ALL_WORKPLACES, classifyWorkplace, parseWorkplaceModes, WORKPLACE_OPTIONS, type WorkplaceMode } from "../workplace";

const sources: Array<JobSource | ""> = [
  "", "KAMUILAN", "KARIYER_KAPISI", "RESMI_GAZETE", "CSB_YEREL", "ILAN_GOV", "ISKUR", "TUBITAK", "LINKEDIN", "KARIYER_NET"
];

function isIstanbulCity(value: string | null | undefined): boolean {
  if (!value) return false;
  return value.toLocaleLowerCase("tr").includes("istanbul");
}

export function JobsPage() {
  const { user } = useAuth();
  const [sector, setSector] = useState<Sector | "">("");
  const [source, setSource] = useState<JobSource | "">("");
  const [city, setCity] = useState("");
  const [published, setPublished] = useState<PublishedWindow>("");
  const [workplaces, setWorkplaces] = useState<WorkplaceMode[]>(ALL_WORKPLACES);
  const [query, setQuery] = useState("");
  const [matches, setMatches] = useState<Match[]>([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [atama, setAtama] = useState<MerkeziAtama | null>(null);

  useEffect(() => {
    api.merkeziAtama().then(setAtama).catch(() => undefined);
  }, []);

  useEffect(() => {
    let cancelled = false;
    api.latestQuery().then((latest) => {
      if (!cancelled && latest) {
        setWorkplaces(parseWorkplaceModes(latest.workplaceModes));
      }
    }).catch(() => undefined);
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError("");
    api.matches({
      sector: sector || undefined,
      source: source || undefined
    }).then((rows) => {
      if (!cancelled) setMatches(rows);
    }).catch((err: Error) => {
      if (!cancelled) setError(err.message);
    }).finally(() => {
      if (!cancelled) setLoading(false);
    });
    return () => {
      cancelled = true;
    };
  }, [sector, source]);

  function toggleWorkplace(mode: WorkplaceMode) {
    setWorkplaces((current) => current.includes(mode)
      ? current.filter((item) => item !== mode)
      : [...current, mode]);
  }

  const cities = useMemo(() => {
    const names = new Set<string>();
    let hasIstanbul = false;
    for (const match of matches) {
      const value = match.job.city;
      if (!value) continue;
      if (isIstanbulCity(value)) {
        hasIstanbul = true;
        continue;
      }
      names.add(value);
    }
    const list = [...names].sort((a, b) => a.localeCompare(b, "tr"));
    if (hasIstanbul) {
      list.unshift("İstanbul (tümü)");
    }
    return list;
  }, [matches]);

  const visible = useMemo(() => {
    const needle = query.trim().toLocaleLowerCase("tr");
    return matches
      .filter((match) => !isExpired(match.job.deadline))
      .filter((match) => publishedWithin(match.job.publishedAt, published))
      .filter((match) => workplaces.includes(classifyWorkplace(match.job)))
      .filter((match) => {
        if (!city) return true;
        if (city === "İstanbul (tümü)") return isIstanbulCity(match.job.city);
        return match.job.city === city;
      })
      .filter((match) => {
        if (!needle) {
          return true;
        }
        const hay = `${match.job.title} ${match.job.organization} ${match.job.city ?? ""}`.toLocaleLowerCase("tr");
        return hay.includes(needle);
      })
      .sort((a, b) => {
        const left = a.job.deadline ?? "9999-99-99";
        const right = b.job.deadline ?? "9999-99-99";
        return left.localeCompare(right) || b.score - a.score;
      });
  }, [matches, city, query, published, workplaces]);

  return (
    <div className="page wide">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Eşleşen ilanlar</p>
          <h1>Sana uyan ilanlar</h1>
        </div>
        <p className="count">{loading ? "Yükleniyor…" : `${visible.length} ilan`}</p>
      </header>
      <div className="filters">
        <label className="grow">
          Ara
          <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Kurum, unvan veya şehir" />
        </label>
        <label>
          Şehir
          <select value={city} onChange={(event) => setCity(event.target.value)}>
            <option value="">Tüm iller</option>
            {cities.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        </label>
        <label>
          Tür
          <select value={sector} onChange={(event) => setSector(event.target.value as Sector | "")}>
            <option value="">Hepsi</option>
            <option value="KAMU">Kamu</option>
            <option value="OZEL">Özel</option>
          </select>
        </label>
        <label>
          Kaynak
          <select value={source} onChange={(event) => setSource(event.target.value as JobSource | "")}>
            {sources.map((item) => (
              <option key={item || "all"} value={item}>{item ? SOURCE_LABEL[item] : "Hepsi"}</option>
            ))}
          </select>
        </label>
        <label>
          Yayın tarihi
          <select value={published} onChange={(event) => setPublished(event.target.value as PublishedWindow)}>
            {PUBLISHED_OPTIONS.map((option) => (
              <option key={option.value || "all"} value={option.value}>{option.label}</option>
            ))}
          </select>
        </label>
        <fieldset className="workplace-filter">
          <legend>Çalışma düzeni</legend>
          <div className="license-row">
            {WORKPLACE_OPTIONS.map((option) => (
              <label key={option.value} className="check">
                <input
                  type="checkbox"
                  checked={workplaces.includes(option.value)}
                  onChange={() => toggleWorkplace(option.value)}
                />
                {option.label}
              </label>
            ))}
          </div>
        </fieldset>
      </div>
      {error && <p className="banner">{error}</p>}
      {atama?.catalogReady && (
        <Notice
          title={atama.profileReady ? `${atama.matchedCount} merkezi atama kadrosu` : "Merkezi atama açık"}
          actionTo="/merkezi-atama"
          actionLabel="Kadroları gör"
        >
          {atama.organization} {atama.code}. Tercihler {atama.preferenceStartLabel} – {atama.preferenceEndLabel}. Tercih ÖSYM’de yapılır.
        </Notice>
      )}
      {!user && !loading && visible.length > 0 && (
        <Notice title="Bu listeyi kaybetme" actionTo={registerPath("/ilanlar")} actionLabel="Üye ol">
          Sonuçları hesapta tutmak ve her sabah yeni ilan almak için üye ol. Üyelik ücretsizdir.
        </Notice>
      )}
      <section className="stack" aria-busy={loading}>
        {loading
          ? <p className="wait">Eşleşen ilanlar yükleniyor…</p>
          : visible.length === 0
            ? <p className="empty">Bu süzgeçte ilan yok. Sorgulama sekmesinden tarama başlatabilirsin.</p>
            : visible.map((match) => (
              <JobCard key={match.id} match={match} />
            ))}
      </section>
    </div>
  );
}
