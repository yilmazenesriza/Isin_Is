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
          <p>Kamu iş ilanları, özel sektör ilanları, KPSS personel alımı, part time ve uzaktan işler ayrı rehberlerde anlatılır. Tarama yine profilindeki üç bilgiyle başlar. Hemşire, öğretmen, şoför, memur, muhasebe veya yazılım gibi net bir unvan, uzun bir cümleden daha iyi eşleşir.</p>
          <p className="guide-links">
            <Link to="/is-ilanlari" title="Meslek ve şehre göre iş ilanları">İş ilanları</Link>
            {" · "}
            <Link to="/kamu-is-ilanlari" title="Kamu iş ilanları">Kamu iş ilanları</Link>
            {" · "}
            <Link to="/ozel-sektor-is-ilanlari" title="Özel sektör iş ilanları">Özel sektör iş ilanları</Link>
            {" · "}
            <Link to="/kpss-personel-alimi" title="KPSS personel alımı">KPSS personel alımı</Link>
            {" · "}
            <Link to="/part-time-is-ilanlari" title="Part time iş ilanları">Part time iş ilanları</Link>
            {" · "}
            <Link to="/uzaktan-is-ilanlari" title="Uzaktan iş ilanları">Uzaktan iş ilanları</Link>
          </p>
        </div>
      </section>

      <section className="guide">
        <h2>Profilini yaz, ilanlar taransın</h2>
        <div className="panel">
          <h3>Meslek, şehir ve çalışma düzeni yeter</h3>
          <p>Karşılaştırma bu üç bilgiyle başlar. Üye olmadan da bir kez tarayabilirsin. Formda mesleğini yaz, şehrini seç, iş yerinde, uzaktan veya hibrit düzeni işaretle. Sonuçta ilanın neden uyduğu veya hangi satırın kontrol edilmesi gerektiği görünür.</p>
          <h3>KPSS, ehliyet ve deneyimi sonra ekle</h3>
          <p>İlanda bu şartlar geçiyorsa profilindeki bilgilerle yan yana okunur. Yoksa alanları boş bırakırsın. Puan türü, ehliyet sınıfı ve deneyim yılı çoğu zaman ilan başlığında değil metnin içindedir.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Kamu ve özel kaynaklardaki açık pozisyonlar</h2>
        <div className="panel">
          <h3>Kariyer Kapısı, Kamu İlan, Resmî Gazete ve İŞKUR</h3>
          <p>Kamu duyuruları bu kaynaklardan okunur. ilan.gov.tr, ÇŞB Yerel Yönetimler ve TÜBİTAK Kariyer de taranır. İlan metni kaynaktan alınır; İşin İş bu kurumların kendisi değildir.</p>
          <h3>LinkedIn, Kariyer.net ve ilan.gov.tr</h3>
          <p>Özel sektör ve diğer açık ilanlar aynı karşılaştırmaya girer. İşin İş bu sitelerin veya kurumların kendisi değildir. Kaynak bağlantısı ilanın üzerinde durur.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Her ilanda neden uyduğunu veya neyi kontrol etmen gerektiğini gör</h2>
        <div className="panel">
          <h3>Aynı ilan listede bir kez durur</h3>
          <p>Aynı pozisyon birden fazla kaynakta çıksa da eşleşenler listesinde bir kez gösterilir. Diğer yayın yerleri aynı kaydın altında durur.</p>
          <h3>Başvurudan önce ilanın kendi sayfasını aç</h3>
          <p>Eşleşme bir işe alım kararı değildir. Şartları kaynak sayfada kontrol eder, başvuruyu orada yaparsın. Son başvuru tarihi, belge listesi ve başvuru adresi kaynakta durur.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Beğendiğin ilanı iş takibine ekle</h2>
        <div className="panel">
          <h3>Aynı hesap çalışma ve başvuru takibinde de geçer</h3>
          <p>Beğendiğin ilanı kişisel çalışma ve iş takibine eklersin. Süreç aynı hesapla devam eder. Takibe eklemek başvuru yapıldığı anlamına gelmez.</p>
        </div>
      </section>

      <section className="guide">
        <h2>İlanı okumadan önce</h2>
        <div className="panel">
          <h3>Şartı başlıktan değil metinden oku</h3>
          <p>KPSS puan türü, ehliyet sınıfı, deneyim yılı ve çalışma düzeni çoğu zaman ilan gövdesinde durur. <Link to="/yazilar/kpss-ehliyet-deneyim-ilan-sarti" title="KPSS, ehliyet ve deneyim ilan şartı">İlan şartını önce oku</Link> yazısı bu satırları tek tek anlatır.</p>
          <h3>Aynı ilanı bir kez gör, başvuruyu kaynakta yap</h3>
          <p>Aynı pozisyon birden fazla sitede çıkabilir. Karşılaştırmadan sonra son başvuru tarihini ve belge listesini kaynağın sayfasında kontrol et. Diğer yazılar <Link to="/yazilar" title="İş arama yazıları">Yazılar</Link> sayfasındadır.</p>
        </div>
      </section>

      <section className="guide">
        <h2>İşin İş nasıl çalışır, kim işletir</h2>
        <div className="panel">
          <h3>Bağımsız karşılaştırma, resmî kurum değil</h3>
          <p>İşin İş, yazdığın profili kamuya açık ilanlarla karşılaştırır. İşletmeci ve adres <Link to="/hakkimizda" title="İşin İş hakkında">Hakkımızda</Link> sayfasındadır. Profilin işverene veya kamu kurumuna gönderilmez. CV istenmez.</p>
          <h3>Eşleşme sonucu başvuru değildir</h3>
          <p>Uygun görünmek işe alınacağın anlamına gelmez. Şartlar ilan metninden okunur ve yanılabilir. Başvurmadan önce ilanın kendi sayfasını kontrol et. Soru için <Link to="/iletisim" title="Bize ulaşın">Bize ulaşın</Link> formunu veya isinis@isinis.com.tr adresini kullan.</p>
        </div>
      </section>

      <section className="guide">
        <h2>Üyelik ücretsiz, CV istenmez</h2>
        <div className="panel">
          <h3>Kayıt olmadan bir kez sorgulayabilirsin</h3>
          <p>Sonuçları hesapta tutmak ve yeniden sorgulamak için üyelik gerekir. Üyelik ücretsizdir. <Link to="/kayit" title="Ücretsiz üye ol">Ücretsiz üye ol</Link> veya <Link to="/profil" title="Profil yaz">profil yaz</Link>.</p>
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
        <Link className="ghost" to="/kayit" title="Ücretsiz üye ol">Ücretsiz üye ol</Link>
        <Link className="ghost" to="/giris" title="Giriş yap">Giriş yap</Link>
        <Link className="ghost" to="/iletisim" title="Bize ulaşın">Bize ulaşın</Link>
      </div>
    </div>
  );
}
