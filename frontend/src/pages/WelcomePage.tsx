import { Link } from "react-router-dom";

export function WelcomePage() {
  return (
    <div className="page">
      <img className="title-image" src="/title.png" alt="İşin İş — İlanları profilinle karşılaştır" />
      <header className="mast slim">
        <div>
          <p className="eyebrow">İşin İş</p>
          <h1>İlanları profilinle karşılaştır</h1>
          <p className="lede">
            Mesleğini ve şartlarını yazarsın. Uygulama kamu ve özel kaynaklardaki ilanları okur,
            uygun olanları ayırır. Sorgulama için üyelik gerekir; önce ne yaptığını görebilirsin.
          </p>
        </div>
      </header>

      <ol className="steps">
        <li>
          <strong>Profilini yaz</strong>
          <span>Meslek, bölüm, şehir ve varsa KPSS, ehliyet, deneyim yeter. Üye olmadan da doldurabilirsin.</span>
        </li>
        <li>
          <strong>İlanlar taranır</strong>
          <span>Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, LinkedIn ve Kariyer.net okunur.</span>
        </li>
        <li>
          <strong>Eşleşenleri gör</strong>
          <span>Her ilanda neden uyduğunu veya neden kontrol gerektiğini okursun. Başvurmadan önce ilanın kendi sayfasını açarsın.</span>
        </li>
        <li>
          <strong>Başvuruyu takip et</strong>
          <span>Beğendiğin ilanı kişisel çalışma ve iş takibine eklersin. Aynı hesap orada da geçerlidir.</span>
        </li>
      </ol>

      <div className="workflow-actions">
        <Link className="scan" to="/profil">Profilini doldur</Link>
        <Link className="ghost" to="/kayit">Üye ol</Link>
        <Link className="ghost" to="/giris">Giriş yap</Link>
        <Link className="ghost" to="/iletisim">Bize ulaşın</Link>
      </div>
    </div>
  );
}
