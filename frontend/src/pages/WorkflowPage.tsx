import { useEffect } from "react";
import { workflowEnterUrl } from "../apps";

const WORKFLOW_URL = (import.meta.env.VITE_WORKFLOW_URL || "http://localhost").replace(/\/$/, "");

function workflowIsLocal() {
  try {
    const host = new URL(WORKFLOW_URL).hostname;
    return host === "localhost" || host === "127.0.0.1";
  } catch {
    return true;
  }
}

export function WorkflowPage() {
  const publicSite = window.location.hostname !== "localhost" && window.location.hostname !== "127.0.0.1";
  const waiting = publicSite && workflowIsLocal();

  useEffect(() => {
    if (!waiting) {
      window.location.replace(workflowEnterUrl("/"));
    }
  }, [waiting]);

  return (
    <div className="page">
      <p className="wait">
        {waiting
          ? "Kişisel çalışma ve iş takibi bu sunucuda henüz açılmadı."
          : "Kişisel çalışma ve iş takibi açılıyor…"}
      </p>
    </div>
  );
}
