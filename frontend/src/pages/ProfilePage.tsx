import { useEffect, useState, type FormEvent, type KeyboardEvent } from "react";
import { api } from "../api";
import { CITIES, DEPARTMENTS, LICENSE_CLASSES, OCCUPATIONS } from "../catalog";
import { EMPTY_PROFILE, type EducationLevel, type Gender, type Profile, type Target } from "../types";

export function ProfilePage() {
  const [profile, setProfile] = useState<Profile>(EMPTY_PROFILE);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const [cityPick, setCityPick] = useState("");

  useEffect(() => {
    api.profile().then(setProfile).catch((err: Error) => setError(err.message));
  }, []);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");
    try {
      const saved = await api.saveProfile(profile);
      setProfile(saved);
      setMessage("Profil kaydedildi. Sorgulama sekmesinden ilanları tarayabilirsin.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Kayıt olmadı.");
    } finally {
      setSaving(false);
    }
  }

  function numberField(key: keyof Profile, value: string) {
    setProfile((current) => ({ ...current, [key]: value === "" ? null : Number(value) }));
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

  return (
    <form className="page" onSubmit={onSubmit}>
      <header className="mast slim">
        <div>
          <p className="eyebrow">1. Profil</p>
          <h1>Bilgilerini kaydet</h1>
          <p className="lede">Bölüm, meslek ve iller listeden seçilir; KPSS / YDS / ehliyet kadro şartlarıyla karşılaştırılır.</p>
        </div>
        <button className="scan" type="submit" disabled={saving}>{saving ? "Kaydediliyor…" : "Kaydet"}</button>
      </header>
      {message && <p className="banner ok">{message}</p>}
      {error && <p className="banner">{error}</p>}

      <section className="panel">
        <h2>Ortak</h2>
        <div className="grid">
          <label>Ad<input value={profile.fullName} onChange={(event) => setProfile((current) => ({ ...current, fullName: event.target.value }))} /></label>
          <label>Doğum tarihi<input type="date" value={profile.birthDate ?? ""} onChange={(event) => setProfile((current) => ({ ...current, birthDate: event.target.value || null }))} /></label>
          <label>Cinsiyet
            <select value={profile.gender} onChange={(event) => setProfile((current) => ({ ...current, gender: event.target.value as Gender }))}>
              <option value="BELIRTILMEDI">Belirtmek istemiyorum</option>
              <option value="KADIN">Kadın</option>
              <option value="ERKEK">Erkek</option>
            </select>
          </label>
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
            <small>Diğer illerdeki ilanlar da gelir; tercihlerin sıralamada öne çıkar.</small>
          </label>
          <SuggestChips
            label="Meslekler"
            values={profile.occupations ?? []}
            suggestions={OCCUPATIONS}
            onChange={(occupations) => setProfile((current) => ({ ...current, occupations }))}
            placeholder="Yazılım Geliştirme Uzmanı"
          />
          <p className="quiet span">Bölüm istemeyen kadrolarda unvan eşleşmesi için. Birden fazla ekleyebilirsin.</p>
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
              placeholder="Elektrik-Elektronik Mühendisliği"
            />
            <datalist id="department-list">
              {DEPARTMENTS.map((name) => <option key={name} value={name} />)}
            </datalist>
          </label>
          <label>Üniversite<input value={profile.university} onChange={(event) => setProfile((current) => ({ ...current, university: event.target.value }))} /></label>
          <label>Mezuniyet yılı<input inputMode="numeric" value={profile.graduationYear ?? ""} onChange={(event) => numberField("graduationYear", event.target.value)} /></label>
          <label>KPSS P1<input inputMode="numeric" value={profile.kpssP1 ?? ""} onChange={(event) => numberField("kpssP1", event.target.value)} /></label>
          <label>KPSS P2<input inputMode="numeric" value={profile.kpssP2 ?? ""} onChange={(event) => numberField("kpssP2", event.target.value)} /></label>
          <label>KPSS P3<input inputMode="numeric" value={profile.kpssP3 ?? ""} onChange={(event) => numberField("kpssP3", event.target.value)} /></label>
          <label>Önlisans P93<input inputMode="numeric" value={profile.kpssOnlisans ?? ""} onChange={(event) => numberField("kpssOnlisans", event.target.value)} /></label>
          <label>Ortaöğretim P94<input inputMode="numeric" value={profile.kpssOrtaogretim ?? ""} onChange={(event) => numberField("kpssOrtaogretim", event.target.value)} /></label>
          <label>YDS / e-YDS / YÖKDİL<input inputMode="numeric" value={profile.ydsScore ?? ""} onChange={(event) => numberField("ydsScore", event.target.value)} /></label>
          <label>ALES<input inputMode="numeric" value={profile.alesScore ?? ""} onChange={(event) => numberField("alesScore", event.target.value)} /></label>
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
        <h2>Özel sektör</h2>
        <div className="grid">
          <label>Deneyim (yıl)<input inputMode="numeric" value={profile.experienceYears ?? ""} onChange={(event) => numberField("experienceYears", event.target.value)} /></label>
          <label className="span">Deneyim özeti
            <textarea rows={4} value={profile.experienceSummary} onChange={(event) => setProfile((current) => ({ ...current, experienceSummary: event.target.value }))} />
          </label>
          <Chips label="Programlama dilleri" values={profile.programmingLanguages} onChange={(programmingLanguages) => setProfile((current) => ({ ...current, programmingLanguages }))} placeholder="Java" />
          <Chips label="Yetenekler" values={profile.skills} onChange={(skills) => setProfile((current) => ({ ...current, skills }))} placeholder="Spring Boot" />
          <Chips label="Anahtar kelimeler" values={profile.keywords} onChange={(keywords) => setProfile((current) => ({ ...current, keywords }))} placeholder="backend" />
        </div>
      </section>
    </form>
  );
}

function SuggestChips({ label, values, onChange, placeholder, suggestions }: {
  label: string;
  values: string[];
  onChange: (values: string[]) => void;
  placeholder: string;
  suggestions: string[];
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
      <small>Listeden seç veya yazıp Enter’a bas.</small>
    </label>
  );
}

function Chips({ label, values, onChange, placeholder }: {
  label: string;
  values: string[];
  onChange: (values: string[]) => void;
  placeholder: string;
}) {
  const [draft, setDraft] = useState("");

  function add(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key !== "Enter") return;
    event.preventDefault();
    const next = draft.trim();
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
        <input value={draft} placeholder={placeholder} onChange={(event) => setDraft(event.target.value)} onKeyDown={add} />
      </span>
      <small>Yazıp Enter’a bas. Silmek için etikete tıkla.</small>
    </label>
  );
}
