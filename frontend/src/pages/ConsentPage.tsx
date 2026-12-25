import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { trackSignupIfPending } from "../ads";
import { api } from "../api";
import { useAuth } from "../auth";
import { Brand } from "../components/Brand";

export function ConsentPage() {
  const { user, loading, refresh } = useAuth();
  const navigate = useNavigate();
  const [privacy, setPrivacy] = useState(false);
  const [terms, setTerms] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  if (!user) {
    return <Navigate to="/giris?next=/onay" replace />;
  }
  if (user.privacyAccepted && user.termsAccepted) {
    return <Navigate to="/profil" replace />;
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!privacy || !terms) {
      setError("Devam etmek için iki kutuyu da işaretle.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await api.acceptLegal();
      trackSignupIfPending();
      await refresh();
      navigate("/profil", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Onay kaydedilemedi.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-shell">
      <form className="auth-card" onSubmit={onSubmit}>
        <Brand />
        <h1>Devam etmeden önce</h1>
        <p className="lede">Hesabın açık. Sorgulama ve profil kaydı için aydınlatma metnini okuman ve kullanım koşullarını kabul etmen gerekir.</p>
        {error && <p className="banner">{error}</p>}
        <label className="check">
          <input type="checkbox" checked={privacy} onChange={(event) => setPrivacy(event.target.checked)} />
          <span><Link to="/kvkk">KVKK aydınlatma metnini</Link> okudum.</span>
        </label>
        <label className="check">
          <input type="checkbox" checked={terms} onChange={(event) => setTerms(event.target.checked)} />
          <span><Link to="/kosullar">Kullanım koşullarını</Link> kabul ediyorum.</span>
        </label>
        <button className="scan" type="submit" disabled={busy}>{busy ? "Kaydediliyor…" : "Onayla ve devam et"}</button>
      </form>
    </div>
  );
}
