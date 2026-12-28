import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { Brand } from "../components/Brand";

function tokenFromLocation(params: URLSearchParams) {
  const hash = window.location.hash.startsWith("#") ? window.location.hash.slice(1) : window.location.hash;
  const fromHash = new URLSearchParams(hash).get("token");
  return fromHash || params.get("token") || "";
}

export function VerifyEmailPage() {
  const [params] = useSearchParams();
  const [message, setMessage] = useState("E-posta doğrulanıyor…");
  const [error, setError] = useState("");

  useEffect(() => {
    const token = tokenFromLocation(params);
    if (!token) {
      setError("Doğrulama bağlantısı geçersiz.");
      setMessage("");
      return;
    }
    window.history.replaceState(null, "", "/eposta-dogrula");
    api.verifyEmail(token)
      .then((result) => setMessage(result.message))
      .catch((err: Error) => {
        setMessage("");
        setError(err.message || "E-posta doğrulanamadı.");
      });
  }, [params]);

  return (
    <div className="auth-shell">
      <div className="auth-card">
        <Brand />
        <h1>{error ? "E-posta doğrulama" : "Hesabın hazır"}</h1>
        {error && <p className="banner">{error}</p>}
        {message && <p className="banner ok">{message}</p>}
        {message && !message.startsWith("E-posta doğrulanıyor") && (
          <Link className="scan" to="/giris">Giriş yap</Link>
        )}
        {error && <p className="quiet"><Link to="/giris">Girişe dön</Link></p>}
      </div>
    </div>
  );
}
