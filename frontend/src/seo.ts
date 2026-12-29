import { blogPostBySlug } from "./blog";
import { guideByPath, guidePages, HOME_FAQS } from "./guides";

export const SITE_URL = "https://isinis.com.tr";
export const SITE_NAME = "İşin İş";
export const OG_IMAGE = `${SITE_URL}/title.png`;

export const HOME_TITLE = "İş İlanları: Meslek ve Şehre Göre Kamu ve Özel | İşin İş";
export const HOME_DESCRIPTION =
  "Kamu ve özel iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. Kayıt olmadan bir kez tarayabilirsin. Üyelik ücretsiz, CV istenmez.";

export type SeoFields = {
  title: string;
  description: string;
  path: string;
  robots: string;
  ogType: "website" | "article";
  jsonLd: Record<string, unknown>[];
};

type PageSeo = {
  title: string;
  description: string;
  robots?: string;
};

const PAGE_SEO: Record<string, PageSeo> = {
  "/": { title: HOME_TITLE, description: HOME_DESCRIPTION },
  "/profil": {
    title: "İş İlanı İçin Profil Yaz | İşin İş",
    description: "Meslek, bölüm, şehir ve çalışma düzenini yaz. KPSS, ehliyet ve deneyimi sonra ekleyebilirsin. Üye olmadan da bir kez tarayabilirsin."
  },
  "/kayit": {
    title: "Ücretsiz Üye Ol, İş İlanlarını Kaydet | İşin İş",
    description: "Üyelik ücretsizdir. CV istenmez. Kayıttan sonra e-postanı doğrula, profilinle kamu ve özel iş ilanlarını karşılaştır."
  },
  "/giris": {
    title: "Giriş Yap | İşin İş",
    description: "Hesabına gir, profilinle eşleşen kamu ve özel iş ilanlarını gör."
  },
  "/cv-analizi": {
    title: "Yapay Zeka CV Analizi | İşin İş",
    description: "CV’ni PDF veya metin olarak incele. Analiz saklanmaz, işverene gönderilmez.",
    robots: "noindex,follow"
  },
  "/iletisim": {
    title: "Bize Ulaşın | İşin İş",
    description: "Soru, öneri veya bir sorun için yaz. E-posta: isinis@isinis.com.tr."
  },
  "/hakkimizda": {
    title: "Hakkımızda | İşin İş",
    description: "İşin İş bağımsız bir iş ilanı karşılaştırma sitesidir. İşletmeci ve iletişim bilgileri."
  },
  "/yazilar": {
    title: "İş Arama Yazıları: İlan, KPSS ve Başvuru | İşin İş",
    description: "İş arayanlar için ilan okuma, KPSS şartı, son başvuru tarihi ve sahte iş ilanı yazıları."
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
    description: "İşin İş ücretli plan ödemesi. Kart bilgisi PayTR sayfasında alınır.",
    robots: "noindex,follow"
  },
  "/hesap-silme": {
    title: "Hesap Silme | İşin İş",
    description: "İşin İş hesabını silme bilgisi."
  },
  "/merkezi-atama": {
    title: "KPSS Merkezi Atama Kadroları 2026 | İşin İş",
    description: "KPSS-2026/3 Sağlık Bakanlığı sözleşmeli kadrolarını profilinle karşılaştır. Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır."
  },
  "/calisma": {
    title: "Kişisel Çalışma ve İş Takibi | İşin İş",
    description: "Beğendiğin ilanı iş takibine ekle. Başvuru sürecin aynı hesapta durur.",
    robots: "noindex,follow"
  },
  "/onay": {
    title: "Devam etmeden önce | İşin İş",
    description: "Devam etmek için aydınlatma metnini oku ve kullanım koşullarını kabul et.",
    robots: "noindex,follow"
  },
  "/sifremi-unuttum": {
    title: "Şifremi unuttum | İşin İş",
    description: "İşin İş hesabının şifresini yenile.",
    robots: "noindex,follow"
  },
  "/sifre-yenile": {
    title: "Yeni şifre | İşin İş",
    description: "İşin İş hesabı için yeni şifre belirle.",
    robots: "noindex,follow"
  },
  "/eposta-dogrula": {
    title: "E-posta doğrulama | İşin İş",
    description: "İşin İş hesabının e-postasını doğrula.",
    robots: "noindex,follow"
  },
  "/sorgula": {
    title: "İş İlanı Sorgula | İşin İş",
    description: "Profilindeki meslek, şehir ve çalışma düzenine göre kamu ve özel iş ilanlarını tara.",
    robots: "noindex,follow"
  },
  "/ilanlar": {
    title: "Eşleşen İş İlanları | İşin İş",
    description: "Profilinle eşleşen kamu ve özel iş ilanlarını gör. Şartları kaynak sayfada kontrol et.",
    robots: "noindex,follow"
  },
  "/hesap": {
    title: "Hesap | İşin İş",
    description: "İşin İş hesap bilgilerin, günlük ilan maili ve abonelik.",
    robots: "noindex,follow"
  },
  "/yonetim": {
    title: "Site Ayarları | İşin İş",
    description: "İşin İş yönetim ayarları.",
    robots: "noindex,follow"
  },
  "/yonetim/uyeler": {
    title: "Üye Yönetimi | İşin İş",
    description: "İşin İş üye yönetimi.",
    robots: "noindex,follow"
  },
  "/cikis": {
    title: "Çıkış | İşin İş",
    description: "İşin İş oturumunu kapat.",
    robots: "noindex,follow"
  },
  "/sso/devam": {
    title: "Giriş devam | İşin İş",
    description: "Kişisel çalışma alanına geçiş.",
    robots: "noindex,follow"
  },
  "/odeme/tamam": {
    title: "Ödeme tamam | İşin İş",
    description: "İşin İş ücretli plan ödemesi tamamlandı.",
    robots: "noindex,follow"
  },
  "/odeme/hata": {
    title: "Ödeme alınamadı | İşin İş",
    description: "İşin İş ücretli plan ödemesi tamamlanamadı.",
    robots: "noindex,follow"
  },
  "/workflow": {
    title: "Kişisel Çalışma ve İş Takibi | İşin İş",
    description: "Beğendiğin ilanı iş takibine ekle. Başvuru sürecin aynı hesapta durur.",
    robots: "noindex,follow"
  }
};

const NOINDEX_PREFIXES = [
  "/hesap",
  "/yonetim",
  "/sorgula",
  "/ilanlar",
  "/calisma",
  "/onay",
  "/sifre-yenile",
  "/sifremi-unuttum",
  "/eposta-dogrula",
  "/sso/",
  "/cikis",
  "/odeme",
  "/cv-analizi",
  "/workflow"
];

for (const page of guidePages) {
  PAGE_SEO[page.path] = { title: page.seoTitle, description: page.description };
}

export const INDEXABLE_PATHS = [
  "/",
  "/is-ilanlari",
  "/kamu-is-ilanlari",
  "/ozel-sektor-is-ilanlari",
  "/kpss-personel-alimi",
  "/part-time-is-ilanlari",
  "/uzaktan-is-ilanlari",
  "/profil",
  "/merkezi-atama",
  "/kayit",
  "/giris",
  "/iletisim",
  "/hakkimizda",
  "/yazilar",
  "/kvkk",
  "/gizlilik",
  "/kosullar",
  "/mesafeli-satis",
  "/teslimat-iade",
  "/cerez",
  "/hesap-silme"
];

export function absoluteUrl(path: string): string {
  return path === "/" ? `${SITE_URL}/` : `${SITE_URL}${path}`;
}

export function isNoIndexPath(pathname: string): boolean {
  return NOINDEX_PREFIXES.some((prefix) => {
    if (prefix.endsWith("/")) return pathname.startsWith(prefix);
    return pathname === prefix || pathname.startsWith(`${prefix}/`);
  });
}

function organizationLd(): Record<string, unknown> {
  return {
    "@type": "Organization",
    "@id": `${SITE_URL}/#organization`,
    name: SITE_NAME,
    url: `${SITE_URL}/`,
    logo: `${SITE_URL}/icon-192.png`,
    email: "isinis@isinis.com.tr",
    areaServed: "TR",
    address: {
      "@type": "PostalAddress",
      streetAddress: "Cumhuriyet Mah. 1337. Sk. No:10/5 Tüküçoğlu Apt.",
      addressLocality: "Altınordu",
      addressRegion: "Ordu",
      addressCountry: "TR"
    }
  };
}

function websiteLd(): Record<string, unknown> {
  return {
    "@type": "WebSite",
    "@id": `${SITE_URL}/#website`,
    name: SITE_NAME,
    url: `${SITE_URL}/`,
    inLanguage: "tr-TR",
    publisher: { "@id": `${SITE_URL}/#organization` },
    description: HOME_DESCRIPTION
  };
}

function breadcrumbLd(path: string, title: string): Record<string, unknown> {
  const items = [{ name: "Ana sayfa", path: "/" }];
  if (path.startsWith("/yazilar/") && path !== "/yazilar") {
    items.push({ name: "Yazılar", path: "/yazilar" });
  }
  if (path !== "/") {
    items.push({ name: title.replace(" | İşin İş", ""), path });
  }
  return {
    "@type": "BreadcrumbList",
    itemListElement: items.map((item, index) => ({
      "@type": "ListItem",
      position: index + 1,
      name: item.name,
      item: absoluteUrl(item.path)
    }))
  };
}

function faqLd(faqs: { question: string; answer: string }[]): Record<string, unknown> {
  return {
    "@type": "FAQPage",
    mainEntity: faqs.map((faq) => ({
      "@type": "Question",
      name: faq.question,
      acceptedAnswer: { "@type": "Answer", text: faq.answer }
    }))
  };
}

export function seoForPath(pathname: string, article?: { title: string; description: string; slug: string }): SeoFields {
  if (article) {
    const path = `/yazilar/${article.slug}`;
    return {
      title: article.title,
      description: article.description,
      path,
      robots: "index,follow",
      ogType: "article",
      jsonLd: [
        organizationLd(),
        websiteLd(),
        breadcrumbLd(path, article.title),
        {
          "@type": "Article",
          headline: article.title.replace(" | İşin İş", ""),
          description: article.description,
          inLanguage: "tr-TR",
          mainEntityOfPage: absoluteUrl(path),
          image: OG_IMAGE,
          author: { "@id": `${SITE_URL}/#organization` },
          publisher: { "@id": `${SITE_URL}/#organization` }
        }
      ]
    };
  }

  if (pathname.startsWith("/yazilar/")) {
    const slug = pathname.slice("/yazilar/".length);
    const post = blogPostBySlug(slug);
    if (post) {
      return seoForPath(pathname, { title: post.seoTitle, description: post.description, slug: post.slug });
    }
    return {
      title: "Yazı bulunamadı | İşin İş",
      description: "Bu adreste bir yazı yok.",
      path: pathname,
      robots: "noindex,follow",
      ogType: "website",
      jsonLd: [organizationLd(), websiteLd()]
    };
  }

  if (pathname.startsWith("/ilanlar/") && pathname !== "/ilanlar/") {
    return {
      title: "İlan ayrıntısı | İşin İş",
      description: "Eşleşen ilanın şartlarını ve kaynak bağlantılarını gör. Başvuruyu ilanın kendi sayfasında yap.",
      path: pathname,
      robots: "noindex,follow",
      ogType: "website",
      jsonLd: [organizationLd(), websiteLd()]
    };
  }

  const guide = guideByPath(pathname);
  if (guide) {
    return {
      title: guide.seoTitle,
      description: guide.description,
      path: guide.path,
      robots: "index,follow",
      ogType: "website",
      jsonLd: [
        organizationLd(),
        websiteLd(),
        breadcrumbLd(guide.path, guide.seoTitle),
        faqLd(guide.faqs),
        {
          "@type": "WebPage",
          name: guide.seoTitle,
          description: guide.description,
          url: absoluteUrl(guide.path),
          inLanguage: "tr-TR",
          isPartOf: { "@id": `${SITE_URL}/#website` }
        }
      ]
    };
  }

  const page = PAGE_SEO[pathname];
  if (!page) {
    return {
      title: "Sayfa bulunamadı | İşin İş",
      description: "Bu adreste bir sayfa yok. İş ilanları için ana sayfadan meslek ve şehir seçebilirsin.",
      path: pathname,
      robots: "noindex,follow",
      ogType: "website",
      jsonLd: [organizationLd(), websiteLd()]
    };
  }

  const robots = page.robots ?? (isNoIndexPath(pathname) ? "noindex,follow" : "index,follow");
  const jsonLd: Record<string, unknown>[] = [organizationLd(), websiteLd()];
  if (pathname !== "/") {
    jsonLd.push(breadcrumbLd(pathname, page.title));
  } else {
    jsonLd.push(faqLd(HOME_FAQS));
    jsonLd.push({
      "@type": "WebPage",
      name: HOME_TITLE,
      description: HOME_DESCRIPTION,
      url: `${SITE_URL}/`,
      inLanguage: "tr-TR",
      isPartOf: { "@id": `${SITE_URL}/#website` }
    });
  }

  return {
    title: page.title,
    description: page.description,
    path: pathname === "/" ? "/" : pathname,
    robots,
    ogType: "website",
    jsonLd
  };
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

function upsertJsonLd(graphs: Record<string, unknown>[]) {
  const id = "isinis-jsonld";
  let element = document.getElementById(id);
  if (!element) {
    element = document.createElement("script");
    element.id = id;
    element.setAttribute("type", "application/ld+json");
    document.head.appendChild(element);
  }
  element.textContent = JSON.stringify({ "@context": "https://schema.org", "@graph": graphs });
}

export function applySeo(fields: SeoFields) {
  const url = absoluteUrl(fields.path);
  document.title = fields.title;
  upsertMeta('meta[name="description"]', { name: "description", content: fields.description });
  upsertMeta('meta[name="robots"]', { name: "robots", content: fields.robots });
  upsertMeta('meta[property="og:type"]', { property: "og:type", content: fields.ogType });
  upsertMeta('meta[property="og:site_name"]', { property: "og:site_name", content: SITE_NAME });
  upsertMeta('meta[property="og:title"]', { property: "og:title", content: fields.title });
  upsertMeta('meta[property="og:description"]', { property: "og:description", content: fields.description });
  upsertMeta('meta[property="og:url"]', { property: "og:url", content: url });
  upsertMeta('meta[property="og:image"]', { property: "og:image", content: OG_IMAGE });
  upsertMeta('meta[property="og:locale"]', { property: "og:locale", content: "tr_TR" });
  upsertMeta('meta[name="twitter:card"]', { name: "twitter:card", content: "summary_large_image" });
  upsertMeta('meta[name="twitter:title"]', { name: "twitter:title", content: fields.title });
  upsertMeta('meta[name="twitter:description"]', { name: "twitter:description", content: fields.description });
  upsertMeta('meta[name="twitter:image"]', { name: "twitter:image", content: OG_IMAGE });
  upsertMeta('link[rel="canonical"]', { rel: "canonical", href: url });
  upsertMeta('link[rel="alternate"][hreflang="tr"]', { rel: "alternate", hreflang: "tr", href: url });
  upsertMeta('link[rel="alternate"][hreflang="x-default"]', { rel: "alternate", hreflang: "x-default", href: url });
  upsertJsonLd(fields.jsonLd);
}
