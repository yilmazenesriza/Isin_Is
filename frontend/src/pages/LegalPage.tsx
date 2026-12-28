import { Link } from "react-router-dom";
import { LEGAL_UPDATED, legalDocs, type LegalDoc } from "../legal";

function linkify(text: string) {
  return text.split(/(https?:\/\/[^\s]+)/g).map((part, index) => (
    /^https?:\/\//.test(part)
      ? <a key={`${part}-${index}`} href={part} target="_blank" rel="noreferrer">{part}</a>
      : part
  ));
}

export function LegalPage({ doc }: { doc: LegalDoc }) {
  return (
    <article className="page legal">
      <header className="mast slim">
        <div>
          <p className="eyebrow">{doc.eyebrow}</p>
          <h1>{doc.title}</h1>
          <p className="lede">{doc.intro}</p>
          <p className="quiet">Son güncelleme: {LEGAL_UPDATED}</p>
        </div>
      </header>
      {doc.sections.map((section) => (
        <section className="panel" key={section.title}>
          <h2>{section.title}</h2>
          {section.paragraphs.map((paragraph) => (
            <p key={paragraph}>{linkify(paragraph)}</p>
          ))}
          {section.table && (
            <div className="legal-table-wrap">
              <table className="legal-table">
                <thead>
                  <tr>
                    {section.table.headers.map((header) => <th key={header}>{header}</th>)}
                  </tr>
                </thead>
                <tbody>
                  {section.table.rows.map((row) => (
                    <tr key={row[0]}>
                      {row.map((cell) => <td key={cell}>{cell}</td>)}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      ))}
      <p className="quiet legal-nav">
        {legalDocs.map((item, index) => (
          <span key={item.slug}>
            {index > 0 ? " · " : ""}
            {item.slug === doc.slug ? item.title : <Link to={`/${item.slug}`}>{item.title}</Link>}
          </span>
        ))}
      </p>
    </article>
  );
}
