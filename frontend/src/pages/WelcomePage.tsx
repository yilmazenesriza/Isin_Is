import { Link } from "react-router-dom";

export function WelcomePage() {
  return (
    <div className="page">
      <img className="title-image" src="/title.png" alt="İşin İş — Mesleğine uyan iş ilanlarını profilinle karşılaştır" />
      <header className="mast slim">
        <div>
          <p className="eyebrow">İşin İş</p>
          <h1>Mesleğine uyan iş ilanlarını profilinle karşılaştır</h1>
          <p className="lede">
            Mesleğini, bölümünü ve şehrini yazarsın. Uygulama kamu ve özel kaynaklardaki ilanları okur,
            profiline uyanları ayırır. Üyelik ücretsizdir; CV istenmez. Kayıt olmadan bir kez sorgulayabilirsin.
          </p>
        </div>
      </header>

      <div className="workflow-actions welcome-actions">
        <Link className="scan" to="/profil">Profilini doldur</Link>
        <Link className="ghost" to="/kayit">Üye ol</Link>
        <Link className="ghost" to="/giris">Giriş yap</Link>
        <Link className="ghost" to="/yazilar">Yazılar</Link>
      </div>

      <section className="guide">
        <h2>Profilini yaz, ilanlar taransın</h2>
        <div className="panel">
          <h3>Meslek, bölüm ve şehir yeter</h3>
          <p>Karşılaştırma bu üç bilgiyle başlar. Üye olmadan da profil taslağını doldurabilirsin.</p>
          <h3>KPSS, ehliyet ve deneyimi isteğe bağlı ekle</h3>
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
        <h2>Üyelik ücretsiz, CV istenmez</h2>
        <div className="panel">
          <h3>Kayıt olmadan bir kez sorgulayabilirsin</h3>
          <p>Profilini kaydedip bir kez tarama başlatabilirsin. Sonuçları hesapta tutmak ve yeniden sorgulamak için üyelik gerekir.</p>
          <h3>İşin İş resmî bir kurum değildir</h3>
          <p>Şartlar ilan metninden okunur. Başvurmadan önce ilanın kendi sayfasını kontrol et.</p>
        </div>
      </section>

      <div className="workflow-actions">
        <Link className="scan" to="/profil">Profilini doldur</Link>
        <Link className="ghost" to="/kayit">Ücretsiz üye ol</Link>
        <Link className="ghost" to="/iletisim">Bize ulaşın</Link>
      </div>
    </div>
  );
}
