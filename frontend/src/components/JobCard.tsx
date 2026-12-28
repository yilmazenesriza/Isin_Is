import { Link } from "react-router-dom";
import { daysLeft } from "../days";
import { openUrl } from "../links";
import { SOURCE_LABEL, type Match, type Reason, type SourceLink } from "../types";
import { classifyWorkplace, workplaceLabel } from "../workplace";

function previewReasons(reasons: Reason[]): Reason[] {
  const preferred = ["BOLUM", "MESLEK", "KPSS", "EGITIM", "YETENEK", "ENGELLI"];
  const out: Reason[] = [];
  const usedCodes = new Set<string>();
  const usedLabels = new Set<string>();
  const take = (reason: Reason) => {
    const label = reason.label.trim().toLocaleLowerCase("tr");
    if (usedCodes.has(reason.code) || usedLabels.has(label)) return false;
    usedCodes.add(reason.code);
    usedLabels.add(label);
    out.push(reason);
    return true;
  };
  for (const code of preferred) {
    const hit = reasons.find((reason) => reason.code === code);
    if (hit) take(hit);
    if (out.length >= 3) return out;
  }
  for (const reason of reasons) {
    if (reason.code === "KONTROL") continue;
    take(reason);
    if (out.length >= 3) break;
  }
  return out;
}

function sourceLinks(match: Match): SourceLink[] {
  const links = match.publishedSources?.filter((item) => item.url) ?? [];
  if (links.length > 0) return links;
  if (match.job.url) return [{ source: match.job.source, url: match.job.url }];
  return [];
}

export function JobCard({ match }: { match: Match }) {
  const left = daysLeft(match.job.deadline);
  const kontrol = match.verdict === "KONTROL";
  const rows = previewReasons(match.reasons);
  const places = sourceLinks(match);
  const primaryUrl = places[0]?.url || match.job.url;
  return (
    <article className="card">
      <div>
        <div className="meta">
          <span className={kontrol ? "pill warn" : "pill ok"}>{kontrol ? "Kontrol gerekli" : "Uygun"}</span>
          {places.length > 1 ? (
            places.map((place) => (
              <span key={place.source} className="pill">{SOURCE_LABEL[place.source]}</span>
            ))
          ) : (
            <span className="pill">{SOURCE_LABEL[match.job.source]}</span>
          )}
          {match.job.municipality && <span className="pill">Belediye</span>}
          {match.job.city && <span className="quiet">{match.job.city}</span>}
          <span className="quiet">{workplaceLabel(classifyWorkplace(match.job))}</span>
          {left && <span className={left === "Süresi geçti" ? "quiet late" : "quiet"}>{left}</span>}
        </div>
        <h3>
          <Link to={`/ilanlar/${match.id}`}>{match.job.title}</Link>
        </h3>
        <p className="org">{match.job.organization || "Kurum belirtilmemiş"}</p>
        {rows.length > 0 && (
          <div className="why-mini">
            <p className="why-title">Neden uygun?</p>
            <ul className="eval-rows mini">
              {rows.map((reason) => (
                <li key={reason.code}>
                  <span className="eval-label">{criterionName(reason)}</span>
                  <span className="eval-detail">{shortDetail(reason)}</span>
                  <span className="eval-ok">Uygun</span>
                </li>
              ))}
            </ul>
          </div>
        )}
        {places.length > 1 && (
          <div className="published-places">
            <p className="why-title">Yayımlandığı yer</p>
            <div className="place-links">
              {places.map((place) => (
                <a key={place.source} href={openUrl(place.url)} target="_blank" rel="noreferrer">
                  {SOURCE_LABEL[place.source]}
                </a>
              ))}
            </div>
          </div>
        )}
      </div>
      {primaryUrl && (
        <a className="ghost" href={openUrl(primaryUrl)} target="_blank" rel="noreferrer">Kaynakta aç</a>
      )}
    </article>
  );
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

function shortDetail(reason: Reason): string {
  if (reason.code === "BOLUM") return "Bölümün kabul ediliyor";
  if (reason.code === "MESLEK") return `«${reason.label}» ile örtüşüyor`;
  if (reason.code === "KPSS") return reason.detail;
  if (reason.code === "EGITIM") return "Öğrenim düzeyin uyuyor";
  if (reason.code === "YETENEK") return `«${reason.label}» geçiyor`;
  return reason.detail.length > 72 ? reason.detail.slice(0, 70) + "…" : reason.detail;
}
