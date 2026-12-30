export const LEGAL_UPDATED = "30 Aralık 2026";
export const CONTACT_EMAIL = "isinis@isinis.com.tr";
export const SITE_NAME = "İşin İş";
export const SITE_DOMAIN = "isinis.com.tr";

export interface LegalSection {
  title: string;
  paragraphs: string[];
  table?: { headers: string[]; rows: string[][] };
}

export interface LegalDoc {
  slug: string;
  title: string;
  eyebrow: string;
  intro: string;
  sections: LegalSection[];
}

export const kvkkDoc: LegalDoc = {
  slug: "kvkk",
  title: "KVKK Aydınlatma Metni",
  eyebrow: "Kişisel veriler",
  intro: "Bu metin, 6698 sayılı Kişisel Verilerin Korunması Kanunu kapsamında İşin İş hizmetinde kişisel verilerin nasıl işlendiğini açıklar. Aydınlatma metnini okumak veya kullanım koşullarını kabul etmek, isteğe bağlı işlemlere açık rıza verdiğin anlamına gelmez.",
  sections: [
    {
      title: "1. Veri sorumlusu",
      paragraphs: [
        "Hizmet adı: İşin İş. Alan adı: isinis.com.tr. İşin İş bağımsız bir ilan karşılaştırma hizmetidir; kamu kurumu değildir.",
        "Veri sorumlusu: Enes Rıza Yılmaz. Adres: Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU E-posta: isinis@isinis.com.tr.",
        "Başvuru, destek ve KVKK talepleri bu adrese yazılı olarak veya sistemde kayıtlı e-posta adresinden isinis@isinis.com.tr adresine yapılabilir. Kimlik doğrulaması için yalnızca gerekli bilgi istenir. Şifre veya kimlik belgesi görüntüsü gönderme."
      ]
    },
    {
      title: "2. İşlenen veriler",
      paragraphs: [
        "Hesap açmadan karşılama sayfasını görebilir, profilini kaydedip bir kez sorgulayabilirsin. Kayıtsız profil ve bu tek sorgunun eşleşmeleri ISINIS_GUEST çereziyle tanınır; üye olunca hesaba aktarılır. Kullanılmayan kayıtsız kayıtlar 30 gün sonra silinir. Tarayıcıdaki profil taslağı ayrıca sessionStorage içinde (anahtar: isinis_profile_draft) durur; sekme kapanınca silinir.",
        "Hesap: e-posta adresi, varsa şifrenin geri döndürülemez özeti, e-postanın doğrulanıp doğrulanmadığı, hesap oluşturma zamanı, aydınlatma metninin okunduğu ve kullanım koşullarının kabul edildiği zaman, hesabın aktif olup olmadığı. Şifre ile kayıtta 30 dakika geçerli, tek kullanımlık doğrulama bağlantısı bu e-postaya gider. Google ile giriş seçilirse Google hesap kimliği, Google hesabındaki e-posta ve bu e-postanın doğrulanmış olduğu bilgisi de alınır. Google ad veya profil fotoğrafı gönderebilir; bunlar hesap kaydına yazılmaz. Kayıtlı üyeler günlük ilan mailini Hesap sayfasından işaretleyebilir. İşaretlenirse seçilen saat, varsayılan 08:15, günlük sorgulamanın yayın tarihi, çalışma düzeni ve kaynak seçimi ile son günlük sorgulama zamanı tutulur. Her girişin ve çıkışın zamanı kaydedilir. Kayıt, oturum güvenliği ve üye yönetimi içindir. Hesap verilerini indirdiğinde son giriş ve çıkış zamanların da dosyada olur.",
        "Profil: ad, doğum tarihi, şehir, tercih edilen iller, öğrenim, bölüm, üniversite, mezuniyet yılı, KPSS ve diğer sınav puanları, sürücü belgesi, deneyim, meslek, yetenek ve anahtar kelimeler. Cinsiyet istenmez, saklanmaz ve eşleştirmede kullanılmaz.",
        "Engelli raporu isteğe bağlıdır. Profilde yalnız «Engelli raporum var» kutusunu işaretlersen bu evet/hayır bilgisi saklanır. Rapor belgesi, engellilik oranı, tanı veya sağlık belgesi istenmez ve saklanmaz. İşaretlemezsen engelli kadro ilanları listelenmez. İşareti kaldırırsan bilgi false olarak güncellenir.",
        "Sendika üyeliği, din, siyasi düşünce, adli sicil, cinsel hayat, biyometrik veya genetik veri istenmez. Deneyim özeti ve anahtar kelime gibi serbest metinlere bunları veya sağlık ayrıntısı yazma. Yazılmışsa profilinden silebilir veya silinmesini isteyebilirsin.",
        "Eşleştirme: profiline göre üretilen ilan eşleşmeleri, puan, uygunluk sonucu ve gerekçeler; sorgulama zamanı ve kaynak tarama özeti. Üye günlük ilan mailini işaretlediyse seçtiği saatte, kaydettiği yayın tarihi, çalışma düzeni ve kaynaklara göre günlük sorgulama da çalışır. Son sorgulamadan bu yana yeni ilan varsa veya son başvurusu yaklaşan ilan bulunursa e-posta gider.",
        "Merkezi atama tercih listesi: giriş yapmış üyenin oluşturduğu listedeki tercih kodları, bunların sırası, listenin ait olduğu kılavuz ve son güncelleme zamanı hesaba bağlı saklanır. Giriş yapmadan oluşturulan liste tarayıcıda durur; giriş yapıp merkezi atama sayfasını açınca hesaba aktarılır ve tarayıcıdan silinir. Liste ÖSYM’ye veya başka bir kuruma gönderilmez.",
        "İletişim ve destek: bize ulaşın formundaki ad, e-posta ve mesaj. Form içeriği uygulama veritabanına yazılmaz. Aynı isinis.com.tr posta hizmeti üzerinden isinis@isinis.com.tr kutusuna e-posta olarak gider.",
        "Ücretli plan: ödeme sırasında yazdığın ad soyad, telefon ve fatura adresi; sipariş numarası, tutar ve ödeme sonucu. Kart numarası ve CVV İşin İş tarafından istenmez ve saklanmaz. Ödeme PayTR üzerinde alınır.",
        "Teknik kayıtlar: oturumun kurulması ve güvenliğin sağlanması için IP adresi, tarayıcı bilgisi ve istek zamanı sunucu kayıtlarında işlenebilir. Giriş, kayıt, şifre sıfırlama ve iletişim formunda kısa bir doğrulama sorusu sorulur.",
        "CV analizi isteğe bağlıdır ve üyelik ister. Yüklediğin PDF veya yapıştırdığın CV metni analiz süresince işlenir, veritabanına yazılmaz ve işverene gönderilmez. Analiz için metin Google Gemini’ye iletilir. CV’de kimlik, sağlık veya başka özel nitelikli veri varsa bunları analizden önce çıkar."
      ]
    },
    {
      title: "3. Amaç, hukuki sebep ve açık rıza sınırı",
      paragraphs: [
        "Hesap açma, oturum, profil kaydı, tercih listesinin hesapta saklanması, ilan eşleştirme ve kişisel çalışma alanına aynı hesapla geçiş: sözleşmenin kurulması ve ifası, KVKK m. 5/2-c.",
        "Ücretli planın açılması, dönem takibi ve ödeme kaydı: sözleşmenin kurulması ve ifası, KVKK m. 5/2-c. Fatura ve muhasebe için gereken kayıtlar hukuki yükümlülük kapsamında saklanabilir.",
        "Şifre sıfırlama, iletişim formu ve KVKK başvurularını yanıtlama: talebin üzerine sözleşmenin ifası veya hukuki yükümlülük, KVKK m. 5/2-c ve m. 5/2-ç.",
        "Yetkisiz erişimi önleme, kötüye kullanımı sınırlama ve hizmet güvenliği: temel haklarına zarar vermemek kaydıyla meşru menfaat, KVKK m. 5/2-f.",
        "Kayıt sırasında istenen iki onay birbirinden ayrıdır: aydınlatma metnini okuduğunun kaydı ve kullanım koşullarının kabulü. İkisi de pazarlama, reklam, yurt dışı aktarım veya engelli raporu işareti için açık rıza değildir.",
        "Engelli raporu kutusu ayrı ve isteğe bağlıdır. Kutuyu işaretleyip profili kaydetmen, bu evet/hayır bilgisinin yalnız engelli kadro ilanlarını eşleştirmek için işlenmesine açık rızadır. Bu rıza, profilin işverenlere gönderilmesi anlamına gelmez. İşareti kaldırıp kaydedince rıza geri alınmış olur.",
        "İşin İş, profilini kamu kurumlarına veya işverenlere başvuru olarak göndermez. Başvuru, ilanın kendi sayfasında yapılır.",
        "Pazarlama e-postası gönderilmez ve kullanıcı verisi satılmaz. Google Ads, kayıt dönüşümünü ölçmek için sayfa görüntüleme ve kayıt olayını Google’a iletebilir. Google AdSense, sitede reklam göstermek için çerez ve benzeri tanımlayıcı kullanabilir. Bu ölçüm ve reklam, profilin işverenlere gönderilmesi değildir. Aydınlatma metninin okunması reklam için ayrıca bir açık rıza yerine geçmez."
      ]
    },
    {
      title: "4. Toplama yöntemi",
      paragraphs: [
        "Veriler; kayıt ve giriş formları, profil formu, merkezi atama tercih listesi, sorgulama işlemi, iletişim formu ve sunucu istekleri üzerinden elektronik ortamda toplanır.",
        "Google ile giriş isteğe bağlıdır. Bu yolu seçersen tarayıcı Google hesap sayfasına gider. Google, giriş sonucunu İşin İş’e döndürür. Hesap e-posta ve şifre ile de açılır."
      ]
    },
    {
      title: "5. Aktarım ve yurt dışı",
      paragraphs: [
        "Alıcı grupları: alan adı ve DNS, e-posta ve iletişim formu için posta hizmeti, uygulama sunucusu ve veritabanı barındırması, aynı işletmecinin Kişisel Çalışma ve İş Takibi uygulaması, Google ile giriş seçildiğinde Google, kayıt dönüşümü ölçümü için Google Ads, sitede reklam gösterimi için Google AdSense, CV analizi seçildiğinde Google Gemini, ücretli plan ödemesinde PayTR, kanunen yetkili kamu kurumları.",
        "Ücretli plan seçilirse tarayıcı PayTR ödeme sayfasını açar. PayTR’ye e-posta, ad soyad, telefon, fatura adresi, sipariş numarası, tutar ve işlem IP’si gider. Kart bilgisi PayTR formunda girilir. PayTR Ödeme ve Elektronik Para Kuruluşu A.Ş. ödemeyi kendi kurallarıyla işler.",
        "Kişisel çalışma ve iş takibi ayrı bir uygulamadır. Geçişte e-posta adresi, 90 saniye geçerli ve tek kullanımlık bir giriş biletiyle o uygulamaya iletilir. Bilet; e-posta, varsa görünen ad, son kullanma zamanı ve tekil kimlik taşır. Şifre, profil veya eşleşme sonucu bu biletle gönderilmez.",
        "Alan adının DNS hizmeti Turhost üzerindedir. Turhost markası Çizgi Telekomünikasyon Anonim Şirketi tarafından işletilir.",
        "E-posta gönderimi, doğrulama iletisi, şifre sıfırlama iletisi ve bize ulaşın formu aynı posta yolunu kullanır. Posta sunucusu srvm06.trwww.com olup Turhost / Çizgi Telekomünikasyon A.Ş. altyapısındadır. Bu sunucunun adresi 185.15.41.181’dir ve İstanbul, Türkiye’de barınır. Form ve posta kutusu ayrı bir yurt dışı işleyiciye gitmez.",
        "Uygulama sunucusu ve veritabanı Turhost / Çizgi Telekomünikasyon A.Ş. tarafından sağlanan VPS üzerinde Türkiye’de barınır. Sunucu adresi 92.119.78.38’dir. Turhost’un yayımladığı konum İstanbul’dur. Bu barındırma yurt dışı aktarım değildir.",
        "Google ile giriş seçilirse kimlik doğrulama Google üzerinden yapılır. Bu sırada tarayıcı Google’a gider; Google hesap kimliği, e-posta ve doğrulama sonucu İşin İş’e döner. Google bu işlemi Türkiye dışında işleyebilir. E-posta ve şifre ile girişte bu aktarım olmaz. Sayfa yazı tipleri yerel sistem yazı tipiyle gösterilir; Google Fonts kullanılmaz. Aydınlatma metnini okumak, Google ile giriş veya yurt dışı aktarım için açık rıza değildir.",
        "CV analizi seçilirse CV metni analiz için Google Gemini’ye iletilir. Google bu metni Türkiye dışında işleyebilir. Analiz bitince İşin İş CV metnini saklamaz. CV analizi, ilan karşılaştırması için zorunlu değildir.",
        "Yetkili kamu kurumlarına, kanunen zorunlu bir talep olduğunda ve talep edilen kapsamda aktarım yapılabilir.",
        "İşin İş kullanıcı profillerini diğer kullanıcılara açmaz."
      ]
    },
    {
      title: "6. Saklama ve silme",
      paragraphs: [
        "Süre dolunca veri silinir, yok edilir veya kimliği belirlenemeyecek hale getirilir. Hesap silme işlemi Hesap sayfasından veya e-posta talebiyle yapılır."
      ],
      table: {
        headers: ["Kayıt", "Süre", "Süre sonunda"],
        rows: [
          ["Hesap ve profil", "Hesap açık olduğu sürece", "Hesap silinince aktif veritabanından kaldırılır"],
          ["Hesaptaki merkezi atama tercih listesi", "Hesap açık olduğu sürece veya sen listeden çıkarana kadar", "Hesap silinince kaldırılır"],
          ["Eşleşme ve sorgulama kayıtları", "Hesap açık olduğu sürece", "Hesap silinince kaldırılır"],
          ["Ücretli plan sipariş kaydı", "Hesap açık olduğu sürece; fatura yükümlülüğü varsa o süre", "Hesap silinince uygulama kaydı kaldırılır; kanuni saklama varsa o kayıt ayrıca tutulabilir"],
          ["Şifre sıfırlama kaydı", "Bağlantı 30 dakika geçerlidir", "Hesap silinince kaldırılır; süresi dolan bağlantı kullanılamaz"],
          ["E-posta doğrulama kaydı", "Bağlantı 30 dakika geçerlidir", "Kullanılınca veya hesap silinince kaldırılır; süresi dolan bağlantı kullanılamaz"],
          ["Oturum çerezi ISINIS_SESSION", "Çıkışa veya tarayıcı oturumunun bitimine kadar", "Çıkışta geçersiz olur"],
          ["Kayıtsız sorgu çerezi ISINIS_GUEST", "30 gün veya üye olana kadar", "Üye olunca veya süre dolunca silinir"],
          ["Giriş ve çıkış zamanları", "Hesap açık olduğu sürece", "Hesap silinince kaldırılır"],
          ["Giriş bileti", "90 saniye, tek kullanım", "Süre dolunca veya kullanılınca geçersiz olur"],
          ["Tarayıcıdaki tercih listesi (localStorage)", "Sen silene veya giriş yapıp hesaba aktarana kadar", "Hesaba aktarılınca tarayıcıdan silinir"],
          ["Profil taslağı (sessionStorage)", "Tarayıcı sekmesi açıkken", "Sekme kapanınca silinir"],
          ["İletişim formu e-postası", "Talebin kapanmasından sonra en fazla 12 ay", "Süre sonunda posta kutusundan silinir; uyuşmazlık varsa uyuşmazlık bitene kadar tutulabilir"],
          ["KVKK başvuru yazışması", "Başvurunun sonuçlanmasından sonra en fazla 2 yıl", "Süre sonunda silinir; kanuni saklama varsa o süre uygulanır"],
          ["Teknik güvenlik kayıtları", "En fazla 90 gün", "Süre sonunda silinir veya kimliksizleştirilir"],
          ["Yedek", "Yedek alınırsa en fazla 30 gün", "Süre sonunda silinir; silinen hesap yedekte bu süre boyunca kalabilir"]
        ]
      }
    },
    {
      title: "7. Otomatik eşleştirme ve itiraz",
      paragraphs: [
        "İlan eşleştirmesi otomatik yapılır. Sistem, profil alanlarını ilan metnindeki şartlarla karşılaştırır; puan, uygun veya kontrol gerekli sonucu ve gerekçe üretir. Cinsiyet karşılaştırmaya girmez. İlan metninde cinsiyet şartı geçerse ilan elenmez; sonuç kontrol gerekli olarak işaretlenir. Bu şartı ilanın kendi sayfasından kendin değerlendirirsin.",
        "Bu sonuç işe yerleştirme, sınav sonucu veya başvuru kabulü kararı değildir. Başvuruyu sen, ilanın kendi sayfasında yaparsın. Eşleşme sonucu işverenlere gönderilmez.",
        "Sonucun yanlış olduğunu düşünürsen ilan sayfasındaki kaynak metni kontrol et, profilini düzelt ve yeniden sorgula. İnsan incelemesi için hesap e-postandan isinis@isinis.com.tr adresine ilan bağlantısını, gördüğün sonucu ve itiraz nedenini yaz. Başvuru en geç 30 gün içinde yanıtlanır.",
        "KVKK m. 11 uyarınca münhasıran otomatik sistemle aleyhine bir sonuç doğmasına itiraz edebilirsin."
      ]
    },
    {
      title: "8. Hakların",
      paragraphs: [
        "KVKK m. 11 kapsamında; verilerinin işlenip işlenmediğini öğrenme, işlenmişse bilgi isteme, amacına uygun kullanılıp kullanılmadığını öğrenme, yurt içinde veya yurt dışında aktarıldığı üçüncü kişileri bilme, eksik veya yanlış işlenmişse düzeltilmesini isteme, şartları oluştuğunda silinmesini veya yok edilmesini isteme, bu işlemlerin aktarıldığı üçüncü kişilere bildirilmesini isteme, münhasıran otomatik sistemlerle aleyhine bir sonuç çıkmasına itiraz etme ve kanuna aykırı işleme nedeniyle zararın giderilmesini talep etme hakların vardır.",
        "Başvurunu Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU adresine yazılı olarak veya sistemde kayıtlı e-posta adresinden isinis@isinis.com.tr adresine iletebilirsin. Kimliğini doğrulamak için yalnızca gerekli bilgi istenir. Şifre, kimlik belgesi görüntüsü veya ödeme bilgisi gönderme.",
        "Başvurular en kısa sürede ve en geç 30 gün içinde yanıtlanır. Başvuru kural olarak ücretsizdir. Yanıt yetersiz kalırsa Kişisel Verileri Koruma Kurulu’na şikâyet hakkın saklıdır."
      ]
    },
    {
      title: "9. Yedekler",
      paragraphs: [
        "Yedek alınırsa yalnızca veri kaybı hâlinde geri yükleme için kullanılır. Yedekler en fazla 30 gün saklanır ve süresi dolunca silinir.",
        "Hesap silindikten sonra alınmış yedeklerde veriler bu süre boyunca kalabilir. Yedek saklama, aktif veritabanındaki silme işleminin yerine geçmez."
      ]
    },
    {
      title: "10. Site ve dış bağlantılar",
      paragraphs: [
        "Site, yazı tipi için yerel sistem yazı tipini kullanır. Kayıt dönüşümünü ölçmek için Google Ads etiketi, reklam göstermek için Google AdSense kodu kullanılır.",
        "Google ile giriş seçildiğinde Google hesap sayfasına geçilir. İlanın kaynak sayfasına, PayTR ödeme sayfasına veya Kişisel Çalışma ve İş Takibi uygulamasına geçtiğinde o hizmetin kendi veri işleme kuralları uygulanır."
      ]
    },
    {
      title: "11. Güncelleme",
      paragraphs: [
        "Güncel metin sitede yayımlanır. Aydınlatma metninin değişmesi, yeni bir açık rıza gerektiren faaliyet için kendiliğinden rıza oluşturmaz."
      ]
    }
  ]
};

export const privacyDoc: LegalDoc = {
  slug: "gizlilik",
  title: "Gizlilik Politikası",
  eyebrow: "Gizlilik",
  intro: "İşin İş, kamu kurumu değildir. İlanları kamuya açık kaynaklardan okur, profilinle karşılaştırır. İsteğe bağlı CV analizi ayrı sekmededir. Bu politika, sitede hangi bilgilerin tutulduğunu ve nasıl korunduğunu özetler. Ayrıntılı aydınlatma KVKK metnindedir.",
  sections: [
    {
      title: "Ne yapılır, ne yapılmaz",
      paragraphs: [
        "İşin İş resmî bir kurum adına hizmet vermez. Profilin işverenlere veya kamu kurumlarına iletilmez.",
        "Eşleşme sonucu başvuru garantisi değildir. İlandaki şartları kaynağın kendi sayfasından kontrol etmen gerekir.",
        "Hesap bilgilerin diğer kullanıcılara gösterilmez. Sitede herkese açık profil, yorum veya kullanıcılar arası mesajlaşma yoktur.",
        "Ücretli plan ödemesi PayTR üzerinden alınır. Kart numarası İşin İş sunucusuna yazılmaz."
      ]
    },
    {
      title: "Reklam ve Google çerezleri",
      paragraphs: [
        "Sitede reklam göstermek için Google AdSense kodu, kayıt dönüşümünü ölçmek için Google Ads etiketi yüklenir. Google dahil üçüncü taraf sağlayıcılar, bu sitedeki veya diğer sitelerdeki önceki ziyaretlere göre reklam göstermek için çerez kullanabilir.",
        "Google’ın reklam çerezlerini kullanması, Google’ın ve iş ortaklarının bu siteye veya internetteki diğer sitelere yaptığın ziyaretlere göre reklam göstermesini sağlar. Google’ın iş ortağı sitelerinde veriyi nasıl kullandığı https://policies.google.com/technologies/partner-sites adresinde anlatılır.",
        "Kişiselleştirilmiş reklamları https://adssettings.google.com/ adresinden kapatabilirsin. Bazı üçüncü taraf sağlayıcıların kişiselleştirilmiş reklam çerezlerini kapatmak için https://www.aboutads.info/ adresine de bakabilirsin.",
        "Bu reklam ve ölçüm, profilinin işverenlere gönderilmesi değildir. Ayrıntı çerez politikasında ve KVKK aydınlatma metnindedir.",
        "CV analizi seçilirse yüklenen PDF veya yapıştırılan metin analiz için Google Gemini’ye gider. CV veritabanına yazılmaz ve işverene gönderilmez."
      ]
    },
    {
      title: "Hesap ve güvenlik",
      paragraphs: [
        "Şifreler düz metin olarak saklanmaz. Oturum, tarayıcıda HttpOnly çerez ile tutulur.",
        "Şifre sıfırlama bağlantısı 30 dakika geçerlidir ve tek kullanımlıktır. Sıfırlama isteğinde hesabın olup olmadığı dışarıya açıklanmaz.",
        "Google ile giriş isteğe bağlıdır. Seçilirse hesap, Google hesabındaki doğrulanmış e-posta ve Google hesap kimliği ile açılır. E-posta ve şifre ile giriş de kullanılabilir."
      ]
    },
    {
      title: "Profil taslağı ve tercih listesi",
      paragraphs: [
        "Üye olmadan doldurduğun profil, tarayıcının oturum deposunda kalır. Üye olduktan sonra hesaba yazılır. Ortak kullanılan bir cihazda işin bitince çıkış yap ve sekmeyi kapat.",
        "Giriş yaptığında merkezi atama tercih listen hesabında saklanır ve yalnız sen görebilirsin. Giriş yapmadan oluşturduğun liste tarayıcında kalır; giriş yapıp merkezi atama sayfasını açtığında hesabına aktarılır. Liste ÖSYM’ye gönderilmez."
      ]
    },
    {
      title: "Çocuklar",
      paragraphs: [
        "Hizmet 18 yaşından küçükler için tasarlanmamıştır. 18 yaşından küçüksen hesap açma ve profil bilgisi girme."
      ]
    },
    {
      title: "İletişim",
      paragraphs: [
        "Gizlilik soruları için Enes Rıza Yılmaz, Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU adresine veya isinis@isinis.com.tr adresine yazabilirsin."
      ]
    }
  ]
};

export const termsDoc: LegalDoc = {
  slug: "kosullar",
  title: "Kullanım Koşulları",
  eyebrow: "Koşullar",
  intro: "İşin İş’i kullanarak bu koşulları kabul etmiş olursun. Koşullar, hizmetin ne olduğunu ve sorumluluk sınırını açıklar. Koşulların kabulü, aydınlatma metninin yerine geçmez ve açık rıza sayılmaz.",
  sections: [
    {
      title: "Hizmet",
      paragraphs: [
        "İşin İş, kamuya açık ilan kaynaklarını tarar ve girdiğin profil bilgileriyle karşılaştırır. Sonuç, hangi şartın uyduğunu veya kontrol gerektiğini gösterir.",
        "Hizmet resmî başvuru kanalı değildir. Başvuru, ilanı yayımlayan kurumun veya işverenin kendi sayfasından yapılır.",
        "Kaynak sitelerdeki gecikme, eksik metin veya değişen şartlar sonuca yansıyabilir. Doğrulanamayan bir şart uygun sayılmaz; yine de ilanın güncel hâlini kendin kontrol etmelisin.",
        "Eşleşme sonucuna itiraz için ilan bağlantısını ve gerekçeni isinis@isinis.com.tr adresine yazabilirsin."
      ]
    },
    {
      title: "Hesap",
      paragraphs: [
        "Kayıt olmadan bir kez sorgulama yapılabilir. Sonraki sorgulamalar, sonuçları hesapta tutmak ve kişisel çalışma alanı için üyelik gerekir. Hesap bilgilerinin doğru ve güncel olmasından sen sorumlusun.",
        "Ücretsiz hesapta tarama aralığı 3 saattir. Ücretli plan aylık 49,99 TL’dir. Ödeme PayTR ile alınır. Onaylanan ödeme 30 gün açar; tarama beklemesi kalkar. Dönem bitince yeniden ödeme gerekir. Açık dönemi Hesap sayfasından dönem sonunda kapatabilirsin. Kartından tahsilat olmadan plan açılmaz. Mesafeli satış sözleşmesi ile teslimat ve iade şartları ayrı sayfalardadır.",
        "Hesabını başkasıyla paylaşma. Şifreni Hesap sayfasından değiştirebilirsin. Şüpheli bir giriş görürsen şifreni değiştir ve bize yaz.",
        "Hizmeti bozacak otomatik tarama, yetkisiz erişim veya başkasının hesabını kullanma yasaktır."
      ]
    },
    {
      title: "İçerik",
      paragraphs: [
        "İlan metinleri kaynak sitelere aittir. İşin İş bu metinleri eşleştirme amacıyla okur; kaynak sitedeki koşullar geçerlidir.",
        "Profile sağlık belgesi, engellilik oranı, tanı, sendika, adli sicil veya kimlik belgesi yazma. Engelli kadro ilanları için profildeki isteğe bağlı kutuyu kullanabilirsin."
      ]
    },
    {
      title: "Sorumluluk",
      paragraphs: [
        "Eşleşme sonucu işe yerleşme, sınav sonucu veya başvuru kabulü garantisi vermez.",
        "Hizmet, bakım veya kaynak sitelerdeki kesinti nedeniyle geçici olarak durabilir.",
        "Kanunun izin verdiği ölçüde, dolaylı zararlardan sorumluluk kabul edilmez. Tüketici mevzuatından doğan hakların saklıdır."
      ]
    },
    {
      title: "Hesabı kapatma",
      paragraphs: [
        "Hesabını Hesap sayfasından silebilirsin. Silme sonrası aynı e-posta ile yeniden kayıt olabilirsin; önceki eşleşmeler geri gelmez."
      ]
    }
  ]
};

export const cookieDoc: LegalDoc = {
  slug: "cerez",
  title: "Çerez Politikası",
  eyebrow: "Çerezler",
  intro: "İşin İş oturum için zorunlu çerez kullanır. Kayıt dönüşümünü ölçmek için Google Ads etiketi, reklam göstermek için Google AdSense kodu da yer alır. Zorunlu oturum çerezi ile tarayıcı depolaması birbirinden ayrıdır.",
  sections: [
    {
      title: "Zorunlu ve ölçüm ayrımı",
      paragraphs: [
        "Oturum çerezi hesabın çalışması için zorunludur. Buna ek olarak Google Ads dönüşüm etiketi, reklamdan gelen kayıt işlemlerini ölçmek için çerez kullanabilir ve veriyi Google’a iletebilir. Google AdSense de reklam göstermek ve ölçmek için çerez kullanabilir.",
        "Çerez bildirimindeki Anladım düğmesi bilgilendirmeyi kapatır. Reklam çerezlerini tarayıcı ayarlarından veya reklam engelleyiciyle engelleyebilirsin."
      ]
    },
    {
      title: "Zorunlu oturum çerezi",
      paragraphs: [
        "Giriş yaptığında ISINIS_SESSION adlı çerez oluşur. Bu çerez oturumu tanır, HttpOnly’dir, SameSite=Lax olarak gönderilir ve reklam amacıyla kullanılmaz.",
        "Kayıt olmadan profil kaydedip sorgularsan ISINIS_GUEST adlı çerez oluşur. Bu çerez bir kerelik sorguyu ve sonuçları tanır, HttpOnly’dir, SameSite=Lax olarak gönderilir ve reklam amacıyla kullanılmaz.",
        "Çerezi tarayıcıdan silersen veya engellersen giriş yapılamaz. Çıkış yapınca oturum kapanır."
      ]
    },
    {
      title: "Oturum deposu ve yerel depolama",
      paragraphs: [
        "sessionStorage çerez değildir; yalnızca açık sekmede durur. isinis_profile_draft üye olmadan doldurulan profil taslağını tutar. isinis_next girişten sonra dönülecek iç sayfayı tutar. isinis_ads_signup Google ile kayıt tamamlandığında dönüşümün bir kez ölçülmesini sağlar.",
        "localStorage içinde isinis_cookie_notice kaydı çerez bildiriminin kapatıldığını hatırlar. isinis-merkezi-list, giriş yapmadan oluşturduğun merkezi atama tercih listesinin kodlarını tutar ve giriş yapıp merkezi atama sayfasını açtığında hesaba aktarılarak silinir. isinis_www_tercih_checked, www.isinis.com.tr adresinde kalmış eski bir tercih listesinin kontrol edilip taşındığını hatırlar. Bu kayıtlar e-posta, profil veya kimlik bilgisi içermez.",
        "Taslağı silmek için sekmeyi kapatman yeterlidir. Yerel kayıtları tarayıcı ayarlarından silebilirsin; bildirim yeniden görünür ve hesaba aktarılmamış tercih listesi silinir."
      ]
    },
    {
      title: "İki uygulama arasındaki geçiş",
      paragraphs: [
        "Kişisel Çalışma ve İş Takibi’ne geçişte 90 saniyelik, tek kullanımlık bir giriş bileti üretilir. Bilet çerez değildir. İçinde e-posta ve kısa ömürlü kimlik bilgisi vardır; şifre ve profil yoktur.",
        "O uygulamadaki oturum, o uygulamanın kendi saklama kuralına tabidir. İşin İş’ten çıkış, o uygulamadaki oturumu da kapatacak şekilde zincirlenir."
      ]
    },
    {
      title: "Üçüncü taraf",
      paragraphs: [
        "Sayfa yazı tipleri yerel sistem yazı tipiyle gösterilir; Google Fonts çağrılmaz.",
        "Google ile giriş seçildiğinde tarayıcı Google hesap sayfasına gider. Google’ın kendi çerezleri o sayfada uygulanır. İşin İş, Google girişinden sonra yine yalnızca kendi oturum çerezini kullanır.",
        "Google Ads dönüşüm ölçümü için Google etiketi yüklenir; bu etiket Google’ın kendi çerez ve veri işleme kurallarına tabidir.",
        "Google AdSense reklam kodu sayfalara yüklenir. AdSense, reklam göstermek ve ölçmek için Google’ın kendi çerez ve veri işleme kurallarını uygular.",
        "Google dahil üçüncü taraf sağlayıcılar, bu sitedeki veya diğer sitelerdeki önceki ziyaretlere göre reklam göstermek için çerez kullanabilir. Google’ın reklam çerezlerini kullanması, Google’ın ve iş ortaklarının bu ziyaretlere göre reklam göstermesini sağlar.",
        "Kişiselleştirilmiş reklamları https://adssettings.google.com/ adresinden kapatabilirsin. Google’ın iş ortağı sitelerinde veriyi nasıl kullandığı https://policies.google.com/technologies/partner-sites adresindedir. Bazı üçüncü taraf sağlayıcılar için https://www.aboutads.info/ adresine de bakabilirsin.",
        "Ücretli plan ödemesinde PayTR ödeme çerçevesi açılır. PayTR’nin kendi çerezleri o ödeme adımında uygulanır.",
        "İlanın kaynak sayfasına geçtiğinde o sitenin çerez politikası uygulanır."
      ]
    },
    {
      title: "Kontrol",
      paragraphs: [
        "Tarayıcı ayarlarından çerezleri ve site verilerini silebilirsin. Oturum çerezi silinince yeniden giriş gerekir. Ortak cihazda işin bitince çıkış yap."
      ]
    }
  ]
};

export const deletionDoc: LegalDoc = {
  slug: "hesap-silme",
  title: "Hesap ve Veri Silme",
  eyebrow: "Hesap silme",
  intro: "Hesabını ve İşin İş’te tutulan kişisel verilerini silebilirsin. Silme geri alınamaz.",
  sections: [
    {
      title: "Siteden silme",
      paragraphs: [
        "Giriş yaptıktan sonra Hesap sayfasını aç. Verilerini indirmek veya hesabı silmek için hesap e-postanı yazman gerekir. Şifreli hesapta ayrıca şifre istenir. Yalnız Google ile açılmış hesapta Google ile yeniden doğrulama istenir.",
        "Başarılı silmede hesap, profil, merkezi atama tercih listeleri, eşleşmeler, sorgulama kayıtları, ödeme sipariş kayıtları ve şifre sıfırlama kayıtları aktif veritabanından kaldırılır. Oturum kapanır. Fatura için kanunen saklanması gereken kayıt varsa o süre uygulanır."
      ]
    },
    {
      title: "Siteye giremiyorsan",
      paragraphs: [
        "Hesabındaki e-posta adresinden isinis@isinis.com.tr adresine “Hesap silme talebi” konusuyla yaz. Talebini açıkça belirt. Şifre veya kimlik belgesi gönderme.",
        "Talepler en geç 30 gün içinde sonuçlandırılır."
      ]
    },
    {
      title: "Silmenin sınırları",
      paragraphs: [
        "Kişisel çalışma ve iş takibi ayrı bir uygulamada tutulur. İşin İş hesabını silmek, o uygulamadaki kayıtları kendiliğinden silmeyebilir. Aynı e-posta ile oradaki verilerin silinmesini de isinis@isinis.com.tr adresinden isteyebilirsin.",
        "İletişim ve KVKK yazışmaları posta kutusunda, aydınlatma metnindeki saklama süreleri boyunca kalabilir. Güvenlik kayıtları en fazla 90 gün tutulur.",
        "Silmeden önce alınmış yedeklerde veriler en fazla 30 gün daha bulunabilir."
      ]
    }
  ]
};

export const aboutDoc: LegalDoc = {
  slug: "hakkimizda",
  title: "Hakkımızda",
  eyebrow: "İşin İş",
  intro: "İşin İş, iş arayanın profilini kamuya açık ilanlarla karşılaştıran bağımsız bir sitedir. Kamu kurumu, İŞKUR veya işveren değildir.",
  sections: [
    {
      title: "Kim işletiyor",
      paragraphs: [
        "Hizmet adı: İşin İş. Alan adı: isinis.com.tr.",
        "İşletmeci: Enes Rıza Yılmaz. Adres: Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU. E-posta: isinis@isinis.com.tr."
      ]
    },
    {
      title: "Ne yapılır",
      paragraphs: [
        "Site, kamuya açık ilan kaynaklarını okur ve yazdığın meslek, bölüm, şehir ve varsa KPSS, ehliyet, deneyim bilgileriyle karşılaştırır. Sonuç, hangi şartın uyduğunu veya kontrol gerektiğini gösterir.",
        "Başvuru İşin İş üzerinden yapılmaz. İlanın kendi sayfasını açıp oradan başvurursun. Profilin işverene veya kamu kurumuna gönderilmez. İlan karşılaştırması CV istemez. İsteğe bağlı CV analizi ayrı sekmededir; yüklenen CV saklanmaz ve işverene gönderilmez.",
        "Üyelik ücretsizdir. Ücretsiz hesapta tarama aralığı 3 saattir. İsteğe bağlı ücretli plan aylık 49,99 TL’dir; ödeme açıldığında PayTR üzerinden alınır."
      ]
    },
    {
      title: "Ne yapılmaz",
      paragraphs: [
        "İşin İş işe yerleştirme, sınav sonucu veya başvuru kabulü garantisi vermez.",
        "Profil satılmaz. İşverenlere aday listesi gönderilmez.",
        "Resmî ilan veya atama işlemi yapılmaz."
      ]
    },
    {
      title: "İletişim",
      paragraphs: [
        "Soru, ödeme, iade ve KVKK talepleri için isinis@isinis.com.tr adresine veya Bize ulaşın formuna yazabilirsin. Yazışma adresi: Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU."
      ]
    }
  ]
};

export const distanceSalesDoc: LegalDoc = {
  slug: "mesafeli-satis",
  title: "Mesafeli Satış Sözleşmesi",
  eyebrow: "Ücretli plan",
  intro: "Bu sözleşme, isinis.com.tr üzerinden alınan İşin İş ücretli planı için geçerlidir. Ücretsiz üyelik bu sözleşmenin konusu değildir. Ödeme henüz kapalıysa sözleşme, ödeme açıldığı anda uygulanır.",
  sections: [
    {
      title: "1. Satıcı",
      paragraphs: [
        "Satıcı: Enes Rıza Yılmaz. Adres: Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt. Altınordu/ORDU. E-posta: isinis@isinis.com.tr. Site: https://isinis.com.tr."
      ]
    },
    {
      title: "2. Alıcı",
      paragraphs: [
        "Alıcı, İşin İş hesabıyla giriş yapıp ücretli planı satın alan kişidir. Ödeme sırasında ad soyad, telefon, fatura adresi ve hesap e-postası alınır."
      ]
    },
    {
      title: "3. Hizmet ve bedel",
      paragraphs: [
        "Hizmet, dijital ücretli plandır. Onaylanan ödeme 30 gün açar. Bu sürede 3 saatlik tarama beklemesi kalkar.",
        "Bedel aylık 49,99 TL’dir. Vergi dahil gösterilir. Kartla ödeme PayTR ödeme sayfasında alınır. Kart numarası İşin İş sunucusuna yazılmaz.",
        "Fiziki ürün gönderilmez. Kargo yoktur. Plan, PayTR bildirimi geldikten sonra hesapta açılır."
      ]
    },
    {
      title: "4. Ödeme ve ifa",
      paragraphs: [
        "Alıcı, ödeme formunu göndermeden önce bu sözleşmeyi, teslimat ve iade şartlarını ve kullanım koşullarını okur.",
        "Ödeme başarılı sayılıp plan açılınca hizmet ifasına başlanmış olur. Alıcı, dijital hizmetin hemen başlamasını ödeme adımında ayrıca onaylar.",
        "PayTR bildirimi gelmeden plan açılmaz. Tutar çekildiği halde plan açılmazsa alıcı isinis@isinis.com.tr adresine yazar; kayıt kontrol edilir, hizmet açılır veya bedel iade edilir."
      ]
    },
    {
      title: "5. Cayma ve iade",
      paragraphs: [
        "Cayma ve iade koşulları Teslimat ve İade sayfasındadır. Tüketici mevzuatından doğan haklar saklıdır.",
        "Dönem bitince kendiliğinden yeni tahsilat yapılmaz. Devam etmek için yeniden ödeme gerekir."
      ]
    },
    {
      title: "6. Uyuşmazlık",
      paragraphs: [
        "Şikâyet ve talepler isinis@isinis.com.tr adresine yazılır. Tüketici, yerleşim yerindeki veya işlemin yapıldığı yerdeki Tüketici Hakem Heyetine veya Tüketici Mahkemesine başvurabilir."
      ]
    }
  ]
};

export const deliveryRefundDoc: LegalDoc = {
  slug: "teslimat-iade",
  title: "Teslimat ve İade Şartları",
  eyebrow: "Ücretli plan",
  intro: "İşin İş ücretli planı dijital hizmettir. Kargo, kurye veya fiziki teslimat yoktur.",
  sections: [
    {
      title: "Teslimat",
      paragraphs: [
        "Ödeme PayTR tarafından onaylanıp bildirim İşin İş’e ulaşınca ücretli plan hesapta açılır. Bu işlem genellikle birkaç dakika içinde olur.",
        "Plan açılınca Hesap sayfasında dönem sonu görünür. Tarama beklemesi bu dönem boyunca kalkar.",
        "Bildirim gecikirse Hesap sayfasını yenile. Tutar çekildiği halde plan açılmadıysa hesap e-postandan isinis@isinis.com.tr adresine yaz."
      ]
    },
    {
      title: "İptal",
      paragraphs: [
        "Açık dönemi Hesap sayfasından dönem sonunda kapatabilirsin. Kapatınca mevcut 30 gün devam eder; dönem bitince ücretsiz hesaba dönülür.",
        "Dönem bitince otomatik yenileme ve yeni kart çekimi yoktur."
      ]
    },
    {
      title: "Cayma hakkı",
      paragraphs: [
        "Mesafeli sözleşmede cayma süresi kural olarak 14 gündür. Ücretli plan, alıcının onayıyla ödeme sonrası hemen açılan dijital hizmettir.",
        "Plan hiç açılmadıysa veya yanlış tutar çekildiyse bedel iade edilir.",
        "Plan açıldıktan ve ücretli özellikler kullanılmaya başlandıktan sonra, kullanılan dönemin bedeli için cayma talebi tüketici mevzuatındaki dijital hizmet kurallarına göre incelenir. Kullanılmayan süre için zorunlu bir iade vaadi verilmez; kanunun zorunlu tuttuğu haller saklıdır.",
        "Cayma veya iade talebini hesap e-postandan isinis@isinis.com.tr adresine yaz. Sipariş zamanını ve hesap e-postasını belirt. Kart numarası veya CVV gönderme."
      ]
    },
    {
      title: "İade yöntemi",
      paragraphs: [
        "Kabul edilen iade, ödemenin alındığı karta PayTR üzerinden yapılır. İade süresi bankaya göre değişebilir.",
        "Ücretsiz üyelik için ücret alınmaz; ücretsiz hesapta iade konusu oluşmaz."
      ]
    }
  ]
};

export const legalDocs = [aboutDoc, kvkkDoc, privacyDoc, termsDoc, distanceSalesDoc, deliveryRefundDoc, cookieDoc, deletionDoc];
