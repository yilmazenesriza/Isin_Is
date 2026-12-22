import { useEffect } from "react";
import { workflowLogoutUrl } from "../apps";
import { useAuth } from "../auth";

export function LogoutPage() {
  const { logout } = useAuth();

  useEffect(() => {
    logout().finally(() => {
      window.location.replace(workflowLogoutUrl());
    });
  }, [logout]);

  return <div className="page"><p className="wait">Çıkış yapılıyor…</p></div>;
}
