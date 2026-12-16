import { Route, Routes } from "react-router-dom";
import { Shell } from "./components/Shell";
import { JobsPage } from "./pages/JobsPage";
import { MatchPage } from "./pages/MatchPage";
import { ProfilePage } from "./pages/ProfilePage";
import { QueryPage } from "./pages/QueryPage";

export function App() {
  return (
    <Routes>
      <Route element={<Shell />}>
        <Route index element={<ProfilePage />} />
        <Route path="sorgula" element={<QueryPage />} />
        <Route path="ilanlar" element={<JobsPage />} />
        <Route path="ilanlar/:id" element={<MatchPage />} />
      </Route>
    </Routes>
  );
}
