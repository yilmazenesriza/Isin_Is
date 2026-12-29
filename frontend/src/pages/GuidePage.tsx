import { Link, useLocation } from "react-router-dom";
import { StartSearch } from "../components/StartSearch";
import { guideByPath } from "../guides";

export function GuidePage() {
  const { pathname } = useLocation();
  const page = guideByPath(pathname);

  if (!page) {
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">İş ilanları</p>
            <h1>Sayfa bulunamadı</h1>
            <p className="lede">Bu adreste bir rehber yok. Meslek ve şehir seçerek iş ilanlarına bakabilirsin.</p>
          </div>
        </header>
        <Link className="scan" to="/">İş ilanlarına bak</Link>
      </div>
    );
  }

  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">{page.eyebrow}</p>
          <h1>{page.title}</h1>
          <p className="lede">{page.intro}</p>
        </div>
      </header>

      <StartSearch compact />

      {page.sections.map((section) => (
        <section className="guide" key={section.heading}>
          <h2>{section.heading}</h2>
          <div className="panel">
            {section.paragraphs.map((paragraph) => (
              <p key={paragraph}>{paragraph}</p>
            ))}
          </div>
        </section>
      ))}

      <section className="guide">
        <h2>Sık sorulanlar</h2>
        <div className="panel">
          {page.faqs.map((faq) => (
            <div key={faq.question}>
              <h3>{faq.question}</h3>
              <p>{faq.answer}</p>
            </div>
          ))}
        </div>
      </section>

      <div className="workflow-actions">
        <Link className="scan" to="/kayit">Ücretsiz üye ol</Link>
        <Link className="ghost" to="/yazilar">Yazıları oku</Link>
      </div>
      <p className="quiet legal-nav">
        {page.related.map((item, index) => (
          <span key={item.to}>
            {index > 0 ? " · " : ""}
            <Link to={item.to}>{item.label}</Link>
          </span>
        ))}
      </p>
    </div>
  );
}
