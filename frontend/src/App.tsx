import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth";
import { MembershipGate } from "./components/MembershipGate";
import { Shell } from "./components/Shell";
import { ForgotPasswordPage } from "./pages/ForgotPasswordPage";
import { JobsPage } from "./pages/JobsPage";
import { MerkeziAtamaPage } from "./pages/MerkeziAtamaPage";
import { LoginPage } from "./pages/LoginPage";
import { LogoutPage } from "./pages/LogoutPage";
import { MatchPage } from "./pages/MatchPage";
import { ProfilePage } from "./pages/ProfilePage";
import { QueryPage } from "./pages/QueryPage";
import { RegisterPage } from "./pages/RegisterPage";
import { ResetPasswordPage } from "./pages/ResetPasswordPage";
import { VerifyEmailPage } from "./pages/VerifyEmailPage";
import { SsoContinuePage } from "./pages/SsoContinuePage";
import { ContactPage } from "./pages/ContactPage";
import { CvAnalysisPage } from "./pages/CvAnalysisPage";
import { WelcomePage } from "./pages/WelcomePage";
import { GuidePage } from "./pages/GuidePage";
import { NotFoundPage } from "./pages/NotFoundPage";
import { BlogIndexPage } from "./pages/BlogIndexPage";
import { BlogPostPage } from "./pages/BlogPostPage";
import { WorkflowPage } from "./pages/WorkflowPage";
import { CookieNotice } from "./components/CookieNotice";
import { SeoManager } from "./components/SeoManager";
import { AccountPage } from "./pages/AccountPage";
import { PaymentDonePage, PaymentFailPage, PaymentPage } from "./pages/PaymentPage";
import { AdminPage } from "./pages/AdminPage";
import { MembersPage } from "./pages/MembersPage";
import { ConsentPage } from "./pages/ConsentPage";
import { LegalPage } from "./pages/LegalPage";
import { aboutDoc, cookieDoc, deletionDoc, deliveryRefundDoc, distanceSalesDoc, kvkkDoc, privacyDoc, termsDoc } from "./legal";

function Home() {
  const { user, loading } = useAuth();
  if (loading) {
    return <div className="page"><p className="wait">Oturum kontrol ediliyor…</p></div>;
  }
  return user ? <Navigate to="/profil" replace /> : <WelcomePage />;
}

export function App() {
  return (
    <>
      <SeoManager />
      <Routes>
        <Route path="/giris" element={<LoginPage />} />
        <Route path="/kayit" element={<RegisterPage />} />
        <Route path="/sifremi-unuttum" element={<ForgotPasswordPage />} />
        <Route path="/sifre-yenile" element={<ResetPasswordPage />} />
        <Route path="/eposta-dogrula" element={<VerifyEmailPage />} />
        <Route path="/cikis" element={<LogoutPage />} />
        <Route path="/sso/devam" element={<SsoContinuePage />} />
        <Route path="/onay" element={<ConsentPage />} />
        <Route element={<Shell />}>
          <Route index element={<Home />} />
          <Route path="profil" element={<ProfilePage />} />
          <Route path="sorgula" element={<QueryPage />} />
          <Route path="ilanlar" element={<JobsPage />} />
          <Route path="merkezi-atama" element={<MerkeziAtamaPage />} />
          <Route path="ilanlar/:id" element={<MatchPage />} />
          <Route path="cv-analizi" element={<MembershipGate><CvAnalysisPage /></MembershipGate>} />
          <Route path="calisma" element={<MembershipGate><WorkflowPage /></MembershipGate>} />
          <Route path="workflow" element={<Navigate to="/calisma" replace />} />
          <Route path="iletisim" element={<ContactPage />} />
          <Route path="hakkimizda" element={<LegalPage doc={aboutDoc} />} />
          <Route path="yazilar" element={<BlogIndexPage />} />
          <Route path="yazilar/:slug" element={<BlogPostPage />} />
          <Route path="is-ilanlari" element={<GuidePage />} />
          <Route path="kamu-is-ilanlari" element={<GuidePage />} />
          <Route path="ozel-sektor-is-ilanlari" element={<GuidePage />} />
          <Route path="kpss-personel-alimi" element={<GuidePage />} />
          <Route path="part-time-is-ilanlari" element={<GuidePage />} />
          <Route path="uzaktan-is-ilanlari" element={<GuidePage />} />
          <Route path="hesap" element={<MembershipGate><AccountPage /></MembershipGate>} />
          <Route path="odeme" element={<MembershipGate><PaymentPage /></MembershipGate>} />
          <Route path="odeme/tamam" element={<MembershipGate><PaymentDonePage /></MembershipGate>} />
          <Route path="odeme/hata" element={<MembershipGate><PaymentFailPage /></MembershipGate>} />
          <Route path="yonetim" element={<MembershipGate><AdminPage /></MembershipGate>} />
          <Route path="yonetim/uyeler" element={<MembershipGate><MembersPage /></MembershipGate>} />
          <Route path="kvkk" element={<LegalPage doc={kvkkDoc} />} />
          <Route path="gizlilik" element={<LegalPage doc={privacyDoc} />} />
          <Route path="kosullar" element={<LegalPage doc={termsDoc} />} />
          <Route path="mesafeli-satis" element={<LegalPage doc={distanceSalesDoc} />} />
          <Route path="teslimat-iade" element={<LegalPage doc={deliveryRefundDoc} />} />
          <Route path="cerez" element={<LegalPage doc={cookieDoc} />} />
          <Route path="hesap-silme" element={<LegalPage doc={deletionDoc} />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Routes>
      <CookieNotice />
    </>
  );
}
