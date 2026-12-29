export const SITE_URL = "https://isinis.com.tr";

export const HOME_TITLE = "İşin İş: Profiline Uyan İlanları Gör";
export const HOME_DESCRIPTION =
  "Meslek, şehir ve çalışma düzenine göre kamu ve özel ilanları karşılaştır. Kayıt olmadan bir kez tarayabilirsin. Üyelik ücretsiz.";

export type SeoFields = {
  title: string;
  description: string;
  path: string;
};

const PAGE_SEO: Record<string, Omit<SeoFields, "path">> = {
  "/": { title: HOME_TITLE, description: HOME_DESCRIPTION },
  "/profil": {
    title: "Profilini Yaz, İlanları Karşılaştır",
    description: "Meslek, şehir ve çalışma düzenini yaz. KPSS, ehliyet ve deneyimi sonra ekleyebilirsin. Üye olmadan da bir kez tarayabilirsin."
  },
  "/kayit": {
    title: "Ücretsiz Üye Ol | İşin İş",
    description: "Üyelik ücretsizdir. CV istenmez. Kayıttan sonra e-postanı doğrula, profilinle ilanları karşılaştır."
  },
  "/giris": {
    title: "Giriş Yap | İşin İş",
    description: "Hesabına gir, profilinle eşleşen kamu ve özel iş ilanlarını gör."
  },
  "/cv-analizi": {
    title: "Yapay Zeka CV Analizi | İşin İş",
    description: "CV’ni PDF veya metin olarak incele. Analiz saklanmaz, işverene gönderilmez."
  },
  "/iletisim": {
    title: "Bize Ulaşın | İşin İş",
    description: "Soru, öneri veya bir sorun için yaz. E-posta: isinis@isinis.com.tr."
  },
  "/hakkimizda": {
    title: "Hakkımızda | İşin İş",
    description: "İşin İş bağımsız bir ilan karşılaştırma sitesidir. İşletmeci ve iletişim bilgileri."
  },
  "/yazilar": {
    title: "İşin İş Yazıları: İş Arayan Rehberi",
    description: "İş arayanlar için ilan okuma, profil karşılaştırma ve başvuru öncesi kontrol yazıları."
  },
  "/kvkk": {
    title: "KVKK Aydınlatma Metni | İşin İş",
    description: "İşin İş kişisel verilerin işlenmesine dair aydınlatma metni."
  },
  "/gizlilik": {
    title: "Gizlilik | İşin İş",
    description: "İşin İş gizlilik açıklaması."
  },
  "/kosullar": {
    title: "Kullanım Koşulları | İşin İş",
    description: "İşin İş kullanım koşulları. Site resmî bir kurum değildir."
  },
  "/mesafeli-satis": {
    title: "Mesafeli Satış Sözleşmesi | İşin İş",
    description: "İşin İş ücretli planı için mesafeli satış sözleşmesi."
  },
  "/teslimat-iade": {
    title: "Teslimat ve İade | İşin İş",
    description: "İşin İş ücretli planında dijital teslimat, iptal ve iade şartları."
  },
  "/cerez": {
    title: "Çerezler | İşin İş",
    description: "İşin İş çerez kullanımı."
  },
  "/odeme": {
    title: "Ücretli Plan | İşin İş",
    description: "İşin İş ücretli plan ödemesi. Kart bilgisi PayTR sayfasında alınır."
  },
  "/hesap-silme": {
    title: "Hesap Silme | İşin İş",
    description: "İşin İş hesabını silme bilgisi."
  },
  "/merkezi-atama": {
    title: "Merkezi Atama Kadroları | İşin İş",
    description: "KPSS-2026/3 Sağlık Bakanlığı sözleşmeli kadrolarını profilinle karşılaştır. Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır."
  },
  "/calisma": {
    title: "Kişisel Çalışma ve İş Takibi | İşin İş",
    description: "Beğendiğin ilanı iş takibine ekle. Başvuru sürecin aynı hesapta durur."
  }
};

export function seoForPath(pathname: string, article?: { title: string; description: string; slug: string }): SeoFields {
  if (article) {
    return {
      title: article.title,
      description: article.description,
      path: `/yazilar/${article.slug}`
    };
  }
  const page = PAGE_SEO[pathname] ?? PAGE_SEO["/"];
  return { ...page, path: pathname === "/" ? "/" : pathname };
}

function upsertMeta(selector: string, attributes: Record<string, string>) {
  let element = document.head.querySelector(selector);
  if (!element) {
    element = document.createElement(selector.startsWith("link") ? "link" : "meta");
    document.head.appendChild(element);
  }
  for (const [name, value] of Object.entries(attributes)) {
    element.setAttribute(name, value);
  }
}

export function applySeo({ title, description, path }: SeoFields) {
  const url = path === "/" ? `${SITE_URL}/` : `${SITE_URL}${path}`;
  document.title = title;
  upsertMeta('meta[name="description"]', { name: "description", content: description });
  upsertMeta('meta[property="og:title"]', { property: "og:title", content: title });
  upsertMeta('meta[property="og:description"]', { property: "og:description", content: description });
  upsertMeta('meta[property="og:url"]', { property: "og:url", content: url });
  upsertMeta('meta[name="twitter:title"]', { name: "twitter:title", content: title });
  upsertMeta('meta[name="twitter:description"]', { name: "twitter:description", content: description });
  upsertMeta('link[rel="canonical"]', { rel: "canonical", href: url });
}
