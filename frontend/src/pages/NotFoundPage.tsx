import { Link } from "react-router-dom";

export function NotFoundPage() {
  return (
    <div className="page">
      <header className="mast slim">
        <div>
          <p className="eyebrow">İşin İş</p>
          <h1>Sayfa bulunamadı</h1>
          <p className="lede">Bu adreste bir sayfa yok. Meslek ve şehir seçerek iş ilanlarına bakabilir, yazılardan ilan okumayı öğrenebilirsin.</p>
        </div>
      </header>
      <div className="workflow-actions">
        <Link className="scan" to="/">İş ilanlarına bak</Link>
        <Link className="ghost" to="/yazilar">Yazılar</Link>
      </div>
    </div>
  );
}
