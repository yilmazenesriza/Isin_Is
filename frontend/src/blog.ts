export type BlogSection = {
  heading: string;
  paragraphs: string[];
};

export type BlogPost = {
  slug: string;
  title: string;
  seoTitle: string;
  description: string;
  intro: string;
  sections: BlogSection[];
};

export const blogPosts: BlogPost[] = [
  {
    slug: "cv-yuklemeden-meslegine-uygun-is-ilanlari",
    title: "CV yüklemeden mesleğine uygun iş ilanlarını nasıl bulursun",
    seoTitle: "CV Yüklemeden İş İlanı Bul | İşin İş",
    description: "Meslek, bölüm ve şehirle ilanları karşılaştır. CV yüklemeden profil yaz, başvuruyu kaynağın sayfasından yap.",
    intro: "İş ararken ilk iş çoğu sitede özgeçmiş yüklemektir. İşin İş’te önce mesleğini ve şartlarını yazarsın. Uygulama kamu ve özel kaynaklardaki ilanları bu profille karşılaştırır. Başvuru belgesi, ilanın kendi sayfasında istenir.",
    sections: [
      {
        heading: "Profil için hangi bilgiler yeter",
        paragraphs: [
          "Meslek, şehir ve çalışma düzeni ilk taramayı başlatır. Bölüm, KPSS puanı, ehliyet sınıfı ve deneyim yılı varsa sonra eklersin. Bu alanlar ilan metnindeki şartlarla yan yana okunur.",
          "Mesleği ilanda geçen unvana yakın yaz. “Hemşire”, “muhasebe”, “şoför” gibi net bir ad, uzun bir cümleden daha iyi eşleşir. Birden fazla iş düşünüyorsan meslek alanına birden fazla unvan ekleyebilirsin.",
          "Profilini üye olmadan da kaydedebilir, bir kez sorgulayabilirsin. Sonuçları hesapta tutmak ve yeniden taramak için üyelik gerekir. Üyelik ücretsizdir."
        ]
      },
      {
        heading: "CV neden istenmez",
        paragraphs: [
          "İşin İş senden özgeçmiş dosyası istemez. Karşılaştırma, yazdığın meslek, bölüm, şehir ve isteğe bağlı şartlar üzerinden yapılır. Dosya yüklemek, o dosyadaki her cümlenin ilan şartıyla okunduğu anlamına gelmez; çoğu sitede dosya yalnızca başvuru anında istenir.",
          "Başvuru belgelerini ilanın kendi sayfasında, kaynağın istediği biçimde verirsin. Kamu ilanı çoğu zaman belirli bir form veya Kariyer Kapısı kaydı ister. Özel ilan özgeçmiş, portföy veya kısa bir form isteyebilir. Bu belgeler İşin İş’e gelmez."
        ]
      },
      {
        heading: "Eşleşmeden sonra ne yaparsın",
        paragraphs: [
          "Her ilanda neden uyduğunu veya neden kontrol gerektiğini okursun. “Uygun” yazması, işverenin seni seçeceği anlamına gelmez. “Kontrol gerekli” yazması da ilanı elemek için tek başına yeterli değildir; kaynak metinde eksik kalan satırı gösterir.",
          "Beğendiğin ilanın kendi sayfasını açar, şartları orada bir kez daha kontrol eder, başvuruyu kaynak sitede yaparsın. Son başvuru tarihi, belge listesi ve başvuru adresi kaynak sayfada durur.",
          "Listeyi kaybetmemek için üye olabilirsin. Aynı hesap, beğendiğin ilanı kişisel çalışma ve iş takibine eklemene de yarar."
        ]
      }
    ]
  },
  {
    slug: "kamu-ve-ozel-is-ilanlarini-karsilastirmak",
    title: "Kamu ve özel iş ilanlarını şehir ve bölüme göre karşılaştırmak",
    seoTitle: "Kamu ve Özel İş İlanlarını Karşılaştır | İşin İş",
    description: "Kamu ve özel kaynaklardaki ilanları şehir ve bölüme göre nasıl ayıracağını, başvurudan önce neye bakacağını anlatır.",
    intro: "Aynı gün hem kamu duyurusu hem özel sektör ilanı çıkabilir. Şehir ve bölüm yazılmadan liste uzar; asıl iş, senin şartına uyanları ayırmaktır. İki tarafın dili de farklıdır.",
    sections: [
      {
        heading: "Hangi kaynaklar okunur",
        paragraphs: [
          "İşin İş Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler, TÜBİTAK Kariyer, LinkedIn ve Kariyer.net üzerindeki ilanları okur. Site bu kurumların veya şirketlerin kendisi değildir.",
          "Kamu ilanında çoğu zaman bölüm, öğrenim düzeyi, KPSS puan türü ve şehir yazar. Özel sektör ilanında meslek adı, deneyim ve çalışma düzeni daha sık geçer. Profilindeki alanlar bu iki dili aynı karşılaştırmada tutar."
        ]
      },
      {
        heading: "Şehir ve bölüm neden birlikte yazılır",
        paragraphs: [
          "Yalnız meslek yazmak, başka şehirdeki veya başka bölümdeki ilanları da öne çıkarabilir. Şehir ve bölüm birlikte yazılınca liste senin bakacağın duyurulara iner.",
          "Birden fazla şehir düşünebilirsin. Yine de her ilanda çalışma yerini kaynak sayfada kontrol et. İlan metnindeki şehir ile işyerinin fiilen bulunduğu yer bazen ayrı yazılır.",
          "Bölüm adını diplomanın üzerindeki ifadeye yakın tut. “İşletme” ile “işletme yönetimi” aynı ilanda kabul edilebilir; “hemşirelik” ile “sağlık yönetimi” çoğu kamu ilanında ayrıdır. Emin değilsen kaynak metindeki bölüm listesini aç."
        ]
      },
      {
        heading: "Başvuru yeri değişmez",
        paragraphs: [
          "İşin İş başvuruyu senin yerine göndermez. Kamu ilanında başvuru çoğu zaman kurumun veya Kariyer Kapısı’nın sayfasındadır. Özel ilanda başvuru Kariyer.net, LinkedIn veya işverenin kendi sayfasındadır.",
          "Önce şartı oku, sonra kaynağa git. Aynı ilan birden fazla yerde duruyorsa son başvuru tarihi ve belge listesi için kurumun veya işverenin kendi sayfasını esas al."
        ]
      }
    ]
  },
  {
    slug: "kpss-ehliyet-deneyim-ilan-sarti",
    title: "KPSS, ehliyet ve deneyim: ilan şartını başvurmadan önce oku",
    seoTitle: "KPSS, Ehliyet ve Deneyim Şartı | İşin İş",
    description: "KPSS, ehliyet ve deneyim şartını ilan metninden okuyup profilinle nasıl karşılaştıracağını adım adım anlatır.",
    intro: "Bir ilan başlığı uyuyor gibi durabilir. Asıl eleme çoğu zaman puan türü, ehliyet sınıfı veya istenen deneyim yılında olur. Başvurmadan önce bu üç satırı okumak zaman kazandırır.",
    sections: [
      {
        heading: "KPSS satırında neye bakılır",
        paragraphs: [
          "Kamu ilanında puan türü, taban puan ve öğrenim düzeyi ayrı yazılabilir. Lisans, önlisans ve ortaöğretim puanları birbirinin yerine geçmez. Profiline ilgili KPSS puanını yazarsan karşılaştırma bu satırı da okur.",
          "Puanın yoksa alanı boş bırakırsın. İlan yine listelenebilir; kontrol notu düşer. Bu not, başvurunun reddedildiği anlamına gelmez. Kaynak sayfada puan türünün zorunlu olup olmadığını kendin görürsün.",
          "Bazı ilanlar KPSS istemez, bazıları belirli bir puan türü ve taban puan ister. Başlıktaki “personel alımı” ifadesi tek başına puan şartını anlatmaz."
        ]
      },
      {
        heading: "Ehliyet sınıfı ilanda nasıl geçer",
        paragraphs: [
          "Şoför, kurye, saha veya bazı teknik işlerde B, C, CE gibi sınıflar açıkça yazılır. Profilindeki ehliyet sınıfı bu şartla karşılaştırılır.",
          "İlanda “aktif araç kullanmak” yazıp sınıf yazılmadıysa kaynak sayfayı açıp metnin tamamını oku. SRC, psikoteknik veya belirli bir yıl tecrübe ayrıca istenebilir. Bu belgeler profil alanının dışında kalırsa kontrol notu çıkar.",
          "Ehliyetin yoksa alanı boş bırak. Şartı olmayan ilanlar yine görünebilir. Şartı olan ilanda kaynak metindeki sınıfı esas al."
        ]
      },
      {
        heading: "Deneyim yılı ve işin kendisi",
        paragraphs: [
          "Bazı ilanlar yıl ister, bazıları yalnızca benzer iş deneyimi ister. “En az 2 yıl” ile “tercihen deneyimli” aynı şart değildir. İlki çoğu zaman eleme, ikincisi tercih sebebidir.",
          "Deneyim yılını ve kısa bir özeti yazmak, eşleşmenin neden uyduğunu veya neden kontrol gerektiğini görmeni sağlar. Özeti işverenlere gönderilmez; yalnızca karşılaştırmada kullanılır.",
          "İşin İş resmî bir kurum değildir. Karşılaştırma, ilan metninden okunan şartlara göredir. Son kontrol her zaman ilanın kendi sayfasındadır."
        ]
      }
    ]
  },
  {
    slug: "part-time-uzaktan-is-ilan-metni",
    title: "Part time ve uzaktan iş ararken ilan metninde nelere bakmalısın",
    seoTitle: "Part Time ve Uzaktan İş İlanları | İşin İş",
    description: "Part time ve uzaktan iş ararken ilan metnindeki çalışma düzeni, şehir ve saat şartlarını nasıl okuyacağını anlatır.",
    intro: "Yarı zamanlı veya uzaktan yazan her ilan aynı düzeni anlatmaz. Saat, gün, şehir ve işin ofiste mi evde mi yapılacağı çoğu zaman gövde metninde durur.",
    sections: [
      {
        heading: "Çalışma düzenini başlıktan değil metinden oku",
        paragraphs: [
          "Başlıkta “part time” geçip metinde tam gün vardiya istenebilir. Uzaktan yazıp belirli gün ofis istenebilir. İlk taramada çalışma düzenini iş yerinde, uzaktan veya hibrit olarak seçersin; asıl ayrım kaynak metindedir.",
          "Hafta sonu, vardiya ve öğrenci işi ayrı şeylerdir. Hafta sonu işi tam gün olabilir. Öğrenciye uygun yazan ilan yine de belirli bir bölüm veya devam zorunluluğu isteyebilir.",
          "İlanda geçen kelimeleri profiline eklersen, örneğin “Yarı zamanlı” veya “Uzaktan”, tarama bu kelimeleri de dikkate alır."
        ]
      },
      {
        heading: "Şehir şartı uzaktan işte de durabilir",
        paragraphs: [
          "Uzaktan ilan yine de belirli bir şehir, vergi kaydı veya toplantı günü isteyebilir. Şehrini profile yaz, sonra ilanın kendi sayfasında yer ve saat satırını kontrol et.",
          "“Türkiye’nin her yerinden” yazan ilan, sözleşmenin belirli bir ilde kurulmasını isteyebilir. Bu satır başlıkta durmaz. Kaynak sayfadaki yer, saat ve ekipman şartını oku."
        ]
      },
      {
        heading: "Ücret veya paket isteyen ilanlara dikkat",
        paragraphs: [
          "Senden üyelik bedeli, eğitim paketi veya ürün almanı isteyen duyurular iş ilanı gibi görünebilir. Gerçek bir işveren çoğu zaman önce işi ve ücreti yazar; senden peşin ödeme istemez.",
          "İşin İş eşleşmesi bu tür bir teklifi işe yerleştirme kararı saymaz. Şüphede ilanın kaynağını ve işverenin kendi sayfasını aç. Kaynak belirsizse başvurma."
        ]
      }
    ]
  },
  {
    slug: "ayni-is-ilani-birden-fazla-sitede",
    title: "Aynı iş ilanı neden birden fazla sitede çıkar, nasıl ayıklanır",
    seoTitle: "Aynı İş İlanını Tek Listede Gör | İşin İş",
    description: "Aynı iş ilanı birden fazla sitede çıkınca nasıl ayıklanacağını ve başvuruyu kaynağın sayfasından nasıl yapacağını anlatır.",
    intro: "Aynı pozisyon hem Kariyer.net’te hem LinkedIn’de, kamu tarafında hem kurum sayfasında hem ilan sitesinde durabilir. Ayrı ayrı bakınca aynı ilanı birkaç kez okursun.",
    sections: [
      {
        heading: "Tekrarlayan ilan neden yorar",
        paragraphs: [
          "Aynı başlık, aynı şehir ve aynı işveren farklı sitelerde kopyalanınca liste şişer. Hangi kaydın güncel olduğu, son başvuru tarihinin geçip geçmediği karışır.",
          "Bir sitedeki kopya eski tarihli olabilir. Kurum sayfasındaki metin güncellenmiş, ilan sitesindeki özet eski kalmış olabilir. Bu yüzden tek bir kopyaya bakıp başvurmak risklidir."
        ]
      },
      {
        heading: "İşin İş aynı ilanı bir kez gösterir",
        paragraphs: [
          "Tarama birden fazla kaynağı okur. Aynı ilan eşleşenler listesinde bir kez durur. Kaynak bağlantıları ilanın üzerinde durur; başvuruyu hangi siteden yapacağını oradan seçersin.",
          "Bu birleştirme, ilan metninin tamamını İşin İş’te yeniden yayımlamak değildir. Listede başlık, kurum, şehir ve eşleşme gerekçesi durur. Tam metin kaynak sayfadadır."
        ]
      },
      {
        heading: "Son kontrol kaynak sayfada yapılır",
        paragraphs: [
          "Listede gördüğün özet, ilan metninden okunan şartlardır. Son başvuru tarihi, belge listesi ve başvuru formu kaynak sitede yer alır.",
          "Beğendiğin ilanı kişisel çalışma ve iş takibine ekleyebilirsin. Aynı hesap orada da geçerlidir. Takibe eklemek başvuru yapıldığı anlamına gelmez; süreci kendin takip edersin."
        ]
      }
    ]
  },
  {
    slug: "son-basvuru-tarihi-ve-belge-listesi",
    title: "Son başvuru tarihini ve belge listesini nasıl kontrol edersin",
    seoTitle: "Son Başvuru ve Belge Listesi | İşin İş",
    description: "Son başvuru tarihini, istenen belgeleri ve başvuru adresini kaynak sayfada nasıl kontrol edeceğini anlatır.",
    intro: "Eşleşen bir ilan görmek, başvurunun açık olduğu anlamına gelmez. Tarih geçmiş olabilir, belge listesi eksik kalabilir veya başvuru adresi değişmiş olabilir. Bu üç satırı kaynak sayfada okumadan formu doldurma.",
    sections: [
      {
        heading: "Tarihi listedeki özete bırakma",
        paragraphs: [
          "İşin İş yayın ve son başvuru tarihini ilan kaydından gösterir. Yine de kurum veya işveren tarihi güncellemiş olabilir. Başvurudan hemen önce kaynak sayfadaki tarihi bir kez daha oku.",
          "Tarih “mesai bitimine kadar” diye yazıyorsa saat de önemlidir. Gece yarısı ile kurumun mesai saati aynı şey değildir. Resmî duyuruda saat varsa onu esas al."
        ]
      },
      {
        heading: "Belge listesi başlıktan uzun olur",
        paragraphs: [
          "Diploma, kimlik, fotoğraf, adli sicil, sağlık raporu, sertifika veya KPSS sonuç belgesi ayrı satırlarda istenebilir. Profil karşılaştırması bu belgelerin hepsini doğrulamaz.",
          "Eksik belgeyle yapılan başvuru çoğu zaman değerlendirmeye alınmaz. Listeyi kaynaktan okuyup elindeki belgelerle yan yana koy. Eksikse ilanın istediği kuruma veya sisteme göre tamamla."
        ]
      },
      {
        heading: "Başvuru adresini ilanın kendi sayfasından al",
        paragraphs: [
          "Kamu ilanında başvuru Kariyer Kapısı, kurumun başvuru sistemi veya yazılı evrak olabilir. Özel ilanda form, e-posta veya işverenin kendi sitesi olabilir.",
          "İşin İş bu adrese senin yerine belge göndermez. Kaynak bağlantısını aç, adresin ilanla aynı kuruma ait olduğunu kontrol et, sonra başvur."
        ]
      }
    ]
  },
  {
    slug: "kamu-ilaninda-ogrenim-ve-bolum",
    title: "Kamu ilanında öğrenim düzeyi ve bölüm şartını nasıl okursun",
    seoTitle: "Kamu İlanında Bölüm Şartı | İşin İş",
    description: "Kamu ilanındaki öğrenim düzeyi, bölüm listesi ve denklik şartını başvurmadan önce nasıl okuyacağını anlatır.",
    intro: "Kamu ilanında “üniversite mezunu” yazması her bölümü kapsamaz. Öğrenim düzeyi, bölüm adı ve bazen denklik ayrı satırlardır. Bu satırları atlamak, uygun görünen bir ilana boşuna başvurmaya yol açar.",
    sections: [
      {
        heading: "Öğrenim düzeyi ile bölüm aynı şart değildir",
        paragraphs: [
          "Lise, önlisans, lisans ve yüksek lisans ayrı düzeylerdir. Bir kadro lisans isterken diğeri önlisans isteyebilir. Diplomanın düzeyi ilandaki düzeyle örtüşmelidir.",
          "Düzey uyup bölüm uymayabilir. “Lisans” yazıp altında yalnızca belirli fakülte veya bölümler sayılmışsa liste dışındaki diploma çoğu zaman kabul edilmez."
        ]
      },
      {
        heading: "Bölüm listesini satır satır oku",
        paragraphs: [
          "Bazı ilanlar “ve benzeri bölümler” der. Bu ifade her zaman geniş yorumlanmaz. Kurum, hangi bölümleri benzer saydığını ayrıca yazmış olabilir.",
          "Profiline bölümünü yazdığında İşin İş bu satırı ilan metniyle karşılaştırır. Yine de kaynak listedeki tam adı oku. Diplomanın üzerindeki ifade ile ilandaki ifade birebir aynı olmayabilir; şüphede kurumun açıklamasına bak."
        ]
      },
      {
        heading: "Denklik ve belge ayrıca istenebilir",
        paragraphs: [
          "Yurt dışında alınan diploma için denklik belgesi istenebilir. Bazı kadrolar pedagojik formasyon, sertifika veya belirli bir ders saati de ister.",
          "Bu belgeler profil karşılaştırmasının dışında kalabilir. Kaynak sayfadaki “aranan şartlar” ve “istenen belgeler” başlıklarını ikisini de oku."
        ]
      }
    ]
  },
  {
    slug: "sahte-is-ilani-nasil-ayirt-edilir",
    title: "Sahte iş ilanını ve ücret isteyen duyuruyu nasıl ayırırsın",
    seoTitle: "Sahte İş İlanını Ayırt Et | İşin İş",
    description: "Peşin ücret, belirsiz işveren ve acele başvuru isteyen duyuruları gerçek iş ilanından nasıl ayıracağını anlatır.",
    intro: "Her açık pozisyon gerçek bir işe alım değildir. Bazı duyurular eğitim paketi, ürün veya “kayıt ücreti” satmak için iş ilanı gibi yazılır. Eşleşme listesi bu riski tek başına ortadan kaldırmaz.",
    sections: [
      {
        heading: "Peşin ödeme isteyen duyuruya dikkat",
        paragraphs: [
          "Gerçek bir işveren, işe başlamadan senden üyelik bedeli, sertifika paketi veya ürün almanı istemez. “Önce şu ödemeyi yap, sonra iş başlasın” cümlesi iş ilanı değil satış metnidir.",
          "İşin İş bu tür bir metni işe yerleştirme kararı saymaz. Kaynak sayfada ücret, paket veya yatırım isteniyorsa başvurmadan dur."
        ]
      },
      {
        heading: "İşveren ve kaynak belli olmalı",
        paragraphs: [
          "Kurum adı, şehir ve başvuru adresi okunabilmelidir. Yalnız bir mesajlaşma uygulaması veya belirsiz bir form varsa ilanı kaynakta aç.",
          "Kamu ilanında kurum ve duyuru adresi bellidir. Özel ilanda şirket adı ve ilanın yayımlandığı sitenin kendi sayfası bellidir. İkisi de yoksa o kaydı başvuru için kullanma."
        ]
      },
      {
        heading: "Acele ve garanti dili güven vermez",
        paragraphs: [
          "“Bugün başvur, yarın işe başla” veya “kesin iş” vaadi, şartları okumadan karar verdirmek için kullanılır. İşin İş de işe alınma garantisi vermez.",
          "Şartı oku, kaynağı aç, işverenin kendi sayfasını kontrol et. Şüphe kalırsa isinis@isinis.com.tr adresine yazabilirsin; bu yazışma başvurunun yerine geçmez."
        ]
      }
    ]
  }
];

export function blogPostBySlug(slug: string | undefined): BlogPost | undefined {
  return blogPosts.find((post) => post.slug === slug);
}
