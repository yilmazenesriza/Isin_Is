import { Link } from "react-router-dom";
import { blogPosts } from "../blog";

export function BlogIndexPage() {
  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">Yazılar</p>
          <h1>İş arama yazıları: ilan, KPSS ve başvuru</h1>
          <p className="lede">
            Bu yazılar iş arayanlar içindir. İş ilanı şartını, KPSS satırını, son başvuru tarihini, kamu ve özel kaynakları
            ve sahte duyuruları başvurmadan önce nasıl okuyacağını anlatır.
          </p>
        </div>
      </header>
      <div className="blog-list">
        {blogPosts.map((post) => (
          <article className="panel" key={post.slug}>
            <h2><Link to={`/yazilar/${post.slug}`}>{post.title}</Link></h2>
            <p>{post.intro}</p>
          </article>
        ))}
      </div>
    </div>
  );
}
