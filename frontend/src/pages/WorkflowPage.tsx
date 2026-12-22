import { useEffect } from "react";
import { workflowEnterUrl } from "../apps";

export function WorkflowPage() {
  useEffect(() => {
    window.location.replace(workflowEnterUrl("/"));
  }, []);

  return (
    <div className="page">
      <p className="wait">Kişisel çalışma ve iş takibi açılıyor…</p>
    </div>
  );
}
