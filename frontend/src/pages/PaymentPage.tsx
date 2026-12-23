import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";

export function PaymentPage() {
  const navigate = useNavigate();
  const [name, setName] = useState("");
  const [phone, setPhone] = useState("");
  const [address, setAddress] = useState("");
  const [token, setToken] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [open, setOpen] = useState<boolean | null>(null);
  const [acceptedSale, setAcceptedSale] = useState(false);

  useEffect(() => {
    api.subscription()
      .then((plan) => setOpen(plan.checkoutOpen))
      .catch((err: Error) => setError(err.message));
  }, []);

  async function start(event: FormEvent) {
    event.preventDefault();
    if (!acceptedSale) {
      setError("Ödemeden önce mesafeli satış ve iade şartlarını onaylaman gerekiyor.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const started = await api.subscriptionCheckout(name, phone, address);
      setToken(started.iframeToken);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Ödeme formu açılamadı.");
    } finally {
      setBusy(false);
    }
  }

  if (open === false) {
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">Ücretli plan</p>
            <h1>Kartla ödeme henüz açık değil</h1>
            <p className="lede">Plan açılınca haber verilmesini Hesap sayfasından kaydedebilirsin.</p>
          </div>
        </header>
        <Link className="scan" to="/hesap">Hesaba dön</Link>
      </div>
    );
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Ücretli plan</p>
          <h1>Aylık 49,99 TL</h1>
          <p className="lede">
            Ödeme PayTR sayfasında alınır. Kart numarası İşin İş sunucusuna gelmez.
            Ödeme onaylanınca 30 gün boyunca tarama beklemesi kalkar.
          </p>
        </div>
      </header>
      {error && <p className="banner">{error}</p>}
      {!token ? (
        <form className="panel contact-form" onSubmit={start}>
          <label>Ad soyad
            <input value={name} onChange={(event) => setName(event.target.value)} maxLength={60} required />
          </label>
          <label>Telefon
            <input value={phone} onChange={(event) => setPhone(event.target.value)} inputMode="tel" maxLength={20} required />
          </label>
          <label>Fatura adresi
            <textarea value={address} onChange={(event) => setAddress(event.target.value)} maxLength={400} required />
          </label>
          <label className="check">
            <input type="checkbox" checked={acceptedSale} onChange={(event) => setAcceptedSale(event.target.checked)} />
            <span>
              <Link to="/mesafeli-satis">Mesafeli satış sözleşmesini</Link> ve <Link to="/teslimat-iade">teslimat ve iade şartlarını</Link> okudum.
              Ücretli planın ödeme onayından hemen sonra açılmasını istiyorum.
            </span>
          </label>
          <button className="scan" type="submit" disabled={busy || open !== true}>
            {busy ? "Form açılıyor…" : "PayTR ile öde"}
          </button>
        </form>
      ) : (
        <section className="panel paytr-frame">
          <iframe title="PayTR ödeme" src={`https://www.paytr.com/odeme/guvenli/${token}`} />
        </section>
      )}
      <p className="quiet"><button className="ghost" type="button" onClick={() => navigate("/hesap")}>Vazgeç</button></p>
    </div>
  );
}

export function PaymentDonePage() {
  const [paid, setPaid] = useState(false);
  const [tries, setTries] = useState(0);

  useEffect(() => {
    let stop = false;
    async function poll() {
      try {
        const plan = await api.subscription();
        if (!stop && plan.paid) {
          setPaid(true);
          return;
        }
      } catch {
        // Bildirim birkaç saniye gecikebilir.
      }
      if (!stop) {
        setTries((count) => count + 1);
      }
    }
    poll();
    const timer = window.setInterval(poll, 2000);
    return () => {
      stop = true;
      window.clearInterval(timer);
    };
  }, []);

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Ücretli plan</p>
          <h1>{paid ? "Ödeme alındı" : "Ödeme kontrol ediliyor"}</h1>
          <p className="lede">
            {paid
              ? "Ücretli planın açıldı. Tarama beklemesi bu dönem boyunca yok."
              : tries > 8
                ? "Onay henüz gelmedi. Biraz sonra Hesap sayfasını yenile. Tutar çekildiyse plan bildirim gelince açılır."
                : "PayTR bildirimi gelince ücretli plan açılır. Bu sayfayı kapatma."}
          </p>
        </div>
      </header>
      <Link className="scan" to="/hesap">Hesaba dön</Link>
    </div>
  );
}

export function PaymentFailPage() {
  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Ücretli plan</p>
          <h1>Ödeme tamamlanmadı</h1>
          <p className="lede">Kartından tahsilat olmadıysa plan açılmaz. İstersen yeniden deneyebilirsin.</p>
        </div>
      </header>
      <div className="workflow-actions">
        <Link className="scan" to="/odeme">Yeniden dene</Link>
        <Link className="ghost" to="/hesap">Hesaba dön</Link>
      </div>
    </div>
  );
}
