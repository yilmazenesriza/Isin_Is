import { useEffect, useState, type FormEvent, type KeyboardEvent } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";
import { CITIES, DEPARTMENTS, KEYWORDS, LICENSE_CLASSES, OCCUPATIONS, SKILLS } from "../catalog";
import { loadProfileDraft, saveProfileDraft } from "../draft";
import { registerPath } from "../next";
import { EMPTY_PROFILE, type EducationLevel, type Profile, type Target } from "../types";

export function ProfilePage() {
  const { user, loading } = useAuth();
  const navigate = useNavigate();
  const [profile, setProfile] = useState<Profile>(EMPTY_PROFILE);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const [cityPick, setCityPick] = useState("");
  const [ready, setReady] = useState(false);

  useEffect(() => {
    if (loading) return;
    setReady(false);
    if (!user) {
      setProfile(loadProfileDraft() ?? EMPTY_PROFILE);
      setReady(true);
      return;
    }
    api.profile()
      .then(setProfile)
      .catch((err: Error) => setError(err.message))
      .finally(() => setReady(true));
  }, [user, loading]);

  useEffect(() => {
    if (ready && !user) {
      saveProfileDraft(profile);
    }
  }, [profile, ready, user]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");
    try {
      if (!user) {
        saveProfileDraft(profile);
        navigate(registerPath("/sorgula"));
        return;
      }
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
          <p className="lede">Meslek, bölüm ve şehir yeter. Öğretmen, hemşire, şoför, memur veya başka bir iş arıyor olabilirsin; KPSS, ehliyet ve deneyim ilan şartlarıyla karşılaştırılır. Sağlık, engellilik, sendika, adli sicil veya kimlik belgesi yazma; bunlar istenmez. Serbest metne de ekleme. Ayrıntı: <a href="/kvkk">KVKK</a>.</p>
        </div>
        <button className="scan" type="submit" disabled={saving || !ready}>{saving ? "Kaydediliyor…" : user ? "Kaydet" : "Üye ol ve sorgula"}</button>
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
            <small>Yalnız seçtiğin illerdeki ilanlar taranır ve eşleşen ilanlara gelir. Boş bırakırsan tüm iller gelir.</small>
          </label>
          <SuggestChips
            label="Meslekler"
            values={profile.occupations ?? []}
            suggestions={OCCUPATIONS}
            onChange={(occupations) => setProfile((current) => ({ ...current, occupations }))}
            placeholder="Hemşire, öğretmen, şoför…"
          />
          <p className="quiet span">Aradığın işin unvanını yaz. Birden fazla ekleyebilirsin.</p>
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
        <h2>Deneyim ve yetenekler</h2>
        <div className="grid">
          <label>Deneyim (yıl)<input inputMode="numeric" value={profile.experienceYears ?? ""} onChange={(event) => numberField("experienceYears", event.target.value)} /></label>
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
