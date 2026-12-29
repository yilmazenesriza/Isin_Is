import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";

const KEY = "isinis_cookie_notice";

export function CookieNotice() {
  const [hidden, setHidden] = useState(() => localStorage.getItem(KEY) === "1");
  const box = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (hidden) {
      document.documentElement.style.removeProperty("--cookie-offset");
      return;
    }
    const update = () => {
      const height = box.current?.offsetHeight ?? 0;
      document.documentElement.style.setProperty("--cookie-offset", `${height + 24}px`);
    };
    update();
    window.addEventListener("resize", update);
    return () => {
      window.removeEventListener("resize", update);
      document.documentElement.style.removeProperty("--cookie-offset");
    };
  }, [hidden]);

  if (hidden) return null;
  return (
    <div className="cookie-notice" role="dialog" aria-label="Çerez bildirimi" ref={box}>
      <p>
        Oturum ve kayıtsız tek sorgu için zorunlu çerez kullanılır. Google Ads kayıt dönüşümünü ölçmek, Google AdSense de reklam göstermek için çerez kullanabilir. Ayrıntı: <Link to="/cerez">Çerez politikası</Link>
        {" · "}
        <Link to="/kvkk">KVKK</Link>
      </p>
      <button
        className="scan compact"
        type="button"
        onClick={() => {
          localStorage.setItem(KEY, "1");
          setHidden(true);
        }}
      >
        Anladım
      </button>
    </div>
  );
}
