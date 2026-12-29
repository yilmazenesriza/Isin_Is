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

function homeBody() {
  return `
    <main>
      <p>İşin İş</p>
      <h1>Meslek ve şehre göre iş ilanlarını gör</h1>
      <p>Kamu ve özel iş ilanlarını meslek, şehir ve çalışma düzenine göre karşılaştır. Kayıt olmadan bir kez tarayabilirsin. Üyelik ücretsizdir, CV istenmez.</p>
      <p><a href="/is-ilanlari">İş ilanları</a> · <a href="/kamu-is-ilanlari">Kamu iş ilanları</a> · <a href="/ozel-sektor-is-ilanlari">Özel sektör iş ilanları</a> · <a href="/kpss-personel-alimi">KPSS personel alımı</a></p>
      <h2>Profilini yaz, ilanlar taransın</h2>
      <p>Karşılaştırma meslek, şehir ve çalışma düzeniyle başlar. KPSS, ehliyet ve deneyim ilanda geçiyorsa sonra eklenir.</p>
      <h2>Kamu ve özel kaynaklardaki açık pozisyonlar</h2>
      <p>Kariyer Kapısı, Kamu İlan, Resmî Gazete, İŞKUR, ilan.gov.tr, ÇŞB Yerel Yönetimler, TÜBİTAK Kariyer, LinkedIn ve Kariyer.net taranır. İşin İş bu sitelerin veya kurumların kendisi değildir.</p>
      <h2>Sık sorulanlar</h2>
      ${faqHtml(HOME_FAQS)}
      <p><a href="/yazilar">İş arama yazıları</a> · <a href="/kayit">Ücretsiz üye ol</a> · <a href="/profil">Profil yaz</a></p>
    </main>`;
}

function guideBody(page) {
  const sections = page.sections.map((section) => (
    `<h2>${escapeHtml(section.heading)}</h2>${section.paragraphs.map((paragraph) => `<p>${escapeHtml(paragraph)}</p>`).join("")}`
  )).join("");
  const related = page.related.map((item) => `<a href="${escapeAttr(item.to)}">${escapeHtml(item.label)}</a>`).join(" · ");
  return `
    <main>
      <p>${escapeHtml(page.eyebrow)}</p>
      <h1>${escapeHtml(page.title)}</h1>
      <p>${escapeHtml(page.intro)}</p>
      ${sections}
      <h2>Sık sorulanlar</h2>
      ${faqHtml(page.faqs)}
      <p>${related}</p>
      <p><a href="/">İş ilanlarına bak</a> · <a href="/kayit">Ücretsiz üye ol</a></p>
    </main>`;
}

function blogIndexBody() {
  const items = blogPosts.map((post) => (
    `<article><h2><a href="/yazilar/${escapeAttr(post.slug)}">${escapeHtml(post.title)}</a></h2><p>${escapeHtml(post.intro)}</p></article>`
  )).join("");
  return `
    <main>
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
      <p>Yazılar</p>
      <h1>${escapeHtml(post.title)}</h1>
      <p>${escapeHtml(post.intro)}</p>
      ${sections}
      <p><a href="/yazilar">Tüm yazılar</a> · <a href="/profil">Profilini doldur</a> · <a href="/is-ilanlari">İş ilanları</a></p>
    </main>`;
}

function legalBody(doc) {
  const sections = doc.sections.map((section) => (
    `<h2>${escapeHtml(section.title)}</h2>${section.paragraphs.map((paragraph) => `<p>${linkify(paragraph)}</p>`).join("")}`
  )).join("");
  return `
    <main>
      <p>${escapeHtml(doc.eyebrow)}</p>
      <h1>${escapeHtml(doc.title)}</h1>
      <p>${escapeHtml(doc.intro)}</p>
      ${sections}
    </main>`;
}

function simpleBody(title, description, extra = "") {
  return `
    <main>
      <h1>${escapeHtml(title)}</h1>
      <p>${escapeHtml(description)}</p>
      ${extra}
      <p><a href="/">İş ilanlarına bak</a> · <a href="/yazilar">Yazılar</a></p>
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
    return simpleBody("İlanları görmek için üç bilgi yeter", seo.description, "<p>Meslek, şehir ve çalışma düzenini yaz. KPSS, ehliyet ve deneyimi sonuçlardan sonra ekleyebilirsin.</p>");
  }
  if (pathname === "/merkezi-atama") {
    return simpleBody("KPSS merkezi atama kadroları", seo.description, "<p>KPSS-2026/3 Sağlık Bakanlığı sözleşmeli kadroları profilinle karşılaştırılır. Tercih ÖSYM Aday İşlemleri Sistemi’nde yapılır.</p>");
  }
  if (pathname === "/kayit") {
    return simpleBody("Ücretsiz üye ol", seo.description);
  }
  if (pathname === "/giris") {
    return simpleBody("Giriş yap", seo.description);
  }
  if (pathname === "/iletisim") {
    return simpleBody("Bize ulaşın", seo.description, '<p>E-posta: <a href="mailto:isinis@isinis.com.tr">isinis@isinis.com.tr</a></p>');
  }
  return simpleBody(seo.title.replace(" | İşin İş", ""), seo.description);
}

function applyHead(template, seo) {
  const url = absoluteUrl(seo.path);
  const jsonLd = JSON.stringify({ "@context": "https://schema.org", "@graph": seo.jsonLd });
  let html = template;
  html = html.replace(/<title>[\s\S]*?<\/title>/, `<title>${escapeHtml(seo.title)}</title>`);
  html = html.replace(/<meta name="description" content="[^"]*" \/>/, `<meta name="description" content="${escapeAttr(seo.description)}" />`);
  html = html.replace(/<link rel="canonical" href="[^"]*" \/>/, `<link rel="canonical" href="${escapeAttr(url)}" />`);
  html = html.replace(/<meta property="og:type" content="[^"]*" \/>/, `<meta property="og:type" content="${escapeAttr(seo.ogType)}" />`);
  html = html.replace(/<meta property="og:title" content="[^"]*" \/>/, `<meta property="og:title" content="${escapeAttr(seo.title)}" />`);
  html = html.replace(/<meta property="og:description" content="[^"]*" \/>/, `<meta property="og:description" content="${escapeAttr(seo.description)}" />`);
  html = html.replace(/<meta property="og:url" content="[^"]*" \/>/, `<meta property="og:url" content="${escapeAttr(url)}" />`);
  html = html.replace(/<meta name="twitter:title" content="[^"]*" \/>/, `<meta name="twitter:title" content="${escapeAttr(seo.title)}" />`);
  html = html.replace(/<meta name="twitter:description" content="[^"]*" \/>/, `<meta name="twitter:description" content="${escapeAttr(seo.description)}" />`);
  if (!html.includes('name="robots"')) {
    html = html.replace("</title>", `</title>\n    <meta name="robots" content="${escapeAttr(seo.robots)}" />`);
  } else {
    html = html.replace(/<meta name="robots" content="[^"]*" \/>/, `<meta name="robots" content="${escapeAttr(seo.robots)}" />`);
  }
  html = html.replace("</head>", `    <script type="application/ld+json" id="isinis-jsonld">${jsonLd}</script>\n  </head>`);
  html = html.replace('<div id="root"></div>', `<div id="root">${bodyFor(seo.path)}</div>`);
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

function sitemapXml(paths) {
  const urls = paths.map((path) => {
    const priority = path === "/" ? "1.0" : path.startsWith("/yazilar/") || path.includes("ilan") || path.includes("kpss") ? "0.8" : "0.6";
    return `  <url><loc>${absoluteUrl(path)}</loc><lastmod>${LASTMOD}</lastmod><changefreq>weekly</changefreq><priority>${priority}</priority></url>`;
  }).join("\n");
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls}\n</urlset>\n`;
}

const template = await readFile(join(dist, "index.html"), "utf8");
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
  "/sifremi-unuttum"
];
for (const route of privateRoutes) {
  await writeRoute(template, route);
}

const sitemap = sitemapXml(routes);
await writeFile(join(dist, "sitemap.xml"), sitemap);
await writeFile(join(root, "public", "sitemap.xml"), sitemap);

console.log(`Prerendered ${routes.length + privateRoutes.length} routes for ${SITE_NAME} (${SITE_URL}, ${OG_IMAGE}).`);
