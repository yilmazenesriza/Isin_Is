import { mkdir, readFile, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { blogPosts } from "../src/blog.ts";
import { guidePages, HOME_FAQS } from "../src/guides.ts";
import { aboutDoc, cookieDoc, deletionDoc, deliveryRefundDoc, distanceSalesDoc, kvkkDoc, privacyDoc, termsDoc } from "../src/legal.ts";
import { INDEXABLE_PATHS, OG_IMAGE, SITE_NAME, SITE_URL, absoluteUrl, seoForPath } from "../src/seo.ts";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
const dist = join(root, "dist");
const LASTMOD = "2026-12-30";

const legalDocs = [aboutDoc, kvkkDoc, privacyDoc, termsDoc, distanceSalesDoc, deliveryRefundDoc, cookieDoc, deletionDoc];

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function escapeAttr(value) {
  return escapeHtml(value).replaceAll("'", "&#39;");
}

function linkify(text) {
  return escapeHtml(text).replace(
    /(https?:\/\/[^\s<]+)/g,
    '<a href="$1">$1</a>'
  );
}

function faqHtml(faqs) {
  return faqs.map((faq) => `<h3>${escapeHtml(faq.question)}</h3><p>${escapeHtml(faq.answer)}</p>`).join("");
}

function crumbHtml(path, title) {
  if (path === "/") return "";
  const items = [{ href: "/", label: "Ana sayfa" }];
  if (path.startsWith("/yazilar/") && path !== "/yazilar") {
    items.push({ href: "/yazilar", label: "Yazılar" });
  }
  if (path.startsWith("/ilanlar/") && path !== "/ilanlar") {
    items.push({ href: "/ilanlar", label: "Eşleşen ilanlar" });
  }
  if (path.startsWith("/yonetim/") && path !== "/yonetim") {
    items.push({ href: "/yonetim", label: "Yönetim" });
  }
  items.push({ href: path, label: title.replace(" | İşin İş", "") });
  const links = items.map((item, index) => {
    const piece = index === items.length - 1
      ? `<span>${escapeHtml(item.label)}</span>`
      : `<a href="${escapeAttr(item.href)}" title="${escapeAttr(item.label)}">${escapeHtml(item.label)}</a>`;
    return `${index > 0 ? " · " : ""}${piece}`;
  }).join("");
  return `<nav aria-label="Sayfa konumu">${links}</nav>`;
}

function homeBody() {
  return `
    <main>
      <p>İşin İş</p>
      <h1>Meslek ve şehre göre iş ilanlarını gör</h1>
      <p>Kamu ve özel iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. Kayıt olmadan bir kez tarayabilirsin. Üyelik ücretsizdir, CV istenmez.</p>
      <p><a href="/is-ilanlari" title="Meslek ve şehre göre iş ilanları">İş ilanları</a> · <a href="/kamu-is-ilanlari" title="Kamu iş ilanları">Kamu iş ilanları</a> · <a href="/ozel-sektor-is-ilanlari" title="Özel sektör iş ilanları">Özel sektör iş ilanları</a> · <a href="/kpss-personel-alimi" title="KPSS personel alımı">KPSS personel alımı</a> · <a href="/part-time-is-ilanlari" title="Part time iş ilanları">Part time iş ilanları</a> · <a href="/uzaktan-is-ilanlari" title="Uzaktan iş ilanları">Uzaktan iş ilanları</a></p>
      <p>Profilini oluştur. KPSS, ehliyet ve deneyimini eklersen ilan şartları profilinle yan yana okunur. Üyelik ücretsizdir, CV istenmez.</p>
      <p><a href="/profil" title="İş ilanı için profil yaz">KPSS, ehliyet ve deneyimle profilini yaz</a></p>
      <h2>İş ilanlarına meslek, şehir ve çalışma düzeniyle bak</h2>
      <p>Kamu iş ilanları, özel sektör ilanları, KPSS personel alımı, part time ve uzaktan işler ayrı rehberlerde anlatılır. Tarama yine profilindeki üç bilgiyle başlar. Hemşire, öğretmen, şoför, memur, muhasebe veya yazılım gibi net bir unvan, uzun bir cümleden daha iyi eşleşir.</p>
      <h2>Profilini yaz, ilanlar taransın</h2>
      <p>Karşılaştırma meslek, şehir ve çalışma düzeniyle başlar. Üye olmadan da bir kez tarayabilirsin. Formda mesleğini yaz, şehrini seç, iş yerinde, uzaktan veya hibrit düzeni işaretle. Sonuçta ilanın neden uyduğu veya hangi satırın kontrol edilmesi gerektiği görünür.</p>
      <p>KPSS, ehliyet ve deneyim ilanda geçiyorsa sonra eklenir. Puan türü, ehliyet sınıfı ve deneyim yılı çoğu zaman ilan başlığında değil metnin içindedir.</p>
      <h2>Kamu ve özel kaynaklardaki açık pozisyonlar</h2>
      <p>Kamu duyuruları Kariyer Kapısı, Kamu İlan, Resmî Gazete ve İŞKUR üzerinden okunur. ilan.gov.tr, ÇŞB Yerel Yönetimler ve TÜBİTAK Kariyer de taranır. Özel sektörde LinkedIn ve Kariyer.net üzerindeki açık ilanlar aynı karşılaştırmaya girer. İşin İş bu sitelerin veya kurumların kendisi değildir.</p>
      <h2>Her ilanda neden uyduğunu veya neyi kontrol etmen gerektiğini gör</h2>
      <p>Aynı pozisyon birden fazla kaynakta çıksa da eşleşenler listesinde bir kez gösterilir. Eşleşme bir işe alım kararı değildir. Şartları kaynak sayfada kontrol eder, başvuruyu orada yaparsın. Son başvuru tarihi, belge listesi ve başvuru adresi kaynakta durur.</p>
      <h2>İşin İş nasıl çalışır, kim işletir</h2>
      <p>İşin İş, yazdığın profili kamuya açık ilanlarla karşılaştıran bağımsız bir sitedir. İşletmeci ve adres <a href="/hakkimizda" title="İşin İş hakkında">Hakkımızda</a> sayfasındadır. Profilin işverene veya kamu kurumuna gönderilmez. CV istenmez. Uygun görünmek işe alınacağın anlamına gelmez. Soru için <a href="/iletisim" title="Bize ulaşın">Bize ulaşın</a> formunu veya isinis@isinis.com.tr adresini kullan.</p>
      <h2>Sık sorulanlar</h2>
      ${faqHtml(HOME_FAQS)}
      <p><a href="/yazilar" title="İş arama yazıları">İş arama yazıları</a> · <a href="/kayit" title="Ücretsiz üye ol">Ücretsiz üye ol</a> · <a href="/profil" title="Profil yaz">Profil yaz</a> · <a href="/hakkimizda" title="İşin İş hakkında">Hakkımızda</a></p>
    </main>`;
}

function guideBody(page) {
  const sections = page.sections.map((section) => (
    `<h2>${escapeHtml(section.heading)}</h2>${section.paragraphs.map((paragraph) => `<p>${escapeHtml(paragraph)}</p>`).join("")}`
  )).join("");
  const related = page.related.map((item) => `<a href="${escapeAttr(item.to)}" title="${escapeAttr(item.label)}">${escapeHtml(item.label)}</a>`).join(" · ");
  return `
    <main>
      ${crumbHtml(page.path, page.seoTitle)}
      <p>${escapeHtml(page.eyebrow)}</p>
      <h1>${escapeHtml(page.title)}</h1>
      <p>${escapeHtml(page.intro)}</p>
      ${sections}
      <h2>Sık sorulanlar</h2>
      ${faqHtml(page.faqs)}
      <p>${related}</p>
      <p><a href="/" title="İş ilanlarına bak">İş ilanlarına bak</a> · <a href="/kayit" title="Ücretsiz üye ol">Ücretsiz üye ol</a></p>
    </main>`;
}

function blogIndexBody() {
  const items = blogPosts.map((post) => (
    `<article><h2><a href="/yazilar/${escapeAttr(post.slug)}" title="${escapeAttr(post.title)}">${escapeHtml(post.title)}</a></h2><p>${escapeHtml(post.intro)}</p></article>`
  )).join("");
  return `
    <main>
      ${crumbHtml("/yazilar", "İş arama yazıları")}
      <p>Yazılar</p>
      <h1>İş ararken ilanı profilinle karşılaştır</h1>
      <p>Bu yazılar iş arayanlar içindir. İlan şartını, son başvuru tarihini, kamu ve özel kaynakları ve sahte duyuruları başvurmadan önce nasıl okuyacağını anlatır.</p>
      ${items}
    </main>`;
}

function blogPostBody(post) {
  const sections = post.sections.map((section) => (
    `<h2>${escapeHtml(section.heading)}</h2>${section.paragraphs.map((paragraph) => `<p>${escapeHtml(paragraph)}</p>`).join("")}`
  )).join("");
  return `
    <main>
      ${crumbHtml(`/yazilar/${post.slug}`, post.title)}
      <p>Yazılar</p>
      <h1>${escapeHtml(post.title)}</h1>
      <p>${escapeHtml(post.intro)}</p>
      ${sections}
      <p><a href="/yazilar" title="Tüm yazılar">Tüm yazılar</a> · <a href="/profil" title="Profilini doldur">Profilini doldur</a> · <a href="/is-ilanlari" title="İş ilanları">İş ilanları</a></p>
    </main>`;
}

function legalBody(doc) {
  const sections = doc.sections.map((section) => (
    `<h2>${escapeHtml(section.title)}</h2>${section.paragraphs.map((paragraph) => `<p>${linkify(paragraph)}</p>`).join("")}`
  )).join("");
  return `
    <main>
      ${crumbHtml(`/${doc.slug}`, doc.title)}
      <p>${escapeHtml(doc.eyebrow)}</p>
      <h1>${escapeHtml(doc.title)}</h1>
      <p>${escapeHtml(doc.intro)}</p>
      ${sections}
    </main>`;
}

function simpleBody(path, title, description, extra = "") {
  return `
    <main>
      ${crumbHtml(path, title)}
      <h1>${escapeHtml(title)}</h1>
      <p>${escapeHtml(description)}</p>
      ${extra}
      <p><a href="/" title="İş ilanlarına bak">İş ilanlarına bak</a> · <a href="/yazilar" title="Yazılar">Yazılar</a></p>
    </main>`;
}

function notFoundBody() {
  return `
    <main>
      <p>İşin İş</p>
      <h1>Sayfa bulunamadı</h1>
      <p>Bu adreste bir sayfa yok. Meslek ve şehir seçerek iş ilanlarına bakabilir, yazılardan ilan okumayı öğrenebilirsin.</p>
      <p><a href="/" title="İş ilanlarına bak">İş ilanlarına bak</a> · <a href="/yazilar" title="İş arama yazıları">Yazılar</a></p>
    </main>`;
}

function bodyFor(pathname) {
  if (pathname === "/") return homeBody();
  const guide = guidePages.find((page) => page.path === pathname);
  if (guide) return guideBody(guide);
  if (pathname === "/yazilar") return blogIndexBody();
  if (pathname.startsWith("/yazilar/")) {
    const post = blogPosts.find((item) => item.slug === pathname.slice("/yazilar/".length));
    if (post) return blogPostBody(post);
  }
  const legal = legalDocs.find((doc) => `/${doc.slug}` === pathname);
  if (legal) return legalBody(legal);
  const seo = seoForPath(pathname);
  if (pathname === "/profil") {
    return simpleBody(pathname, "Bilgilerini kaydet", seo.description, "<p>Meslek, bölüm, şehir ve çalışma düzenini yaz. KPSS, ehliyet ve deneyimi sonra ekleyebilirsin. Üye olmadan da bir kez tarayabilirsin.</p>");
  }
  if (pathname === "/merkezi-atama") {
    return simpleBody(pathname, "KPSS merkezi atama kadroları", seo.description, "<p>KPSS-2026/3 Sağlık Bakanlığı sözleşmeli kadroları profilinle karşılaştırılır. Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır.</p>");
  }
  if (pathname === "/kayit") {
    return simpleBody(pathname, "Ücretsiz üye ol", seo.description);
  }
  if (pathname === "/giris") {
    return simpleBody(pathname, "Giriş yap", seo.description);
  }
  if (pathname === "/iletisim") {
    return simpleBody(pathname, "Bize ulaşın", seo.description, '<p>E-posta: <a href="mailto:isinis@isinis.com.tr" title="İşin İş e-posta">isinis@isinis.com.tr</a></p>');
  }
  return simpleBody(pathname, seo.title.replace(" | İşin İş", ""), seo.description);
}

function applyHead(template, seo, body) {
  const url = absoluteUrl(seo.path);
  const jsonLd = JSON.stringify({ "@context": "https://schema.org", "@graph": seo.jsonLd });
  let html = template;
  html = html.replace(/<title>[\s\S]*?<\/title>/, `<title>${escapeHtml(seo.title)}</title>`);
  html = html.replace(/<meta name="description" content="[^"]*">/, `<meta name="description" content="${escapeAttr(seo.description)}">`);
  html = html.replace(/<link rel="canonical" href="[^"]*">/, `<link rel="canonical" href="${escapeAttr(url)}">`);
  html = html.replace(/<link rel="alternate" hreflang="tr" href="[^"]*">/, `<link rel="alternate" hreflang="tr" href="${escapeAttr(url)}">`);
  html = html.replace(/<link rel="alternate" hreflang="x-default" href="[^"]*">/, `<link rel="alternate" hreflang="x-default" href="${escapeAttr(url)}">`);
  html = html.replace(/<meta property="og:type" content="[^"]*">/, `<meta property="og:type" content="${escapeAttr(seo.ogType)}">`);
  html = html.replace(/<meta property="og:title" content="[^"]*">/, `<meta property="og:title" content="${escapeAttr(seo.title)}">`);
  html = html.replace(/<meta property="og:description" content="[^"]*">/, `<meta property="og:description" content="${escapeAttr(seo.description)}">`);
  html = html.replace(/<meta property="og:url" content="[^"]*">/, `<meta property="og:url" content="${escapeAttr(url)}">`);
  html = html.replace(/<meta name="twitter:title" content="[^"]*">/, `<meta name="twitter:title" content="${escapeAttr(seo.title)}">`);
  html = html.replace(/<meta name="twitter:description" content="[^"]*">/, `<meta name="twitter:description" content="${escapeAttr(seo.description)}">`);
  if (!html.includes('name="robots"')) {
    html = html.replace("</title>", `</title>\n    <meta name="robots" content="${escapeAttr(seo.robots)}">`);
  } else {
    html = html.replace(/<meta name="robots" content="[^"]*">/, `<meta name="robots" content="${escapeAttr(seo.robots)}">`);
  }
  html = html.replace("</head>", `    <script type="application/ld+json" id="isinis-jsonld">${jsonLd}</script>\n  </head>`);
  html = html.replace('<div id="root"></div>', `<div id="root">${body ?? bodyFor(seo.path)}</div>`);
  return html;
}

function outputPath(route) {
  if (route === "/") return join(dist, "index.html");
  return join(dist, route.slice(1), "index.html");
}

async function writeRoute(template, route, article) {
  const seo = seoForPath(route, article);
  const html = applyHead(template, seo);
  const file = outputPath(route);
  await mkdir(dirname(file), { recursive: true });
  await writeFile(file, html);
}

async function writeSpecial(template, fileName, seo, body) {
  const html = applyHead(template, seo, body);
  await writeFile(join(dist, fileName), html);
}

function sitemapXml(paths) {
  const urls = paths.map((path) => {
    const priority = path === "/" ? "1.0" : path.startsWith("/yazilar/") || path.includes("ilan") || path.includes("kpss") ? "0.8" : "0.6";
    return `  <url><loc>${absoluteUrl(path)}</loc><lastmod>${LASTMOD}</lastmod><changefreq>weekly</changefreq><priority>${priority}</priority></url>`;
  }).join("\n");
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls}\n</urlset>\n`;
}

const template = await readFile(join(dist, "index.html"), "utf8");
await writeFile(join(dist, "app.html"), template);

const routes = [
  ...INDEXABLE_PATHS,
  ...blogPosts.map((post) => `/yazilar/${post.slug}`)
];

for (const route of routes) {
  await writeRoute(template, route);
}

const privateRoutes = [
  "/cv-analizi",
  "/calisma",
  "/hesap",
  "/sorgula",
  "/ilanlar",
  "/odeme",
  "/odeme/tamam",
  "/odeme/hata",
  "/sifremi-unuttum",
  "/sifre-yenile",
  "/eposta-dogrula",
  "/onay",
  "/cikis",
  "/sso/devam",
  "/yonetim",
  "/yonetim/uyeler",
  "/workflow"
];
for (const route of privateRoutes) {
  await writeRoute(template, route);
}

await writeSpecial(template, "404.html", {
  title: "Sayfa bulunamadı | İşin İş",
  description: "Bu adreste bir sayfa yok. İş ilanları için ana sayfadan meslek ve şehir seçebilirsin.",
  path: "/",
  robots: "noindex,follow",
  ogType: "website",
  jsonLd: seoForPath("/sayfa-bulunamadi").jsonLd
}, notFoundBody());
{
  const notFoundFile = join(dist, "404.html");
  let notFoundHtml = await readFile(notFoundFile, "utf8");
  notFoundHtml = notFoundHtml.replace(/\s*<link rel="canonical" href="[^"]*">/, "");
  notFoundHtml = notFoundHtml.replace(/\s*<link rel="alternate" hreflang="tr" href="[^"]*">/, "");
  notFoundHtml = notFoundHtml.replace(/\s*<link rel="alternate" hreflang="x-default" href="[^"]*">/, "");
  await writeFile(notFoundFile, notFoundHtml);
}
await writeSpecial(template, "app.html", {
  ...seoForPath("/"),
  title: "İşin İş",
  robots: "noindex,follow",
  path: "/"
}, "<main><p>İşin İş</p></main>");

const sitemap = sitemapXml(routes);
await writeFile(join(dist, "sitemap.xml"), sitemap);
await writeFile(join(root, "public", "sitemap.xml"), sitemap);

console.log(`Prerendered ${routes.length + privateRoutes.length} routes for ${SITE_NAME} (${SITE_URL}, ${OG_IMAGE}).`);
