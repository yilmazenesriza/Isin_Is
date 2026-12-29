import { Link, useLocation } from "react-router-dom";
import { blogPostBySlug } from "../blog";
import { guideByPath } from "../guides";
import { seoForPath } from "../seo";

export function Breadcrumbs() {
  const { pathname } = useLocation();
  if (pathname === "/") return null;

  const crumbs = [{ to: "/", label: "Ana sayfa" }];
  if (pathname.startsWith("/yazilar/") && pathname !== "/yazilar") {
    crumbs.push({ to: "/yazilar", label: "Yazılar" });
    const post = blogPostBySlug(pathname.slice("/yazilar/".length));
    crumbs.push({ to: pathname, label: post?.title ?? "Yazı" });
  } else if (pathname.startsWith("/ilanlar/") && pathname !== "/ilanlar") {
    crumbs.push({ to: "/ilanlar", label: "Eşleşen ilanlar" });
    crumbs.push({ to: pathname, label: "İlan ayrıntısı" });
  } else if (pathname.startsWith("/yonetim/")) {
    crumbs.push({ to: "/yonetim", label: "Yönetim" });
    crumbs.push({ to: pathname, label: seoForPath(pathname).title.replace(" | İşin İş", "") });
  } else {
    const guide = guideByPath(pathname);
    const label = guide?.title ?? seoForPath(pathname).title.replace(" | İşin İş", "");
    crumbs.push({ to: pathname, label });
  }

  return (
    <nav className="crumbs" aria-label="Sayfa konumu">
      {crumbs.map((crumb, index) => (
        <span key={crumb.to}>
          {index > 0 ? " · " : ""}
          {index === crumbs.length - 1 ? <span>{crumb.label}</span> : <Link to={crumb.to}>{crumb.label}</Link>}
        </span>
      ))}
    </nav>
  );
}
