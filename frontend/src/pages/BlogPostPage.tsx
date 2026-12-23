import { Link, useParams } from "react-router-dom";
import { blogPostBySlug, blogPosts } from "../blog";

export function BlogPostPage() {
  const { slug } = useParams();
  const post = blogPostBySlug(slug);

  if (!post) {
    return (
      <div className="page">
        <header className="mast slim">
          <div>
            <p className="eyebrow">Yazılar</p>
            <h1>Yazı bulunamadı</h1>
            <p className="lede">Bu adreste bir yazı yok. Listedeki yazılardan birini seçebilirsin.</p>
          </div>
        </header>
        <Link className="scan" to="/yazilar">Yazılara dön</Link>
      </div>
    );
  }

  return (
    <article className="page legal">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Yazılar</p>
          <h1>{post.title}</h1>
          <p className="lede">{post.intro}</p>
        </div>
      </header>
      {post.sections.map((section) => (
        <section className="panel" key={section.heading}>
          <h2>{section.heading}</h2>
          {section.paragraphs.map((paragraph) => (
            <p key={paragraph}>{paragraph}</p>
          ))}
        </section>
      ))}
      <div className="workflow-actions">
        <Link className="scan" to="/profil">Profilini doldur</Link>
        <Link className="ghost" to="/kayit">Ücretsiz üye ol</Link>
      </div>
      <p className="quiet legal-nav">
        <Link to="/yazilar">Tüm yazılar</Link>
        {blogPosts.filter((item) => item.slug !== post.slug).slice(0, 2).map((item) => (
          <span key={item.slug}>
            {" · "}
            <Link to={`/yazilar/${item.slug}`}>{item.title}</Link>
          </span>
        ))}
      </p>
    </article>
  );
}
