import { useEffect, useState, type FormEvent } from "react";
import { Navigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../auth";

export function AdminPage() {
  const { user, loading } = useAuth();
  const [hours, setHours] = useState("3");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!user?.admin) {
      return;
    }
    api.adminSettings()
      .then((settings) => setHours(String(settings.queryCooldownMinutes / 60)))
      .catch((err: Error) => setError(err.message));
  }, [user]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");
    try {
      const minutes = Math.round(Number(hours.replace(",", ".")) * 60);
      const saved = await api.saveAdminSettings(minutes);
      setHours(String(saved.queryCooldownMinutes / 60));
      setMessage("Sorgulama aralığı kaydedildi.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Kayıt olmadı.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (!user?.admin) {
    return <Navigate to="/hesap" replace />;
  }

  return (
    <form className="page" onSubmit={onSubmit}>
      <header className="mast slim">
        <div>
          <p className="eyebrow">Yönetim</p>
          <h1>Sorgulama aralığı</h1>
          <p className="lede">Admin dışındaki üyeler bu süre dolmadan yeniden tarama başlatamaz. 0 yazarsan bekleme kalkar.</p>
        </div>
        <button className="scan" type="submit" disabled={saving}>{saving ? "Kaydediliyor…" : "Kaydet"}</button>
      </header>
      {message && <p className="banner ok">{message}</p>}
      {error && <p className="banner">{error}</p>}
      <section className="panel">
        <label>Bekleme süresi (saat)
          <input
            inputMode="decimal"
            value={hours}
            onChange={(event) => setHours(event.target.value)}
          />
        </label>
      </section>
    </form>
  );
}
