import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";
import { Notice } from "../components/Notice";
import { daysLeft } from "../days";
import { useMerkeziList } from "../merkeziList";
import { loginPath, registerPath } from "../next";
import type { MerkeziAtama, MerkeziCadre } from "../types";

function levelLabel(level: string): string {
  if (level === "LISE") return "Ortaöğretim";
  if (level === "ONLISANS") return "Ön lisans";
  return "Lisans";
}

export function MerkeziAtamaPage() {
  const { user, loading: authLoading } = useAuth();
  const [data, setData] = useState<MerkeziAtama | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [query, setQuery] = useState("");
  const [citiesPicked, setCitiesPicked] = useState<string[]>([]);
  const [cityPick, setCityPick] = useState("");
  const [verdict, setVerdict] = useState("");
  const [tab, setTab] = useState<"kadrolar" | "liste">("kadrolar");
  const list = useMerkeziList(user?.email ?? null, authLoading, data?.catalogReady ? data.maxPreferences : undefined);
  const picked = list.codes;
  const listReady = list.status === "ready";
  const [copied, setCopied] = useState("");
  const [shown, setShown] = useState(40);

  useEffect(() => {
    let cancelled = false;
    api.merkeziAtama()
      .then((next) => {
        if (!cancelled) setData(next);
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const byCode = useMemo(() => {
    const map = new Map<string, MerkeziCadre>();
    for (const cadre of data?.cadres ?? []) {
      map.set(cadre.code, cadre);
    }
    return map;
  }, [data]);

  const cities = useMemo(() => {
    const names = new Set<string>();
    for (const cadre of data?.cadres ?? []) {
      if (cadre.city) names.add(cadre.city);
    }
    return [...names].sort((a, b) => a.localeCompare(b, "tr"));
  }, [data]);

  const visible = useMemo(() => {
    const needle = query.trim().toLocaleLowerCase("tr");
    return (data?.cadres ?? []).filter((cadre) => {
      if (citiesPicked.length > 0 && (!cadre.city || !citiesPicked.includes(cadre.city))) return false;
      if (verdict && cadre.verdict !== verdict) return false;
      if (!needle) return true;
      const hay = `${cadre.title} ${cadre.organization} ${cadre.city ?? ""} ${cadre.code}`.toLocaleLowerCase("tr");
      return hay.includes(needle);
    });
  }, [data, query, citiesPicked, verdict]);

  useEffect(() => {
    setShown(40);
  }, [query, citiesPicked, verdict, data]);


  function toggle(code: string) {
    list.update((current) => {
      if (current.includes(code)) return current.filter((item) => item !== code);
      if (current.length >= (data?.maxPreferences ?? 30)) return current;
      return [...current, code];
    });
  }

  function move(code: string, direction: -1 | 1) {
    list.update((current) => {
      const index = current.indexOf(code);
      const next = index + direction;
      if (index < 0 || next < 0 || next >= current.length) return current;
      const copy = [...current];
      const [item] = copy.splice(index, 1);
      copy.splice(next, 0, item);
      return copy;
    });
  }

  async function copyCodes() {
    const text = picked.join("\n");
    try {
      await navigator.clipboard.writeText(text);
      setCopied("Kodlar kopyalandı.");
    } catch {
      setCopied(text);
    }
  }

  if (loading || authLoading) {
    return <div className="page wide"><p className="wait">Merkezi atama kadroları yükleniyor…</p></div>;
  }
  if (error || !data) {
    return <div className="page wide"><p className="banner">{error || "Kadrolar açılamadı."}</p></div>;
  }

  const left = daysLeft(data.preferenceEnd);

  return (
    <div className="page wide">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Merkezi atama · {data.code}</p>
          <h1>{data.organization}</h1>
          <p className="lede">{data.title}. Tercih {data.preferenceStartLabel} – {data.preferenceEndLabel} arasında ÖSYM’de yapılır.</p>
        </div>
        <p className="count">{data.profileReady ? `${data.matchedCount} uyan kadro` : "Profil bekleniyor"}</p>
      </header>

      <dl className="facts">
        <div><dt>Tercih kodu</dt><dd>{data.cadreCount.toLocaleString("tr-TR")}</dd></div>
        <div><dt>Kontenjan</dt><dd>{data.quotaTotal.toLocaleString("tr-TR")}</dd></div>
        <div><dt>Sana uyan</dt><dd>{data.uygunCount + data.kontrolCount}</dd></div>
        <div><dt>Kalan süre</dt><dd>{left || "Tarih yok"}</dd></div>
      </dl>

      {data.pendingGuideUrl && (
        <Notice title="ÖSYM yeni kılavuz yayınladı">
          {data.pendingGuideTitle || "Yeni merkezi atama kılavuzu"} çıktı.
          {" "}<a href={data.pendingGuideUrl} target="_blank" rel="noreferrer">Kılavuzu aç</a>
        </Notice>
      )}

      <Notice title="Tercih ÖSYM’de yapılır">
        Bu liste İşin İş karşılaştırmasıdır. En çok {data.maxPreferences} tercih, ücret {data.feeLabel}.
        {" "}Şu an 4/B veya 45/A sözleşmeliysen kılavuzdaki istisnalar dışında atanmazsın.
        {" "}<a href={data.guideUrl} target="_blank" rel="noreferrer">Kılavuzu aç</a>
        {" · "}
        <a href={data.applyUrl} target="_blank" rel="noreferrer">ÖSYM AİS</a>
      </Notice>

      {!data.profileReady && (
        <Notice title="Önce profilini doldur" actionTo="/profil" actionLabel="Profili doldur">
          ÖSYM nitelik kodu seçersen kadrolar ona göre süzülür. Seçmezsen bölüm/program kullanılır. İller bu sayfada seçilir.
        </Notice>
      )}
      {data.profileReady && (
        <p className="quiet last-query">
          {levelLabel(data.level)} tablosu · {data.kpssType} · {data.message}
        </p>
      )}

      <div className="segment">
        <button type="button" className={tab === "kadrolar" ? "on" : ""} onClick={() => setTab("kadrolar")}>
          Kadrolar · {visible.length}
        </button>
        <button type="button" className={tab === "liste" ? "on" : ""} onClick={() => setTab("liste")}>
          Tercih listem · {listReady || !data.catalogReady ? picked.length : "…"}/{data.maxPreferences}
        </button>
      </div>

      {list.status === "error" && (
        <div className="banner list-alert" role="alert">
          <span>Tercih listen açılamadı. {list.loadError}</span>
          <button className="ghost tiny" type="button" onClick={list.retry}>Yeniden dene</button>
        </div>
      )}
      {list.saveError && (
        <div className="banner list-alert floating" role="alert">
          <span>Son değişikliğin kaydedilemedi. {list.saveError}</span>
          {user && <button className="ghost tiny" type="button" onClick={list.retry}>Yeniden dene</button>}
        </div>
      )}
      {list.notice && <p className="banner ok" role="status">{list.notice}</p>}

      {tab === "kadrolar" ? (
        <>
          <div className="filters">
            <label className="grow">
              Ara
              <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Kurum, unvan, şehir veya kod" />
            </label>
            <label className="grow">
              İller
              <span className="chips">
                {citiesPicked.map((name) => (
                  <button type="button" key={name} onClick={() => setCitiesPicked((current) => current.filter((item) => item !== name))}>
                    {name} <span aria-hidden>×</span>
                  </button>
                ))}
                <select value={cityPick} onChange={(event) => setCityPick(event.target.value)}>
                  <option value="">Tüm iller</option>
                  {cities.filter((name) => !citiesPicked.includes(name)).map((name) => (
                    <option key={name} value={name}>{name}</option>
                  ))}
                </select>
                <button
                  type="button"
                  className="ghost"
                  disabled={!cityPick}
                  onClick={() => {
                    if (!cityPick || citiesPicked.includes(cityPick)) return;
                    setCitiesPicked((current) => [...current, cityPick]);
                    setCityPick("");
                  }}
                >
                  Ekle
                </button>
              </span>
            </label>
            <label>
              Sonuç
              <select value={verdict} onChange={(event) => setVerdict(event.target.value)}>
                <option value="">Hepsi</option>
                <option value="UYGUN">Uygun</option>
                <option value="KONTROL">Kontrol gerekli</option>
              </select>
            </label>
          </div>
          <section className="stack">
            {visible.length === 0
              ? <p className="empty">{data.profileReady ? "Bu süzgeçte kadro yok." : "Profil hazır olunca uyan kadrolar burada durur."}</p>
              : visible.slice(0, shown).map((cadre) => (
                <CadreCard
                  key={cadre.code}
                  cadre={cadre}
                  listed={picked.includes(cadre.code)}
                  full={picked.length >= data.maxPreferences && !picked.includes(cadre.code)}
                  locked={!listReady || list.merging}
                  onToggle={() => toggle(cadre.code)}
                />
              ))}
            {visible.length > shown && (
              <button className="ghost" type="button" onClick={() => setShown((count) => count + 40)}>
                Daha fazla göster · {visible.length - shown} kadro kaldı
              </button>
            )}
          </section>
        </>
      ) : (
        <section className="stack">
          <div className="match-actions">
            <button className="scan" type="button" onClick={copyCodes} disabled={picked.length === 0}>Kodları kopyala</button>
            <a className="ghost" href={data.applyUrl} target="_blank" rel="noreferrer">ÖSYM AİS’te yaz</a>
            {!user && <Link className="ghost" to={registerPath("/merkezi-atama")}>Üye ol</Link>}
            {!user && <Link className="ghost" to={loginPath("/merkezi-atama")}>Giriş yap</Link>}
          </div>
          {copied && <p className="quiet">{copied}</p>}
          {listReady && (
            <p className="quiet" role="status">
              {user
                ? list.saving
                  ? "Listen hesabına kaydediliyor…"
                  : list.saveError
                    ? "Son değişiklikler henüz hesabına kaydedilmedi."
                    : "Liste hesabında saklanır, başka cihazdan da açılır. ÖSYM’ye gönderilmez."
                : "Liste yalnız bu tarayıcıda durur. Giriş yaparsan hesabına aktarılır. ÖSYM’ye gönderilmez."}
            </p>
          )}
          {!listReady
            ? list.status === "loading" && data.catalogReady && <p className="wait">Tercih listen yükleniyor…</p>
            : picked.length === 0
              ? <p className="empty">Liste boş. Kadroyu “Listeye ekle” ile buraya alırsın.</p>
              : picked.map((code, index) => {
                const matched = byCode.get(code);
                const cadre = matched ?? list.saved[code];
                return (
                <article className="card" key={code}>
                  <div>
                    <div className="meta">
                      <span className="pill">{index + 1}</span>
                      <span className="pill">Kod {code}</span>
                      {cadre?.city && <span className="quiet">{cadre.city}</span>}
                      {!matched && <span className="pill warn">Şu an sana uyan kadrolar arasında değil</span>}
                    </div>
                    {cadre && <h3>{cadre.title}</h3>}
                    {cadre && <p className="org">{cadre.organization}</p>}
                  </div>
                  <div className="row-actions">
                    <button className="ghost tiny" type="button" disabled={list.merging} onClick={() => move(code, -1)}>Yukarı</button>
                    <button className="ghost tiny" type="button" disabled={list.merging} onClick={() => move(code, 1)}>Aşağı</button>
                    <button className="ghost tiny" type="button" disabled={list.merging} onClick={() => toggle(code)}>Çıkar</button>
                  </div>
                </article>
                );
              })}
        </section>
      )}
    </div>
  );
}

function CadreCard({
  cadre,
  listed,
  full,
  locked,
  onToggle
}: {
  cadre: MerkeziCadre;
  listed: boolean;
  full: boolean;
  locked: boolean;
  onToggle: () => void;
}) {
  const kontrol = cadre.verdict === "KONTROL";
  const rows = cadre.reasons.filter((reason) => reason.code !== "KONTROL").slice(0, 3);
  return (
    <article className="card">
      <div>
        <div className="meta">
          <span className={kontrol ? "pill warn" : "pill ok"}>{kontrol ? "Kontrol gerekli" : "Uygun"}</span>
          <span className="pill">Kod {cadre.code}</span>
          {cadre.city && <span className="quiet">{cadre.city}</span>}
          <span className="quiet">{cadre.quota} kişi · {cadre.employment}</span>
        </div>
        <h3>{cadre.title}</h3>
        <p className="org">{cadre.organization}</p>
        {rows.length > 0 && (
          <ul className="checks">
            {rows.map((reason) => <li key={reason.code}>{reason.label}: {reason.detail}</li>)}
          </ul>
        )}
        {kontrol && cadre.reasons.filter((reason) => reason.code === "KONTROL").map((reason) => (
          <p className="quiet" key={reason.detail}>{reason.detail}</p>
        ))}
        {cadre.note && <p className="quiet">{cadre.note}</p>}
      </div>
      <button className={listed ? "ghost" : "scan compact"} type="button" onClick={onToggle} disabled={full || locked}>
        {listed ? "Listeden çıkar" : full ? "Liste dolu" : "Listeye ekle"}
      </button>
    </article>
  );
}
