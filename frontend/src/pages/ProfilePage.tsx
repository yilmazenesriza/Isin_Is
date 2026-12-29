import { useEffect, useState, type FormEvent, type KeyboardEvent } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";
import { CITIES, DEPARTMENTS, KEYWORDS, LICENSE_CLASSES, OCCUPATIONS, SKILLS } from "../catalog";
import { StartSearch } from "../components/StartSearch";
import { loadProfileDraft, saveProfileDraft } from "../draft";
import { decimalValue, integerValue, sanitizeDecimal, sanitizeInteger } from "../numbers";
import { EMPTY_PROFILE, type EducationLevel, type MerkeziNitelik, type Profile, type Target } from "../types";

export function ProfilePage() {
  const { user, loading } = useAuth();
  const navigate = useNavigate();
  const [profile, setProfile] = useState<Profile>(EMPTY_PROFILE);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const [cityPick, setCityPick] = useState("");
  const [ready, setReady] = useState(false);
  const [fullForm, setFullForm] = useState(false);
  const [numberDrafts, setNumberDrafts] = useState<Partial<Record<NumberKey, string>>>({});
  const [nitelikler, setNitelikler] = useState<MerkeziNitelik[]>([]);
  const [nitelikQuery, setNitelikQuery] = useState("");

  useEffect(() => {
    if (loading) return;
    setReady(false);
    if (!user) {
      api.profile()
        .then((next) => {
          setProfile(next.id || next.ready ? next : (loadProfileDraft() ?? next));
        })
        .catch(() => setProfile(loadProfileDraft() ?? EMPTY_PROFILE))
        .finally(() => setReady(true));
      return;
    }
    api.profile()
      .then((next) => {
        setProfile(next);
        setNumberDrafts({});
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setReady(true));
  }, [user, loading]);

  useEffect(() => {
    if (ready && !user) {
      saveProfileDraft(profile);
    }
  }, [profile, ready, user]);

  useEffect(() => {
    api.merkeziNitelikler().then(setNitelikler).catch(() => setNitelikler([]));
  }, []);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");
    try {
      const saved = await api.saveProfile(profile);
      setProfile(saved);
      setNumberDrafts({});
      if (!user) {
        saveProfileDraft(saved);
        setMessage("Profil kaydedildi. Kayıt olmadan bir kez sorgulayabilirsin.");
        navigate("/sorgula");
        return;
      }
      setMessage("Profil kaydedildi. Sorgulama sekmesinden ilanları tarayabilirsin.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Kayıt olmadı.");
    } finally {
      setSaving(false);
    }
  }

  function shownNumber(key: NumberKey, value: number | null) {
    return numberDrafts[key] ?? (value == null ? "" : String(value));
  }

  function decimalField(key: ScoreKey, raw: string) {
    const next = sanitizeDecimal(raw);
    setNumberDrafts((current) => ({ ...current, [key]: next }));
    setProfile((current) => ({ ...current, [key]: decimalValue(next) }));
  }

  function integerField(key: IntegerKey, raw: string) {
    const next = sanitizeInteger(raw);
    setNumberDrafts((current) => ({ ...current, [key]: next }));
    setProfile((current) => ({ ...current, [key]: integerValue(next) }));
  }

  function settleInteger(key: IntegerKey) {
    const raw = numberDrafts[key];
    if (raw == null) {
      return;
    }
    const value = integerValue(raw);
    setNumberDrafts((current) => ({ ...current, [key]: value == null ? "" : String(value) }));
    setProfile((current) => ({ ...current, [key]: value }));
  }

  function addCity() {
    if (!cityPick || profile.preferredCities.includes(cityPick)) return;
    setProfile((current) => ({ ...current, preferredCities: [...current.preferredCities, cityPick] }));
    setCityPick("");
  }

  function toggleLicense(code: string) {
    setProfile((current) => {
      const list = current.licenses ?? [];
      const next = list.includes(code) ? list.filter((item) => item !== code) : [...list, code];
      return { ...current, licenses: next };
    });
  }

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }

  if (!user && !fullForm) {
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">1. Profil</p>
            <h1>İlanları görmek için üç bilgi yeter</h1>
            <p className="lede">Meslek, şehir ve çalışma düzenini yaz. KPSS, ehliyet ve deneyimi sonuçlardan sonra ekleyebilirsin.</p>
          </div>
        </header>
        <StartSearch compact />
        <p className="quiet">
          <button className="ghost" type="button" onClick={() => setFullForm(true)}>KPSS, ehliyet ve deneyimi ekle</button>
        </p>
      </div>
    );
  }

  return (
    <form className="page" onSubmit={onSubmit}>
      <header className="mast slim">
        <div>
          <p className="eyebrow">1. Profil</p>
          <h1>Bilgilerini kaydet</h1>
          <p className="lede">Meslek, bölüm ve şehir yeter. Öğretmen, hemşire, şoför, memur veya başka bir iş arıyor olabilirsin; KPSS, ehliyet ve deneyim ilan şartlarıyla karşılaştırılır. Sağlık belgesi, sendika, adli sicil veya kimlik belgesi yazma. Engelli kadro ilanları için isteğe bağlı olarak engelli raporun olduğunu işaretleyebilirsin; raporun kendisi istenmez. Ayrıntı: <a href="/kvkk">KVKK</a>.</p>
        </div>
        <button className="scan" type="submit" disabled={saving || !ready}>{saving ? "Kaydediliyor…" : user ? "Kaydet" : "Kaydet ve sorgula"}</button>
      </header>
      {message && <p className="banner ok">{message}</p>}
      {error && <p className="banner">{error}</p>}

      <section className="panel">
        <h2>Ortak</h2>
        <div className="grid">
          <label>Ad<input value={profile.fullName} onChange={(event) => setProfile((current) => ({ ...current, fullName: event.target.value }))} /></label>
          <label>Doğum tarihi<input type="date" value={profile.birthDate ?? ""} onChange={(event) => setProfile((current) => ({ ...current, birthDate: event.target.value || null }))} /></label>
          <label>Yaşadığın şehir
            <select value={profile.city} onChange={(event) => setProfile((current) => ({ ...current, city: event.target.value }))}>
              <option value="">Seçin…</option>
              {CITIES.map((name) => <option key={name} value={name}>{name}</option>)}
            </select>
          </label>
          <label className="span">Hedef
            <select value={profile.target} onChange={(event) => setProfile((current) => ({ ...current, target: event.target.value as Target }))}>
              <option value="HER_IKISI">Kamu ve özel</option>
              <option value="KAMU">Yalnız kamu</option>
              <option value="OZEL">Yalnız özel</option>
            </select>
          </label>
          <label className="span">Tercih ettiğim iller
            <span className="chips">
              {profile.preferredCities.map((value) => (
                <button type="button" key={value} onClick={() => setProfile((current) => ({
                  ...current,
                  preferredCities: current.preferredCities.filter((item) => item !== value)
                }))}>
                  {value} <span aria-hidden>×</span>
                </button>
              ))}
              <select value={cityPick} onChange={(event) => setCityPick(event.target.value)}>
                <option value="">İl seçin…</option>
                {CITIES.filter((name) => !profile.preferredCities.includes(name)).map((name) => (
                  <option key={name} value={name}>{name}</option>
                ))}
              </select>
              <button type="button" className="ghost" onClick={addCity} disabled={!cityPick}>Ekle</button>
            </span>
            <small>Yalnız seçtiğin illerdeki ilanlar taranır ve eşleşen ilanlara gelir. Boş bırakırsan tüm iller gelir. Merkezi atama kadroları bu seçime bağlı değildir; illeri o sayfada seçersin.</small>
          </label>
          <SuggestChips
            label="Meslekler"
            values={profile.occupations ?? []}
            suggestions={OCCUPATIONS}
            onChange={(occupations) => setProfile((current) => ({ ...current, occupations }))}
            placeholder="Hemşire, öğretmen, şoför…"
          />
          <p className="quiet span">Aradığın işin unvanını yaz. Birden fazla ekleyebilirsin.</p>
          <label className="check span">
            <input
              type="checkbox"
              checked={Boolean(profile.disabilityReport)}
              onChange={(event) => setProfile((current) => ({ ...current, disabilityReport: event.target.checked }))}
            />
            Engelli raporum var
          </label>
          <small className="span">İşaretlersen engelli aday arayan ilanlar da eşleşir. İşaretlemezsen bu ilanlar listelenmez. Rapor belgesi istenmez.</small>
        </div>
      </section>

      <section className="panel">
        <h2>Kamu</h2>
        <div className="grid">
          <label>Öğrenim
            <select value={profile.educationLevel} onChange={(event) => setProfile((current) => ({ ...current, educationLevel: event.target.value as EducationLevel }))}>
              <option value="LISE">Lise</option>
              <option value="ONLISANS">Önlisans</option>
              <option value="LISANS">Lisans</option>
              <option value="YUKSEK_LISANS">Yüksek lisans</option>
              <option value="DOKTORA">Doktora</option>
            </select>
          </label>
          <label>Bölüm / program
            <input
              list="department-list"
              value={profile.department}
              onChange={(event) => setProfile((current) => ({ ...current, department: event.target.value }))}
              placeholder="Sınıf Öğretmenliği, Hemşirelik, İşletme…"
            />
            <datalist id="department-list">
              {DEPARTMENTS.map((name) => <option key={name} value={name} />)}
            </datalist>
          </label>
          <NitelikPicker
            items={nitelikler}
            selected={profile.osymNitelikCodes ?? []}
            query={nitelikQuery}
            level={profile.educationLevel}
            onQuery={setNitelikQuery}
            onChange={(osymNitelikCodes) => setProfile((current) => ({ ...current, osymNitelikCodes }))}
          />
          <label>Üniversite<input value={profile.university} onChange={(event) => setProfile((current) => ({ ...current, university: event.target.value }))} /></label>
          <label>Mezuniyet yılı<input inputMode="numeric" value={shownNumber("graduationYear", profile.graduationYear)} onChange={(event) => integerField("graduationYear", event.target.value)} onBlur={() => settleInteger("graduationYear")} /></label>
          <label>KPSS P1<input inputMode="decimal" value={shownNumber("kpssP1", profile.kpssP1)} onChange={(event) => decimalField("kpssP1", event.target.value)} /></label>
          <label>KPSS P2<input inputMode="decimal" value={shownNumber("kpssP2", profile.kpssP2)} onChange={(event) => decimalField("kpssP2", event.target.value)} /></label>
          <label>KPSS P3<input inputMode="decimal" value={shownNumber("kpssP3", profile.kpssP3)} onChange={(event) => decimalField("kpssP3", event.target.value)} /></label>
          <label>Önlisans P93<input inputMode="decimal" value={shownNumber("kpssOnlisans", profile.kpssOnlisans)} onChange={(event) => decimalField("kpssOnlisans", event.target.value)} /></label>
          <label>Ortaöğretim P94<input inputMode="decimal" value={shownNumber("kpssOrtaogretim", profile.kpssOrtaogretim)} onChange={(event) => decimalField("kpssOrtaogretim", event.target.value)} /></label>
          <label>YDS / e-YDS / YÖKDİL<input inputMode="decimal" value={shownNumber("ydsScore", profile.ydsScore)} onChange={(event) => decimalField("ydsScore", event.target.value)} /></label>
          <label>ALES<input inputMode="decimal" value={shownNumber("alesScore", profile.alesScore)} onChange={(event) => decimalField("alesScore", event.target.value)} /></label>
          <fieldset className="span license-box">
            <legend>Sürücü belgesi</legend>
            <div className="license-row">
              {LICENSE_CLASSES.map((code) => (
                <label key={code} className="check">
                  <input
                    type="checkbox"
                    checked={(profile.licenses ?? []).includes(code)}
                    onChange={() => toggleLicense(code)}
                  />
                  {code}
                </label>
              ))}
              <label className="check">
                <input
                  type="checkbox"
                  checked={Array.isArray(profile.licenses) && profile.licenses.length === 0}
                  onChange={(event) => setProfile((current) => ({
                    ...current,
                    licenses: event.target.checked ? [] : null
                  }))}
                />
                Ehliyetim yok
              </label>
            </div>
            <small>Boş bırakırsan ehliyet isteyen kadrolar «kontrol gerekli» olabilir.</small>
          </fieldset>
        </div>
      </section>

      <section className="panel">
        <h2>Deneyim ve yetenekler</h2>
        <div className="grid">
          <label>Deneyim (yıl)<input inputMode="numeric" value={shownNumber("experienceYears", profile.experienceYears)} onChange={(event) => integerField("experienceYears", event.target.value)} onBlur={() => settleInteger("experienceYears")} /></label>
          <label className="span">Deneyim özeti
            <textarea
              rows={4}
              value={profile.experienceSummary}
              onChange={(event) => setProfile((current) => ({ ...current, experienceSummary: event.target.value }))}
              placeholder="Örn. 3 yıl devlet hastanesinde hemşire olarak çalıştım. Vardiyalı çalışabilirim."
            />
          </label>
          <SuggestChips
            label="Yetenekler"
            values={profile.skills}
            suggestions={SKILLS}
            onChange={(skills) => setProfile((current) => ({ ...current, skills }))}
            placeholder="Excel, hasta bakımı, satış…"
            hint="İşinde kullandığın becerileri yaz."
          />
          <SuggestChips
            label="İlanda geçmesini istediğin kelimeler"
            values={profile.keywords}
            suggestions={KEYWORDS}
            onChange={(keywords) => setProfile((current) => ({ ...current, keywords }))}
            placeholder="Vardiya, uzaktan, staj…"
            hint="İlanda görmek istediğin kelimeler. Meslek adın da olabilir."
          />
        </div>
      </section>
    </form>
  );
}

type ScoreKey = "kpssP1" | "kpssP2" | "kpssP3" | "kpssOnlisans" | "kpssOrtaogretim" | "ydsScore" | "alesScore";
type IntegerKey = "graduationYear" | "experienceYears";
type NumberKey = ScoreKey | IntegerKey;

function levelOf(education: EducationLevel): string {
  if (education === "LISE") return "LISE";
  if (education === "ONLISANS") return "ONLISANS";
  return "LISANS";
}

function NitelikPicker({ items, selected, query, level, onQuery, onChange }: {
  items: MerkeziNitelik[];
  selected: string[];
  query: string;
  level: EducationLevel;
  onQuery: (value: string) => void;
  onChange: (codes: string[]) => void;
}) {
  const needle = query.trim().toLocaleLowerCase("tr");
  const visible = items.filter((item) => {
    if (item.levels.length > 0 && !item.levels.includes(levelOf(level))) return false;
    if (!needle) return true;
    const hay = `${item.code} ${item.condition} ${item.programs.join(" ")}`.toLocaleLowerCase("tr");
    return hay.includes(needle);
  });

  function toggle(code: string) {
    onChange(selected.includes(code) ? selected.filter((item) => item !== code) : [...selected, code]);
  }

  return (
    <fieldset className="span license-box nitelik-box">
      <legend>ÖSYM nitelik kodu</legend>
      <p className="quiet">ÖSYM KPSS kılavuzlarındaki tüm nitelik kodları, öğrenim düzeyine göre. Birden fazla seçebilirsin. Seçmezsen merkezi atama bölüm/programa göre süzülür.</p>
      {selected.length > 0 && (
        <span className="chips">
          {selected.map((code) => (
            <button type="button" key={code} onClick={() => toggle(code)}>{code} <span aria-hidden>×</span></button>
          ))}
        </span>
      )}
      <input
        value={query}
        onChange={(event) => onQuery(event.target.value)}
        placeholder="Kod, bölüm veya öğrenim koşulu ara"
      />
      {items.length > 0 && <p className="quiet">{visible.length} nitelik kodu</p>}
      <div className="nitelik-list">
        {visible.map((item) => (
          <label key={item.code} className="check nitelik-item">
            <input
              type="checkbox"
              checked={selected.includes(item.code)}
              onChange={() => toggle(item.code)}
            />
            <span>
              <strong>{item.code}</strong>
              {" "}
              {item.condition}
            </span>
          </label>
        ))}
        {items.length > 0 && visible.length === 0 && <p className="quiet">Bu aramada nitelik yok.</p>}
      </div>
    </fieldset>
  );
}

function SuggestChips({ label, values, onChange, placeholder, suggestions, hint }: {
  label: string;
  values: string[];
  onChange: (values: string[]) => void;
  placeholder: string;
  suggestions: string[];
  hint?: string;
}) {
  const [draft, setDraft] = useState("");
  const listId = label.replace(/\s+/g, "-").toLowerCase();

  function add(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key !== "Enter") return;
    event.preventDefault();
    commit(draft);
  }

  function commit(raw: string) {
    const next = raw.trim();
    if (!next || values.some((value) => value.toLocaleLowerCase("tr") === next.toLocaleLowerCase("tr"))) {
      setDraft("");
      return;
    }
    onChange([...values, next]);
    setDraft("");
  }

  return (
    <label className="span">
      {label}
      <span className="chips">
        {values.map((value) => (
          <button type="button" key={value} onClick={() => onChange(values.filter((item) => item !== value))}>
            {value} <span aria-hidden>×</span>
          </button>
        ))}
        <input
          list={listId}
          value={draft}
          placeholder={placeholder}
          onChange={(event) => setDraft(event.target.value)}
          onKeyDown={add}
          onBlur={() => { if (draft.trim()) commit(draft); }}
        />
        <datalist id={listId}>
          {suggestions.map((name) => <option key={name} value={name} />)}
        </datalist>
      </span>
      <small>{hint ?? "Listeden seç veya yazıp Enter’a bas. Silmek için etikete tıkla."}</small>
    </label>
  );
}
