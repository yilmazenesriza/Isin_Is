export type GuideSection = {
  heading: string;
  paragraphs: string[];
};

export type GuideFaq = {
  question: string;
  answer: string;
};

export type GuidePageData = {
  slug: string;
  path: string;
  eyebrow: string;
  title: string;
  seoTitle: string;
  description: string;
  intro: string;
  sections: GuideSection[];
  faqs: GuideFaq[];
  related: { to: string; label: string }[];
};

export const HOME_FAQS: GuideFaq[] = [
  {
    question: "İşin İş nedir?",
    answer: "İşin İş, meslek, şehir ve çalışma düzenine göre kamu ve özel iş ilanlarını profilinle karşılaştıran bağımsız bir sitedir. Resmî kurum, İŞKUR veya işveren değildir."
  },
  {
    question: "İş ilanlarına bakmak ücretli mi?",
    answer: "Hayır. Kayıt olmadan bir kez tarayabilirsin. Sonuçları hesapta tutmak için üyelik gerekir. Üyelik ücretsizdir, CV istenmez."
  },
  {
    question: "Hangi kaynaklardaki ilanlar taranır?",
    answer: "Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler, TÜBİTAK Kariyer, LinkedIn ve Kariyer.net üzerindeki açık ilanlar okunur."
  },
  {
    question: "Başvuruyu İşin İş üzerinden mi yaparım?",
    answer: "Hayır. Eşleşmeden sonra ilanın kendi sayfasını açar, şartları orada kontrol eder, başvuruyu kaynak sitede yaparsın."
  }
];

export const guidePages: GuidePageData[] = [
  {
    slug: "is-ilanlari",
    path: "/is-ilanlari",
    eyebrow: "İş ilanları",
    title: "Meslek ve şehre göre iş ilanları",
    seoTitle: "İş İlanları: Meslek ve Şehre Göre Ara | İşin İş",
    description: "Kamu ve özel iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. Kayıt olmadan bir kez tarayabilirsin. Üyelik ücretsiz, CV istenmez.",
    intro: "İş ilanı ararken liste çoğu sitede uzar. İşin İş önce mesleğini, şehrini ve çalışma düzenini sorar. Kamu ve özel kaynaklardaki açık pozisyonlar bu üç bilgiyle karşılaştırılır. Başvuru, ilanın kendi sayfasında yapılır.",
    sections: [
      {
        heading: "İş ilanı aramaya nereden başlanır",
        paragraphs: [
          "İlk tarama için meslek, şehir ve çalışma düzeni yeter. Hemşire, öğretmen, şoför, memur, muhasebe veya yazılım gibi net bir unvan, uzun bir cümleden daha iyi eşleşir.",
          "KPSS puanı, ehliyet sınıfı, bölüm ve deneyim yılı ilanda geçiyorsa sonra eklenir. Bu alanlar boş kalsa da tarama başlar; şart görülen ilanda kontrol notu düşer.",
          "Kayıt olmadan bir kez sorgulayabilirsin. Sonuçları hesapta tutmak ve yeniden taramak için ücretsiz üyelik gerekir."
        ]
      },
      {
        heading: "Kamu ve özel ilanlar aynı listede nasıl durur",
        paragraphs: [
          "Kamu tarafında Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler ve TÜBİTAK Kariyer okunur. Özel tarafta LinkedIn ve Kariyer.net üzerindeki açık ilanlar karşılaştırmaya girer.",
          "Aynı pozisyon birden fazla sitede çıksa da eşleşenler listesinde bir kez gösterilir. Kaynak bağlantıları ilanın üzerinde durur.",
          "İşin İş bu kurumların veya iş ilanı sitelerinin kendisi değildir. İlan metnindeki şartlar kaynaktan okunur; son kontrol kaynak sayfadadır."
        ]
      },
      {
        heading: "Eşleşmeden sonra ne yapılır",
        paragraphs: [
          "Her ilanda neden uyduğu veya neyin kontrol edilmesi gerektiği yazılır. Uygun görünmek, işe alınacağın anlamına gelmez.",
          "Son başvuru tarihi, belge listesi ve başvuru adresi ilanın kendi sayfasında durur. Bu üç satırı okumadan formu doldurma.",
          "Beğendiğin ilanı kişisel çalışma ve iş takibine ekleyebilirsin. Takibe eklemek başvuru yapıldığı anlamına gelmez."
        ]
      }
    ],
    faqs: [
      {
        question: "Güncel iş ilanlarını üye olmadan görebilir miyim?",
        answer: "Evet. Meslek, şehir ve çalışma düzenini yazıp kayıt olmadan bir kez tarayabilirsin. Listeyi hesapta tutmak için üyelik gerekir."
      },
      {
        question: "İş ilanı aramak için CV yüklemek gerekir mi?",
        answer: "Hayır. Karşılaştırma yazdığın profil üzerinden yapılır. CV istenmez. İsteğe bağlı CV analizi ayrı sekmededir ve üyelik ister."
      }
    ],
    related: [
      { to: "/kamu-is-ilanlari", label: "Kamu iş ilanları" },
      { to: "/ozel-sektor-is-ilanlari", label: "Özel sektör iş ilanları" },
      { to: "/kpss-personel-alimi", label: "KPSS personel alımı" },
      { to: "/yazilar", label: "İş arayan yazıları" }
    ]
  },
  {
    slug: "kamu-is-ilanlari",
    path: "/kamu-is-ilanlari",
    eyebrow: "Kamu iş ilanları",
    title: "Kamu iş ilanlarını profilinle karşılaştır",
    seoTitle: "Kamu İş İlanları: KPSS, Bölüm ve Şehir | İşin İş",
    description: "Kamu iş ilanlarını KPSS, bölüm, şehir ve öğrenim şartına göre karşılaştır. Kariyer Kapısı, Kamu İlan, Resmî Gazete ve İŞKUR duyuruları okunur.",
    intro: "Kamu iş ilanında başlık çoğu zaman genel durur. Asıl eleme öğrenim düzeyi, bölüm listesi, KPSS puan türü ve şehir satırında olur. İşin İş bu satırları profilinle yan yana okur. Başvuru kurumun veya Kariyer Kapısı’nın sayfasında yapılır.",
    sections: [
      {
        heading: "Kamu ilanı hangi kaynaklardan okunur",
        paragraphs: [
          "Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler ve TÜBİTAK Kariyer üzerindeki kamu duyuruları taranır.",
          "Aynı kadro hem kurum sayfasında hem ilan sitesinde durabilir. Eşleşenler listesinde ilan bir kez gösterilir; kaynak bağlantılarından güncel metni seçersin.",
          "İşin İş kamu kurumu değildir. Atama, tercih veya başvuru işlemi burada yapılmaz."
        ]
      },
      {
        heading: "KPSS, bölüm ve öğrenim neden birlikte yazılır",
        paragraphs: [
          "Lisans, önlisans ve ortaöğretim KPSS puanları birbirinin yerine geçmez. İlanda puan türü ve taban puan ayrı yazılabilir.",
          "“Üniversite mezunu” yazması her bölümü kapsamaz. Bölüm listesi satır satır okunur. Diplomanın üzerindeki ad ile ilandaki ad birebir aynı olmayabilir.",
          "Profiline bölümünü ve varsa KPSS puanını yazınca karşılaştırma bu satırları da okur. Puanın yoksa alanı boş bırakırsın; ilan yine listelenebilir, kontrol notu düşer."
        ]
      },
      {
        heading: "Merkezi atama ile kurum ilanı ayrıdır",
        paragraphs: [
          "Bazı sözleşmeli kadrolar ÖSYM merkezi atamasıyla, bazıları kurumun kendi duyurusuyla yürür. Tercih ve başvuru yeri buna göre değişir.",
          "KPSS-2026/3 Sağlık Bakanlığı sözleşmeli kadrolarını merkezi atama sayfasında profilinle karşılaştırabilirsin. Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır.",
          "Son başvuru tarihi ve belge listesi her iki yolda da kaynak duyuruda durur. Listedeki özet tek başına yeterli değildir."
        ]
      }
    ],
    faqs: [
      {
        question: "Kamu iş ilanlarını KPSS puanıma göre süzebilir miyim?",
        answer: "Profiline ilgili KPSS puan türünü yazarsan ilandaki taban puan ve öğrenim şartı karşılaştırmaya girer. Puan yoksa alan boş kalır; kontrol notu düşer."
      },
      {
        question: "Kamu başvurusu İşin İş’ten mi yapılır?",
        answer: "Hayır. Başvuru Kariyer Kapısı, kurumun sistemi veya duyuruda yazan adresten yapılır. İşin İş yalnızca şartları profilinle karşılaştırır."
      }
    ],
    related: [
      { to: "/kpss-personel-alimi", label: "KPSS personel alımı" },
      { to: "/merkezi-atama", label: "Merkezi atama kadroları" },
      { to: "/yazilar/kamu-ilaninda-ogrenim-ve-bolum", label: "Kamu ilanında bölüm şartı" },
      { to: "/is-ilanlari", label: "Tüm iş ilanları" }
    ]
  },
  {
    slug: "ozel-sektor-is-ilanlari",
    path: "/ozel-sektor-is-ilanlari",
    eyebrow: "Özel sektör",
    title: "Özel sektör iş ilanlarını meslek ve şehre göre gör",
    seoTitle: "Özel Sektör İş İlanları: Meslek ve Şehir | İşin İş",
    description: "Özel sektör iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. LinkedIn ve Kariyer.net üzerindeki açık pozisyonlar aynı taramaya girer.",
    intro: "Özel sektör ilanında meslek adı, deneyim ve çalışma düzeni daha sık geçer. Aynı pozisyon hem Kariyer.net’te hem LinkedIn’de durabilir. İşin İş bu ilanları profilinle karşılaştırır. Başvuru işverenin veya ilan sitesinin kendi sayfasında yapılır.",
    sections: [
      {
        heading: "Özel ilanda önce hangi satırlar okunur",
        paragraphs: [
          "Meslek unvanı, şehir, iş yerinde / uzaktan / hibrit düzen ve istenen deneyim yılı ilk bakılacak satırlardır. Ücret çoğu ilanda yazılmaz; yazıyorsa kaynak sayfada kontrol edilir.",
          "“Deneyimli” ile “en az 2 yıl” aynı şart değildir. İlki tercih, ikincisi çoğu zaman elemedir.",
          "Profiline mesleğini, şehrini ve çalışma düzenini yazman ilk tarama için yeter. Deneyim yılı varsa sonra eklenir."
        ]
      },
      {
        heading: "Aynı özel ilan neden birden fazla sitede çıkar",
        paragraphs: [
          "İşveren aynı pozisyonu birden fazla ilan sitesine koyabilir. Ayrı ayrı bakınca aynı metni birkaç kez okursun; biri eski tarihli kalmış olabilir.",
          "İşin İş aynı ilanı eşleşenler listesinde bir kez gösterir. Kaynak bağlantılarından başvuruyu hangi siteden yapacağını seçersin.",
          "Tam metin, son başvuru ve form kaynak sayfadadır. Listedeki özet, ilan metninden okunan şartlardır."
        ]
      },
      {
        heading: "Ücret veya paket isteyen duyuruya dikkat",
        paragraphs: [
          "Gerçek bir işveren, işe başlamadan senden üyelik bedeli, eğitim paketi veya ürün almanı istemez. Bu tür metin iş ilanı gibi yazılmış satış duyurusu olabilir.",
          "İşveren adı, şehir ve başvuru adresi okunabilmelidir. Kaynak belirsizse başvurma.",
          "Sahte ilanı ayırt etme yazısı bu işaretleri tek tek anlatır."
        ]
      }
    ],
    faqs: [
      {
        question: "Özel sektör iş ilanları için CV yüklemem gerekir mi?",
        answer: "İşin İş karşılaştırması CV istemez. Özgeçmiş, işverenin kendi başvuru sayfasında istenebilir. O dosya İşin İş’e gelmez."
      },
      {
        question: "LinkedIn ve Kariyer.net ilanları birlikte mi taranır?",
        answer: "Evet. Özel sektör tarafında bu kaynaklardaki açık ilanlar aynı karşılaştırmaya girer. İşin İş bu sitelerin kendisi değildir."
      }
    ],
    related: [
      { to: "/is-ilanlari", label: "İş ilanları" },
      { to: "/part-time-is-ilanlari", label: "Part time iş ilanları" },
      { to: "/uzaktan-is-ilanlari", label: "Uzaktan iş ilanları" },
      { to: "/yazilar/sahte-is-ilani-nasil-ayirt-edilir", label: "Sahte iş ilanını ayırt et" }
    ]
  },
  {
    slug: "kpss-personel-alimi",
    path: "/kpss-personel-alimi",
    eyebrow: "KPSS",
    title: "KPSS ile personel alımı ilanlarını şartına göre oku",
    seoTitle: "KPSS Personel Alımı: Puan, Bölüm ve Kadro | İşin İş",
    description: "KPSS ile personel alımı ilanlarında puan türü, taban puan, bölüm ve öğrenim şartını profilinle karşılaştır. Başvuru kaynak kurumda yapılır.",
    intro: "KPSS ile personel alımı ilanında başlık “personel alımı” diye durabilir. Eleme çoğu zaman puan türü, taban puan, öğrenim düzeyi ve bölüm listesinde olur. İşin İş bu satırları profilindeki puan ve bölümle karşılaştırır. Tercih ve başvuru ÖSYM veya kurumun kendi sisteminde yapılır.",
    sections: [
      {
        heading: "KPSS satırında neye bakılır",
        paragraphs: [
          "Lisans için P3, önlisans için P93, ortaöğretim için P94 gibi puan türleri birbirinin yerine geçmez. İlanda hangi türün istendiği açık yazılmalıdır.",
          "Taban puan varsa profilindeki puanla yan yana okunur. Puanın yoksa alanı boş bırakırsın; ilan yine görünebilir, kontrol notu düşer.",
          "Başlıktaki “sözleşmeli personel” veya “memur alımı” ifadesi tek başına puan şartını anlatmaz. İlan gövdesi okunur."
        ]
      },
      {
        heading: "Bölüm ve öğrenim şartı puandan ayrıdır",
        paragraphs: [
          "Puanın yetmesi, bölümünün listede olduğu anlamına gelmez. Kamu ilanı çoğu zaman kabul edilen bölümleri tek tek sayar.",
          "“Ve benzeri bölümler” ifadesi her zaman geniş yorumlanmaz. Kurum, benzer saydığı bölümleri ayrıca yazmış olabilir.",
          "Öğrenim düzeyi ile bölüm aynı şart değildir. Lisans isteyen kadroya önlisans diploma çoğu zaman uymaz."
        ]
      },
      {
        heading: "Merkezi atama kadroları",
        paragraphs: [
          "KPSS-2026/3 ile Sağlık Bakanlığı sözleşmeli kadroları merkezi atama sayfasında listelenir. Nitelik kodu, öğrenim ve şehir profilinle karşılaştırılır.",
          "Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır. İşin İş tercih veya yerleştirme işlemi yapmaz.",
          "Kurumun kendi personel alımı ayrı duyurudur. Başvuru yeri o duyuruda yazar."
        ]
      }
    ],
    faqs: [
      {
        question: "KPSS puanım yoksa kamu ilanlarını görebilir miyim?",
        answer: "Evet. Puan alanını boş bırakırsın. KPSS istemeyen ilanlar eşleşebilir. Puan isteyen ilanda kontrol notu düşer; kaynak metni sen okursun."
      },
      {
        question: "KPSS tercihini İşin İş üzerinden mi yaparım?",
        answer: "Hayır. Merkezi atama tercihi ÖSYM Aday İşlemleri Sistemi’nde, kurum alımı ise duyurudaki adreste yapılır."
      }
    ],
    related: [
      { to: "/kamu-is-ilanlari", label: "Kamu iş ilanları" },
      { to: "/merkezi-atama", label: "Merkezi atama kadroları" },
      { to: "/yazilar/kpss-ehliyet-deneyim-ilan-sarti", label: "İlan şartını önce oku" },
      { to: "/yazilar/kamu-ilaninda-ogrenim-ve-bolum", label: "Öğrenim ve bölüm şartı" }
    ]
  },
  {
    slug: "part-time-is-ilanlari",
    path: "/part-time-is-ilanlari",
    eyebrow: "Part time",
    title: "Part time iş ilanlarında çalışma düzenini metinden oku",
    seoTitle: "Part Time İş İlanları: Yarı Zamanlı Çalışma | İşin İş",
    description: "Part time ve yarı zamanlı iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. Saat, gün ve şehir şartı ilan metninden okunur.",
    intro: "Part time yazan her ilan aynı düzeni anlatmaz. Saat, gün ve işin nerede yapılacağı çoğu zaman gövde metninde durur. İşin İş ilk taramada çalışma düzenini yarı zamanlı seçmene izin verir. Asıl ayrım kaynak sayfadadır.",
    sections: [
      {
        heading: "Yarı zamanlı ile hafta sonu işi aynı değildir",
        paragraphs: [
          "Hafta sonu işi tam gün olabilir. Öğrenciye uygun yazan ilan yine de belirli bir bölüm veya devam zorunluluğu isteyebilir.",
          "Başlıkta part time geçip metinde tam gün vardiya istenebilir. Çalışma düzenini başlıktan değil metinden oku.",
          "İlk taramada meslek, şehir ve çalışma düzenini yaz. İlanda geçen “yarı zamanlı” ifadesini profiline eklersen tarama bu kelimeyi de dikkate alır."
        ]
      },
      {
        heading: "Şehir şartı part time ilanda da durur",
        paragraphs: [
          "Yarı zamanlı iş yine de belirli bir şube, vardiya saati veya yol şartı isteyebilir. Şehrini profile yaz, sonra ilanın kendi sayfasında yer ve saat satırını kontrol et.",
          "Aynı ilan birden fazla sitede duruyorsa güncel saat ve son başvuru için işverenin veya ilan sitesinin kendi sayfasını esas al."
        ]
      },
      {
        heading: "Başvurudan önce kontrol listesi",
        paragraphs: [
          "Çalışma günleri, günlük saat, ücretin nasıl yazıldığı ve deneme süresi kaynak metinde aranır.",
          "Senden peşin ödeme veya paket almanı isteyen duyuru iş ilanı değildir.",
          "Eşleşme bir işe alım kararı değildir. Başvuruyu kaynak sitede yaparsın."
        ]
      }
    ],
    faqs: [
      {
        question: "Part time iş ilanlarını şehir seçerek tarayabilir miyim?",
        answer: "Evet. Meslek, şehir ve çalışma düzeninde yarı zamanlı veya iş yerinde seçeneklerini işaretleyerek tarama başlatırsın."
      },
      {
        question: "Part time ilanında saat bilgisi İşin İş’te kesin midir?",
        answer: "Listede gördüğün özet ilan metninden okunur. Saat ve gün için kaynak sayfayı açıp metnin tamamını kontrol et."
      }
    ],
    related: [
      { to: "/uzaktan-is-ilanlari", label: "Uzaktan iş ilanları" },
      { to: "/ozel-sektor-is-ilanlari", label: "Özel sektör iş ilanları" },
      { to: "/yazilar/part-time-uzaktan-is-ilan-metni", label: "Part time ve uzaktan ilan metni" },
      { to: "/is-ilanlari", label: "İş ilanları" }
    ]
  },
  {
    slug: "uzaktan-is-ilanlari",
    path: "/uzaktan-is-ilanlari",
    eyebrow: "Uzaktan",
    title: "Uzaktan iş ilanlarında yer ve saat şartını kontrol et",
    seoTitle: "Uzaktan İş İlanları: Evden ve Hibrit Çalışma | İşin İş",
    description: "Uzaktan ve hibrit iş ilanlarını meslek ve çalışma düzenine göre karşılaştır. Şehir, toplantı günü ve ekipman şartı kaynak metinden okunur.",
    intro: "Uzaktan yazan ilan yine de belirli bir şehir, vergi kaydı veya ofis günü isteyebilir. İşin İş taramasında çalışma düzenini uzaktan veya hibrit seçersin. Yer, saat ve ekipman satırı ilanın kendi sayfasında okunur.",
    sections: [
      {
        heading: "Uzaktan ile hibrit aynı düzen değildir",
        paragraphs: [
          "Uzaktan ilan tüm işi evden tarif edebilir. Hibrit ilan belirli gün ofis ister. Başlıkta uzaktan yazıp metinde haftada iki gün ofis istenebilir.",
          "İlk taramada çalışma düzenini seçmek listeyi daraltır. Asıl ayrım kaynak metindeki yer ve saat satırındadır.",
          "“Türkiye’nin her yerinden” yazan ilan, sözleşmenin belirli bir ilde kurulmasını isteyebilir. Bu satır başlıkta durmaz."
        ]
      },
      {
        heading: "Şehir yine de profile yazılır",
        paragraphs: [
          "Uzaktan işte de şehrini yazmak, yalnızca o ile açık ilanları ve hibrit düzeni ayırmaya yarar.",
          "Toplantı günü, kargo ile ekipman ve mesai saati çoğu zaman gövde metnindedir. Özeti gördükten sonra kaynak sayfayı aç."
        ]
      },
      {
        heading: "Sahte uzaktan iş duyurusu",
        paragraphs: [
          "Evden iş vaadiyle peşin ücret, eğitim paketi veya ürün satışı isteyen metinler iş ilanı gibi durabilir.",
          "Gerçek işveren önce işi ve ücreti yazar; senden işe başlamadan ödeme istemez.",
          "Kaynak ve işveren belirsizse başvurma. Şüphede sahte ilan yazısını oku."
        ]
      }
    ],
    faqs: [
      {
        question: "Uzaktan iş ilanlarını üye olmadan tarayabilir miyim?",
        answer: "Evet. Meslek, şehir ve uzaktan veya hibrit çalışma düzenini seçip kayıt olmadan bir kez tarayabilirsin."
      },
      {
        question: "Uzaktan ilanda şehir seçmek gerekir mi?",
        answer: "İlk tarama şehir ister. Uzaktan ilan yine de belirli bir il veya toplantı günü yazabilir; kaynak sayfadaki yer satırını ayrıca oku."
      }
    ],
    related: [
      { to: "/part-time-is-ilanlari", label: "Part time iş ilanları" },
      { to: "/ozel-sektor-is-ilanlari", label: "Özel sektör iş ilanları" },
      { to: "/yazilar/part-time-uzaktan-is-ilan-metni", label: "İlan metninde nelere bakılır" },
      { to: "/is-ilanlari", label: "İş ilanları" }
    ]
  }
];

export function guideByPath(pathname: string): GuidePageData | undefined {
  return guidePages.find((page) => page.path === pathname);
}

export function guideBySlug(slug: string | undefined): GuidePageData | undefined {
  return guidePages.find((page) => page.slug === slug);
}
