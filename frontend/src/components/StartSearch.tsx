import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";
import { CITIES, DEPARTMENTS, OCCUPATIONS } from "../catalog";
import { loadStartWorkplaces, startShortSearch } from "../startSearch";
import { ALL_WORKPLACES, WORKPLACE_OPTIONS, type WorkplaceMode } from "../workplace";

export function StartSearch({ compact = false }: { compact?: boolean }) {
  const navigate = useNavigate();
  const [occupation, setOccupation] = useState("");
  const [department, setDepartment] = useState("");
  const [city, setCity] = useState("");
  const [workplaces, setWorkplaces] = useState<WorkplaceMode[]>(ALL_WORKPLACES);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [guestUsed, setGuestUsed] = useState(false);

  useEffect(() => {
    Promise.all([api.profile().catch(() => null), api.queryLimit().catch(() => null)])
      .then(([profile, limit]) => {
        if (profile?.occupations?.[0]) setOccupation(profile.occupations[0]);
        if (profile?.department) setDepartment(profile.department);
        if (profile?.city) setCity(profile.city);
        setWorkplaces(loadStartWorkplaces());
        setGuestUsed(Boolean(limit?.guest && limit.guestQueryUsed));
      })
      .catch(() => undefined);
  }, []);

  function toggleWorkplace(mode: WorkplaceMode) {
    setWorkplaces((current) => current.includes(mode)
      ? current.filter((item) => item !== mode)
      : [...current, mode]);
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (guestUsed) {
      navigate("/ilanlar");
      return;
    }
    if (!occupation.trim()) {
      setError("Aradığın mesleği yaz.");
      return;
    }
    if (!city) {
      setError("Şehrini seç.");
      return;
    }
    if (workplaces.length === 0) {
      setError("En az bir çalışma düzeni seç.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await startShortSearch(occupation, city, workplaces, department);
      navigate("/sorgula");
    } catch (err) {
      setError(err instanceof Error ? err.message : "İlanlar açılamadı.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className={compact ? "start-search compact" : "start-search"} onSubmit={onSubmit}>
      {!compact && (
        <header className="mast slim">
          <div>
            <p className="eyebrow">İşin İş</p>
            <h1>Meslek ve şehre göre iş ilanlarını gör</h1>
            <p className="lede">Kamu ve özel iş ilanları meslek, bölüm, şehir ve çalışma düzenine göre taranır. Kayıt olmadan bir kez bakabilirsin. Üyelik ücretsizdir, CV istenmez.</p>
          </div>
        </header>
      )}
      {error && <p className="banner">{error}</p>}
      <div className="panel start-panel">
        <label>Meslek
          <input
            list="start-occupation-list"
            value={occupation}
            onChange={(event) => setOccupation(event.target.value)}
            placeholder="Hemşire, öğretmen, şoför…"
            required
          />
          <datalist id="start-occupation-list">
            {OCCUPATIONS.map((name) => <option key={name} value={name} />)}
          </datalist>
        </label>
        <label>Bölüm / program
          <input
            list="start-department-list"
            value={department}
            onChange={(event) => setDepartment(event.target.value)}
            placeholder="Sınıf Öğretmenliği, Hemşirelik, İşletme…"
          />
          <datalist id="start-department-list">
            {DEPARTMENTS.map((name) => <option key={name} value={name} />)}
          </datalist>
        </label>
        <label>Şehir
          <select value={city} onChange={(event) => setCity(event.target.value)} required>
            <option value="">Seçin…</option>
            {CITIES.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        </label>
        <fieldset className="workplace-filter">
          <legend>Çalışma düzeni</legend>
          <div className="license-row workplace-row">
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
        <button className="scan" type="submit" disabled={busy}>
          {guestUsed ? "Eşleşen ilanları aç" : busy ? "İlanlar aranıyor…" : "İlanları göster"}
        </button>
        <div className="start-profile-invite">
          <div>
            <strong>Profilini oluştur</strong>
            <p>{guestUsed
              ? "İlk bakışın tamam. KPSS, ehliyet ve deneyimini yazarsan sonraki ilanlar profilinle karşılaştırılır."
              : "KPSS, ehliyet ve deneyimini eklersen ilan şartları profilinle yan yana okunur. Üyelik ücretsizdir, CV istenmez."}</p>
          </div>
          <Link className="ghost" to="/profil" title="İş ilanı için profil yaz">KPSS, ehliyet ve deneyimle profilini yaz</Link>
        </div>
      </div>
    </form>
  );
}
