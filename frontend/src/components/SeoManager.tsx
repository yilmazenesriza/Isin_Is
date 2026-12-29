import { useEffect } from "react";
import { useLocation } from "react-router-dom";
import { applySeo, seoForPath } from "../seo";

export function SeoManager() {
  const location = useLocation();

  useEffect(() => {
    applySeo(seoForPath(location.pathname));
  }, [location.pathname]);

  return null;
}
