import type { Match, Reason } from "../types";

const CORE_ORDER = ["BOLUM", "MESLEK", "KPSS", "EGITIM", "DENEYIM", "SEHIR", "YETENEK", "KELIME", "ENGELLI"];

function coreReasons(reasons: Reason[]): Reason[] {
  const picked: Reason[] = [];
  const seen = new Set<string>();
  for (const code of CORE_ORDER) {
    const hit = reasons.find((reason) => reason.code === code && !seen.has(code));
    if (hit) {
      picked.push(hit);
      seen.add(code);
    }
  }
  for (const reason of reasons) {
    if (reason.code === "KONTROL" || seen.has(reason.code)) continue;
    if (picked.length >= 6) break;
    picked.push(reason);
    seen.add(reason.code);
  }
  return picked;
}

function criterionName(reason: Reason): string {
  switch (reason.code) {
    case "BOLUM": return "Bölüm";
    case "MESLEK": return "Meslek";
    case "KPSS": return "KPSS";
    case "EGITIM": return "Öğrenim";
    case "DENEYIM": return "Deneyim";
    case "SEHIR": return "Şehir";
    case "YETENEK": return "Yetenek";
    case "KELIME": return "Kelime";
    case "ENGELLI": return "Engelli raporu";
    default: return reason.label;
  }
}

export function EvaluationPanel({ match, compact = false }: { match: Match; compact?: boolean }) {
  const kontrol = match.verdict === "KONTROL";
  const rows = coreReasons(match.reasons.filter((reason) => reason.code !== "KONTROL"));
  if (rows.length === 0) return null;

  return (
    <section className={`eval ${compact ? "compact" : ""}`}>
      <header className={kontrol ? "eval-head warn" : "eval-head ok"}>
        <span className="eval-mark">{kontrol ? "!" : "✓"}</span>
        <div>
          <strong>{kontrol ? "Bazı şartlar kontrol gerektiriyor" : "Profil şartları karşılanıyor"}</strong>
          {!compact && <p>Hangi şartı karşıladığını tek bakışta gör.</p>}
        </div>
      </header>
      <ul className="eval-rows">
        {rows.map((reason) => (
          <li key={reason.code + reason.detail}>
            <span className="eval-label">{criterionName(reason)}</span>
            <span className="eval-detail">{reason.detail}</span>
            <span className="eval-ok">Uygun</span>
          </li>
        ))}
      </ul>
      {!compact && (
        <p className="eval-note">Başvurmadan önce resmî ilanı kontrol et.</p>
      )}
    </section>
  );
}
