import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, type DigestView, type SubscriptionView } from "../api";
import { useAuth } from "../auth";
import { PUBLISHED_OPTIONS, type PublishedWindow } from "../days";
import { SOURCE_LABEL, type JobSource } from "../types";
import { ALL_WORKPLACES, parseWorkplaceModes, WORKPLACE_OPTIONS, type WorkplaceMode } from "../workplace";

const ALL_SOURCES: JobSource[] = [
  "KAMUILAN", "KARIYER_KAPISI", "RESMI_GAZETE", "CSB_YEREL", "ILAN_GOV", "ISKUR", "TUBITAK", "LINKEDIN", "KARIYER_NET"
];

export function AccountPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const needsPassword = Boolean(user?.password);
  const needsGoogle = Boolean(user?.google) && !needsPassword;
  const googleReady = Boolean(user?.reauthReady);
  const [plan, setPlan] = useState<SubscriptionView | null>(null);
  const [digest, setDigest] = useState<DigestView | null>(null);
  const [digestEnabled, setDigestEnabled] = useState(false);
  const [digestTime, setDigestTime] = useState("08:15");
  const [published, setPublished] = useState<PublishedWindow>("");
  const [workplaces, setWorkplaces] = useState<WorkplaceMode[]>(ALL_WORKPLACES);
  const [sources, setSources] = useState<JobSource[]>(ALL_SOURCES);

  useEffect(() => {
    api.subscription().then(setPlan).catch((err: Error) => setError(err.message));
    api.digest()
      .then((view) => {
        setDigest(view);
        setDigestEnabled(view.enabled);
        setDigestTime(view.time);
        setPublished(view.publishedWindow === "1d" || view.publishedWindow === "7d" || view.publishedWindow === "30d"
          || view.publishedWindow === "90d" || view.publishedWindow === "180d" || view.publishedWindow === "365d"
          ? view.publishedWindow
          : "");
        setWorkplaces(parseWorkplaceModes((view.workplaceModes ?? []).join(",")));
        const picked = ALL_SOURCES.filter((source) => (view.sources ?? []).includes(source));
        setSources(picked.length > 0 ? picked : ALL_SOURCES);
      })
      .catch((err: Error) => setError(err.message));
  }, []);

  async function download(event: FormEvent) {
    event.preventDefault();
    setError("");
    setNotice("");
    setBusy(true);
    try {
      const data = await api.exportAccount(email, password);
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "isinis-verilerim.json";
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Veriler indirilemedi.");
    } finally {
      setBusy(false);
    }
  }

  async function onChangePassword(event: FormEvent) {
    event.preventDefault();
    setError("");
    setNotice("");
    if (newPassword !== confirmPassword) {
      setError("Yeni şifreler eşleşmiyor.");
      return;
    }
    setBusy(true);
    try {
      const result = await api.changePassword(currentPassword, newPassword);
      setCurrentPassword("");
      setNewPassword("");
      setConfirmPassword("");
      setNotice(result.message);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Şifre güncellenemedi.");
    } finally {
      setBusy(false);
    }
  }

  async function onDelete(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await api.deleteAccount(email, password);
      await logout();
      navigate("/", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Hesap silinemedi.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Hesap</p>
          <h1>Verilerin ve hesabın</h1>
          <p className="lede">Kayıtlı e-posta: {user?.email}. Şifreni değiştirebilir, verilerini indirebilir veya hesabını silebilirsin.</p>
        </div>
      </header>
      {error && <p className="banner">{error}</p>}
      {notice && <p className="banner ok">{notice}</p>}
      <section className="panel">
        <h2>Abonelik</h2>
        {plan?.paid ? (
          <>
            <p>
              Ücretli planın açık. 3 saatlik tarama beklemesi yok.
              {plan.until ? ` Dönem sonu: ${new Date(plan.until).toLocaleString("tr-TR")}.` : ""}
              {plan.cancelAtPeriodEnd ? " Bu dönem bitince yenilenmeyecek." : " Dönem bitince yeniden ödeme gerekir."}
            </p>
            {!plan.cancelAtPeriodEnd && (
              <button
                className="ghost"
                type="button"
                disabled={busy}
                onClick={async () => {
                  setError("");
                  setBusy(true);
                  try {
                    setPlan(await api.subscriptionCancel());
                    setNotice("Ücretli plan dönem sonunda kapanacak.");
                  } catch (err) {
                    setError(err instanceof Error ? err.message : "İptal kaydedilemedi.");
                  } finally {
                    setBusy(false);
                  }
                }}
              >
                Dönem sonunda kapat
              </button>
            )}
          </>
        ) : plan?.adminTrial ? (
          <>
            <p>
              Admin hesabında ücretli plan denemesi açık. 3 saatlik tarama beklemesi yok.
            </p>
          </>
        ) : (
          <>
            <p>
              Ücretsiz hesapta tarama aralığı 3 saattir. Ücretli plan aylık {(plan?.priceTry ?? 49.99).toLocaleString("tr-TR", { minimumFractionDigits: 2, maximumFractionDigits: 2 })} TL olur.
              Ücretli hesapta bekleme kalkar.
              Profilin işverene gitmez. Başvuru yine ilanın kendi sayfasında yapılır.
            </p>
            {plan?.checkoutOpen ? (
              <>
                <p>Kart bilgisi PayTR sayfasında alınır. Ödeme onaylanınca 30 gün açılır. Dönem bitince yeniden ödersin.</p>
                {plan.testMode && <p className="banner">PayTR test modunda. Gerçek tahsilat için mağaza canlıya alınmalı.</p>}
                <Link className="scan" to="/odeme">Ücretli planı aç</Link>
              </>
            ) : (
              <>
                <p>Kartla ödeme henüz açık değil. İstersen plan açılınca haber verilmesini kaydedebilirsin.</p>
                {plan?.interested ? (
                  <p className="banner ok">Plan açılınca haber verilmesi kaydedildi.</p>
                ) : (
                  <button
                    className="scan"
                    type="button"
                    disabled={busy}
                    onClick={async () => {
                      setError("");
                      setBusy(true);
                      try {
                        setPlan(await api.subscriptionInterest());
                      } catch (err) {
                        setError(err instanceof Error ? err.message : "Kayıt yapılamadı.");
                      } finally {
                        setBusy(false);
                      }
                    }}
                  >
                    Plan açılınca haber ver
                  </button>
                )}
              </>
            )}
          </>
        )}
      </section>
      <section className="panel">
        <h2>Günlük ilan maili</h2>
        {digest == null ? (
          <p className="quiet">Mail saati yükleniyor…</p>
        ) : (
          <>
            <p>
              İstersen her gün seçtiğin saatte, aşağıdaki yayın tarihi, çalışma düzeni ve kaynaklara göre sorgulama yapılır.
              Son sorgundan bu yana yeni ilan varsa veya son başvurusu yaklaşan ilan bulunursa {digest.email} adresine
              ünvan, şehir ve firma adıyla mail gider. Varsayılan saat 08:15’tir.
              Saat, açık/kapalı seçimi ve kriterler günde bir kez değişir. Bugünkü günlük sorgulama yapıldıysa yeni ayar yarın geçerli olur.
            </p>
            <form
              className="contact-form"
              onSubmit={async (event) => {
                event.preventDefault();
                if (workplaces.length === 0) {
                  setError("En az bir çalışma düzeni seç.");
                  return;
                }
                if (sources.length === 0) {
                  setError("En az bir kaynak seç.");
                  return;
                }
                const [hourText, minuteText] = digestTime.split(":");
                const hour = Number(hourText);
                const minute = Number(minuteText);
                setError("");
                setNotice("");
                setBusy(true);
                try {
                  const saved = await api.saveDigest(digestEnabled, hour, minute, published, workplaces, sources);
                  setDigest(saved);
                  setDigestEnabled(saved.enabled);
                  setDigestTime(saved.time);
                  setNotice(saved.enabled ? "Günlük ilan maili kaydedildi." : "Günlük ilan maili kapatıldı.");
                } catch (err) {
                  setError(err instanceof Error ? err.message : "Günlük ilan maili kaydedilemedi.");
                } finally {
                  setBusy(false);
                }
              }}
            >
              <label className="check">
                <input type="checkbox" checked={digestEnabled} disabled={digest.canChange === false} onChange={(event) => setDigestEnabled(event.target.checked)} />
                Günlük ilan maili istiyorum
              </label>
              <label>Mail saati
                <input type="time" value={digestTime} disabled={digest.canChange === false} onChange={(event) => setDigestTime(event.target.value)} required />
              </label>
              <label className="query-window">
                Yayın tarihi
                <select
                  value={published}
                  disabled={digest.canChange === false}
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
                      disabled={digest.canChange === false}
                      onChange={() => setWorkplaces((current) => current.includes(option.value)
                        ? current.filter((item) => item !== option.value)
                        : [...current, option.value])}
                    />
                    {option.label}
                  </label>
                ))}
              </div>
              <p className="quiet pick-title">Kaynaklar</p>
              <label className="check">
                <input
                  type="checkbox"
                  checked={sources.length === ALL_SOURCES.length}
                  disabled={digest.canChange === false}
                  onChange={() => setSources(sources.length === ALL_SOURCES.length ? [] : ALL_SOURCES)}
                />
                Tümünü seç
              </label>
              <div className="license-row">
                {ALL_SOURCES.map((source) => (
                  <label key={source} className="check">
                    <input
                      type="checkbox"
                      checked={sources.includes(source)}
                      disabled={digest.canChange === false}
                      onChange={() => setSources((current) => current.includes(source)
                        ? current.filter((item) => item !== source)
                        : [...current, source])}
                    />
                    {SOURCE_LABEL[source]}
                  </label>
                ))}
              </div>
              <button className="scan" type="submit" disabled={busy || digest.canChange === false}>Kaydet</button>
            </form>
            <p className="quiet">
              {digest.changedToday
                ? "Bugünkü değişikliğini yaptın. Yarın tekrar değiştirebilirsin. "
                : ""}
              {digest.lastDigestAt
                ? `Son günlük sorgulama: ${new Date(digest.lastDigestAt).toLocaleString("tr-TR")}.`
                : "Günlük sorgulama henüz çalışmadı."}
            </p>
          </>
        )}
      </section>
      <section className="panel">
        <h2>Şifre değiştir</h2>
        {needsPassword ? (
          <>
            <p>Mevcut şifreni yaz. Yeni şifre en az 8 karakter olsun ve harf ile rakam içersin. Değişince diğer oturumlar kapanır.</p>
            <form className="contact-form" onSubmit={onChangePassword}>
              <label>Mevcut şifre
                <input type="password" autoComplete="current-password" value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)} required />
              </label>
              <label>Yeni şifre
                <input type="password" autoComplete="new-password" value={newPassword} onChange={(event) => setNewPassword(event.target.value)} minLength={8} required />
              </label>
              <label>Yeni şifre tekrar
                <input type="password" autoComplete="new-password" value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} minLength={8} required />
              </label>
              <button className="scan" type="submit" disabled={busy}>{busy ? "Kaydediliyor…" : "Şifreyi güncelle"}</button>
            </form>
          </>
        ) : (
          <p>Bu hesap Google ile açılmış. Şifre değiştirmek yerine Google ile giriş yap.</p>
        )}
      </section>
      <section className="panel">
        <h2>Verilerimi indir</h2>
        <p>Hesap, profil ve eşleşme özetin JSON dosyası olarak iner. Onay için e-postanı{needsPassword ? " ve şifreni" : ""} yaz.{needsGoogle ? " Yalnız Google hesabında önce Google ile yeniden doğrula." : ""}</p>
        {needsGoogle && !googleReady && (
          <button
            className="ghost"
            type="button"
            onClick={async () => {
              setError("");
              try {
                await api.reauthIntent();
                window.location.href = "/oauth2/authorization/google";
              } catch (err) {
                setError(err instanceof Error ? err.message : "Google doğrulaması başlatılamadı.");
              }
            }}
          >
            Google ile doğrula
          </button>
        )}
        {needsGoogle && googleReady && <p className="banner ok">Google doğrulaması tamam. İşleme devam edebilirsin.</p>}
        <form className="contact-form" onSubmit={download}>
          <label>E-posta
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          {needsPassword && (
            <label>Şifre
              <input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
            </label>
          )}
          <button className="scan" type="submit" disabled={busy}>{busy ? "Hazırlanıyor…" : "Verilerimi indir"}</button>
        </form>
      </section>
      <section className="panel">
        <h2>Hesabı sil</h2>
        <p>Silme geri alınamaz. Ayrıntılar <Link to="/hesap-silme">hesap silme</Link> sayfasındadır.</p>
        <form className="contact-form" onSubmit={onDelete}>
          <label>Onay için e-postanı yaz
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          {needsPassword && (
            <label>Şifre
              <input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
            </label>
          )}
          <button className="ghost" type="submit" disabled={busy}>{busy ? "Siliniyor…" : "Hesabımı sil"}</button>
        </form>
      </section>
    </div>
  );
}
