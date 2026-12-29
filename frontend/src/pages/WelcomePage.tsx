import { Link } from "react-router-dom";
import { StartSearch } from "../components/StartSearch";
import { HOME_FAQS } from "../guides";

export function WelcomePage() {
  return (
    <div className="page">
      <StartSearch />

      <section className="guide">
        <h2>İş ilanlarına meslek, şehir ve çalışma düzeniyle bak</h2>
        <div className="panel">
          <h3>Kamu ve özel ilanlar aynı taramada durur</h3>
          <p>Kamu iş ilanları, özel sektör ilanları, KPSS personel alımı, part time ve uzaktan işler ayrı rehberlerde anlatılır. Tarama yine profilindeki üç bilgiyle başlar.</p>
          <p className="guide-links">
            <Link to="/is-ilanlari">İş ilanları</Link>
            {" · "}
            <Link to="/kamu-is-ilanlari">Kamu iş ilanları</Link>
            {" · "}
            <Link to="/ozel-sektor-is-ilanlari">Özel sektör iş ilanları</Link>
            {" · "}
            <Link to="/kpss-personel-alimi">KPSS personel alımı</Link>
            {" · "}
            <Link to="/part-time-is-ilanlari">Part time iş ilanları</Link>
            {" · "}
            <Link to="/uzaktan-is-ilanlari">Uzaktan iş ilanları</Link>
          </p>
        </div>
      </section>

      <section className="guide">
        <h2>Profilini yaz, ilanlar taransın</h2>
        <div className="panel">
          <h3>Meslek, şehir ve çalışma düzeni yeter</h3>
          <p>Karşılaştırma bu üç bilgiyle başlar. Üye olmadan da bir kez tarayabilirsin.</p>
          <h3>KPSS, ehliyet ve deneyimi sonra ekle</h3>
          <p>İlanda bu şartlar geçiyorsa profilindeki bilgilerle yan yana okunur. Yoksa alanları boş bırakırsın.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Kamu ve özel kaynaklardaki açık pozisyonlar</h2>
        <div className="panel">
          <h3>Kariyer Kapısı, Kamu İlan, Resmî Gazete ve İŞKUR</h3>
          <p>Kamu duyuruları bu kaynaklardan okunur. ilan.gov.tr, ÇŞB Yerel Yönetimler ve TÜBİTAK Kariyer de taranır.</p>
          <h3>LinkedIn, Kariyer.net ve ilan.gov.tr</h3>
          <p>Özel sektör ve diğer açık ilanlar aynı karşılaştırmaya girer. İşin İş bu sitelerin veya kurumların kendisi değildir.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Her ilanda neden uyduğunu veya neyi kontrol etmen gerektiğini gör</h2>
        <div className="panel">
          <h3>Aynı ilan listede bir kez durur</h3>
          <p>Aynı pozisyon birden fazla kaynakta çıksa da eşleşenler listesinde bir kez gösterilir.</p>
          <h3>Başvurudan önce ilanın kendi sayfasını aç</h3>
          <p>Eşleşme bir işe alım kararı değildir. Şartları kaynak sayfada kontrol eder, başvuruyu orada yaparsın.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Beğendiğin ilanı iş takibine ekle</h2>
        <div className="panel">
          <h3>Aynı hesap çalışma ve başvuru takibinde de geçer</h3>
          <p>Beğendiğin ilanı kişisel çalışma ve iş takibine eklersin. Süreç aynı hesapla devam eder.</p>
        </div>
      </section>

      <section className="guide">
        <h2>İlanı okumadan önce</h2>
        <div className="panel">
          <h3>Şartı başlıktan değil metinden oku</h3>
          <p>KPSS puan türü, ehliyet sınıfı, deneyim yılı ve çalışma düzeni çoğu zaman ilan gövdesinde durur. <Link to="/yazilar/kpss-ehliyet-deneyim-ilan-sarti">İlan şartını önce oku</Link> yazısı bu satırları tek tek anlatır.</p>
          <h3>Aynı ilanı bir kez gör, başvuruyu kaynakta yap</h3>
          <p>Aynı pozisyon birden fazla sitede çıkabilir. Karşılaştırmadan sonra son başvuru tarihini ve belge listesini kaynağın sayfasında kontrol et. Diğer yazılar <Link to="/yazilar">Yazılar</Link> sayfasındadır.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Üyelik ücretsiz, CV istenmez</h2>
        <div className="panel">
          <h3>Kayıt olmadan bir kez sorgulayabilirsin</h3>
          <p>Sonuçları hesapta tutmak ve yeniden sorgulamak için üyelik gerekir.</p>
          <h3>İşin İş resmî bir kurum değildir</h3>
          <p>Şartlar ilan metninden okunur. Başvurmadan önce ilanın kendi sayfasını kontrol et.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Sık sorulanlar</h2>
        <div className="panel">
          {HOME_FAQS.map((faq) => (
            <div key={faq.question}>
              <h3>{faq.question}</h3>
              <p>{faq.answer}</p>
            </div>
          ))}
        </div>
      </section>

      <div className="workflow-actions">
        <Link className="ghost" to="/kayit">Ücretsiz üye ol</Link>
        <Link className="ghost" to="/giris">Giriş yap</Link>
        <Link className="ghost" to="/iletisim">Bize ulaşın</Link>
      </div>
    </div>
  );
}
