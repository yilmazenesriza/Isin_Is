import { Route, Routes } from "react-router-dom";
import { RequireAuth } from "./auth";
import { Shell } from "./components/Shell";
import { JobsPage } from "./pages/JobsPage";
import { LoginPage } from "./pages/LoginPage";
import { MatchPage } from "./pages/MatchPage";
import { ProfilePage } from "./pages/ProfilePage";
import { QueryPage } from "./pages/QueryPage";
import { RegisterPage } from "./pages/RegisterPage";

export function App() {
  return (
    <Routes>
      <Route path="/giris" element={<LoginPage />} />
      <Route path="/kayit" element={<RegisterPage />} />
      <Route element={<RequireAuth />}>
        <Route element={<Shell />}>
          <Route index element={<ProfilePage />} />
          <Route path="sorgula" element={<QueryPage />} />
          <Route path="ilanlar" element={<JobsPage />} />
          <Route path="ilanlar/:id" element={<MatchPage />} />
        </Route>
      </Route>
    </Routes>
  );
}
