import { useEffect } from "react";
import { useLocation } from "react-router-dom";
import { blogPostBySlug } from "../blog";
import { applySeo, seoForPath } from "../seo";

export function SeoManager() {
  const location = useLocation();

  useEffect(() => {
    const slug = location.pathname.startsWith("/yazilar/")
      ? location.pathname.slice("/yazilar/".length)
      : undefined;
    const article = slug ? blogPostBySlug(slug) : undefined;
    applySeo(seoForPath(
      location.pathname,
      article
        ? { title: article.seoTitle, description: article.description, slug: article.slug }
        : undefined
    ));
  }, [location.pathname]);

  return null;
}
