import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { workflowJobUrl } from "../apps";
import { api } from "../api";
import { EvaluationPanel } from "../components/EvaluationPanel";
import { daysLeft } from "../days";
import { openUrl } from "../links";
import { SOURCE_LABEL, type Match, type SourceLink } from "../types";
import { classifyWorkplace, workplaceLabel } from "../workplace";

function format(date: string | null) {
  if (!date) return "—";
  return new Date(date).toLocaleDateString("tr-TR");
}

function sourceLinks(match: Match): SourceLink[] {
  const links = match.publishedSources?.filter((item) => item.url) ?? [];
  if (links.length > 0) return links;
  if (match.job.url) return [{ source: match.job.source, url: match.job.url }];
  return [];
}

export function MatchPage() {
  const { id } = useParams();
  const [match, setMatch] = useState<Match | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!id) return;
    api.match(id).then(setMatch).catch((err: Error) => setError(err.message));
  }, [id]);

  if (error) return <div className="page"><p className="banner">{error}</p></div>;
  if (!match) return <div className="page"><p className="wait">Kayıt açılıyor…</p></div>;

  const places = sourceLinks(match);
  const primaryUrl = places[0]?.url || match.job.url;

  return (
    <div className="page">
      <Link className="back" to="/ilanlar">İlanlara dön</Link>
      <header className="mast slim">
        <div>
          <p className="eyebrow">
            {places.length > 1
              ? places.map((place) => SOURCE_LABEL[place.source]).join(" · ")
              : SOURCE_LABEL[match.job.source]}
            {" · "}
            {match.job.sector === "KAMU" ? "Kamu" : "Özel"}
          </p>
          <h1>{match.job.title}</h1>
          <p className="org">{match.job.organization}</p>
        </div>
        <span className={`pill big-pill ${match.verdict === "KONTROL" ? "warn" : "ok"}`}>
          {match.verdict === "KONTROL" ? "Kontrol gerekli" : "Uygun"} · {match.score}
        </span>
      </header>
      <dl className="facts">
        <div><dt>Şehir</dt><dd>{match.job.city || "Belirtilmemiş"}</dd></div>
        <div><dt>Çalışma düzeni</dt><dd>{workplaceLabel(classifyWorkplace(match.job))}</dd></div>
        <div><dt>Yayın</dt><dd>{format(match.job.publishedAt)}</dd></div>
        <div><dt>Son başvuru</dt><dd>{format(match.job.deadline)}</dd></div>
        <div><dt>Kalan süre</dt><dd>{daysLeft(match.job.deadline) || "Tarih yok"}</dd></div>
      </dl>
      {places.length > 1 && (
        <section className="published-places detail">
          <p className="why-title">Yayımlandığı yer</p>
          <div className="place-links">
            {places.map((place) => (
              <a key={place.source} href={openUrl(place.url)} target="_blank" rel="noreferrer">
                {SOURCE_LABEL[place.source]}
              </a>
            ))}
          </div>
        </section>
      )}
      <EvaluationPanel match={match} />
      <div className="match-actions">
        {primaryUrl && (
          <a className="scan out" href={openUrl(primaryUrl)} target="_blank" rel="noreferrer">Kaynakta aç</a>
        )}
        <a
          className="ghost"
          href={workflowJobUrl({
            organization: match.job.organization,
            title: match.job.title,
            city: match.job.city,
            url: primaryUrl,
            score: match.score
          })}
        >
          Başvuru olarak ekle
        </a>
      </div>
      <p className="quiet">Bu sonuç otomatik eşleştirmedir; başvuru kararı değildir. İtiraz için ilan bağlantısını <a href="mailto:isinis@isinis.com.tr?subject=Eşleşme%20itirazı">isinis@isinis.com.tr</a> adresine yazabilirsin. Ayrıntı: <a href="/kvkk">KVKK</a>.</p>
    </div>
  );
}
