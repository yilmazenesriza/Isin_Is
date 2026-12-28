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
    intro: "İş ararken ilk iş çoğu sitede özgeçmiş yüklemektir. İşin İş’te önce mesleğini ve şartlarını yazarsın. Uygulama kamu ve özel kaynaklardaki ilanları bu profille karşılaştırır.",
    sections: [
      {
        heading: "Profil için hangi bilgiler yeter",
        paragraphs: [
          "Meslek, bölüm ve şehir temel karşılaştırmayı başlatır. KPSS puanı, ehliyet sınıfı ve deneyim yılı varsa eklersin. Bu alanlar ilan metnindeki şartlarla yan yana okunur.",
          "Profilini üye olmadan da kaydedebilir, bir kez sorgulayabilirsin. Sonuçları hesapta tutmak ve yeniden taramak için üyelik gerekir. Üyelik ücretsizdir."
        ]
      },
      {
        heading: "CV neden istenmez",
        paragraphs: [
          "İşin İş senden özgeçmiş dosyası istemez. Karşılaştırma, yazdığın meslek, bölüm, şehir ve isteğe bağlı şartlar üzerinden yapılır. Başvuru belgelerini ilanın kendi sayfasında, kaynağın istediği biçimde verirsin."
        ]
      },
      {
        heading: "Eşleşmeden sonra ne yaparsın",
        paragraphs: [
          "Her ilanda neden uyduğunu veya neden kontrol gerektiğini okursun. Eşleşme bir işe alım kararı değildir. Beğendiğin ilanın kendi sayfasını açar, şartları orada bir kez daha kontrol eder, başvuruyu kaynak sitede yaparsın."
        ]
      }
    ]
  },
  {
    slug: "kamu-ve-ozel-is-ilanlarini-karsilastirmak",
    title: "Kamu ve özel iş ilanlarını şehir ve bölüme göre karşılaştırmak",
    seoTitle: "Kamu ve Özel İlanları Karşılaştır",
    description: "Kamu ve özel kaynaklardaki ilanları şehir ve bölüme göre nasıl ayıracağını, başvurudan önce neye bakacağını anlatır.",
    intro: "Aynı gün hem kamu duyurusu hem özel sektör ilanı çıkabilir. Şehir ve bölüm yazılmadan liste uzar; asıl iş, senin şartına uyanları ayırmaktır.",
    sections: [
      {
        heading: "Hangi kaynaklar okunur",
        paragraphs: [
          "İşin İş Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler, TÜBİTAK Kariyer, LinkedIn ve Kariyer.net üzerindeki ilanları okur. Site bu kurumların kendisi değildir.",
          "Kamu ilanında çoğu zaman bölüm, öğrenim düzeyi, KPSS puan türü ve şehir yazar. Özel sektör ilanında meslek adı, deneyim ve çalışma düzeni daha sık geçer. Profilindeki alanlar bu iki dili aynı karşılaştırmada tutar."
        ]
      },
      {
        heading: "Şehir ve bölüm neden birlikte yazılır",
        paragraphs: [
          "Yalnız meslek yazmak, başka şehirdeki veya başka bölümdeki ilanları da öne çıkarabilir. Şehir ve bölüm birlikte yazılınca liste senin bakacağın duyurulara iner.",
          "Birden fazla şehir düşünebilirsin. Yine de her ilanda çalışma yerini kaynak sayfada kontrol et. İlan metnindeki şehir ile işyerinin fiilen bulunduğu yer bazen ayrı yazılır."
        ]
      },
      {
        heading: "Başvuru yeri değişmez",
        paragraphs: [
          "İşin İş başvuruyu senin yerine göndermez. Kamu ilanında başvuru çoğu zaman kurumun veya Kariyer Kapısı’nın sayfasındadır. Özel ilanda başvuru Kariyer.net, LinkedIn veya işverenin kendi sayfasındadır. Önce şartı oku, sonra kaynağa git."
        ]
      }
    ]
  },
  {
    slug: "kpss-ehliyet-deneyim-ilan-sarti",
    title: "KPSS, ehliyet ve deneyim: ilan şartını başvurmadan önce oku",
    seoTitle: "İlan Şartını Önce Oku | İşin İş",
    description: "KPSS, ehliyet ve deneyim şartını ilan metninden okuyup profilinle nasıl karşılaştıracağını adım adım anlatır.",
    intro: "Bir ilan başlığı uyuyor gibi durabilir. Asıl eleme çoğu zaman puan türü, ehliyet sınıfı veya istenen deneyim yılında olur. Başvurmadan önce bu üç satırı okumak zaman kazandırır.",
    sections: [
      {
        heading: "KPSS satırında neye bakılır",
        paragraphs: [
          "Kamu ilanında puan türü, taban puan ve öğrenim düzeyi ayrı yazılabilir. Profiline ilgili KPSS puanını yazarsan karşılaştırma bu satırı da okur. Puanın yoksa alanı boş bırakırsın; ilan yine listelenebilir, kontrol notu düşer."
        ]
      },
      {
        heading: "Ehliyet sınıfı ilanda nasıl geçer",
        paragraphs: [
          "Şoför, kurye, saha veya bazı teknik işlerde B, C, CE gibi sınıflar açıkça yazılır. Profilindeki ehliyet sınıfı bu şartla karşılaştırılır. İlanda “aktif araç kullanmak” yazıp sınıf yazılmadıysa kaynak sayfayı açıp metnin tamamını oku."
        ]
      },
      {
        heading: "Deneyim yılı ve işin kendisi",
        paragraphs: [
          "Bazı ilanlar yıl ister, bazıları yalnızca benzer iş deneyimi ister. Deneyim yılını ve kısa bir özeti yazmak, eşleşmenin neden uyduğunu veya neden kontrol gerektiğini görmeni sağlar.",
          "İşin İş resmî bir kurum değildir. Karşılaştırma, ilan metninden okunan şartlara göredir. Son kontrol her zaman ilanın kendi sayfasındadır."
        ]
      }
    ]
  },
  {
    slug: "part-time-uzaktan-is-ilan-metni",
    title: "Part time ve uzaktan iş ararken ilan metninde nelere bakmalısın",
    seoTitle: "Part Time ve Uzaktan İş İlanları",
    description: "Part time ve uzaktan iş ararken ilan metnindeki çalışma düzeni, şehir ve saat şartlarını nasıl okuyacağını anlatır.",
    intro: "Yarı zamanlı veya uzaktan yazan her ilan aynı düzeni anlatmaz. Saat, gün, şehir ve işin ofiste mi evde mi yapılacağı çoğu zaman gövde metninde durur.",
    sections: [
      {
        heading: "Çalışma düzenini başlıktan değil metinden oku",
        paragraphs: [
          "Başlıkta “part time” geçip metinde tam gün vardiya istenebilir. Uzaktan yazıp belirli gün ofis istenebilir. İlanda geçen kelimeleri profiline eklersen, örneğin “Yarı zamanlı” veya “Uzaktan”, tarama bu kelimeleri de dikkate alır."
        ]
      },
      {
        heading: "Şehir şartı uzaktan işte de durabilir",
        paragraphs: [
          "Uzaktan ilan yine de belirli bir şehir, vergi kaydı veya toplantı günü isteyebilir. Şehrini profile yaz, sonra ilanın kendi sayfasında yer ve saat satırını kontrol et."
        ]
      },
      {
        heading: "Ücret veya paket isteyen ilanlara dikkat",
        paragraphs: [
          "Senden üyelik bedeli, eğitim paketi veya ürün almanı isteyen duyurular iş ilanı gibi görünebilir. İşin İş eşleşmesi bu tür bir teklifi işe yerleştirme kararı saymaz. Şüphede ilanın kaynağını ve işverenin kendi sayfasını aç."
        ]
      }
    ]
  },
  {
    slug: "ayni-is-ilani-birden-fazla-sitede",
    title: "Aynı iş ilanı neden birden fazla sitede çıkar, nasıl ayıklanır",
    seoTitle: "Aynı İş İlanını Tek Listede Gör",
    description: "Aynı iş ilanı birden fazla sitede çıkınca nasıl ayıklanacağını ve başvuruyu kaynağın sayfasından nasıl yapacağını anlatır.",
    intro: "Aynı pozisyon hem Kariyer.net’te hem LinkedIn’de, kamu tarafında hem kurum sayfasında hem ilan sitesinde durabilir. Ayrı ayrı bakınca aynı ilanı birkaç kez okursun.",
    sections: [
      {
        heading: "Tekrarlayan ilan neden yorar",
        paragraphs: [
          "Aynı başlık, aynı şehir ve aynı işveren farklı sitelerde kopyalanınca liste şişer. Hangi kaydın güncel olduğu, son başvuru tarihinin geçip geçmediği karışır."
        ]
      },
      {
        heading: "İşin İş aynı ilanı bir kez gösterir",
        paragraphs: [
          "Tarama birden fazla kaynağı okur. Aynı ilan eşleşenler listesinde bir kez durur. Kaynak bağlantıları ilanın üzerinde durur; başvuruyu hangi siteden yapacağını oradan seçersin."
        ]
      },
      {
        heading: "Son kontrol kaynak sayfada yapılır",
        paragraphs: [
          "Listede gördüğün özet, ilan metninden okunan şartlardır. Son başvuru tarihi, belge listesi ve başvuru formu kaynak sitede yer alır. Beğendiğin ilanı kişisel çalışma ve iş takibine ekleyebilirsin. Aynı hesap orada da geçerlidir."
        ]
      }
    ]
  }
];

export function blogPostBySlug(slug: string | undefined): BlogPost | undefined {
  return blogPosts.find((post) => post.slug === slug);
}
