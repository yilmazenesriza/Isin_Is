import type { ReactNode } from "react";
import { Link } from "react-router-dom";

export function Notice({
  tone = "warn",
  title,
  children,
  actionTo,
  actionLabel
}: {
  tone?: "warn" | "error" | "ok";
  title?: string;
  children: ReactNode;
  actionTo?: string;
  actionLabel?: string;
}) {
  return (
    <div className={`notice ${tone}`} role="status">
      <span className="notice-mark" aria-hidden="true">{tone === "ok" ? "✓" : "!"}</span>
      <div className="notice-body">
        {title ? <strong>{title}</strong> : null}
        <p>{children}</p>
        {actionTo && actionLabel ? <Link className="scan compact" to={actionTo}>{actionLabel}</Link> : null}
      </div>
    </div>
  );
}
