export type WorkplaceMode = "ONSITE" | "REMOTE" | "HYBRID";

export const ALL_WORKPLACES: WorkplaceMode[] = ["ONSITE", "REMOTE", "HYBRID"];

export const WORKPLACE_OPTIONS: { value: WorkplaceMode; label: string }[] = [
  { value: "ONSITE", label: "İş Yerinde" },
  { value: "REMOTE", label: "Uzaktan" },
  { value: "HYBRID", label: "Hibrit" }
];

export function parseWorkplaceModes(raw: string | null | undefined): WorkplaceMode[] {
  if (!raw) {
    return [...ALL_WORKPLACES];
  }
  const selected = raw.split(",")
    .map((item) => item.trim())
    .filter((item): item is WorkplaceMode => item === "ONSITE" || item === "REMOTE" || item === "HYBRID");
  return selected.length > 0 ? selected : [...ALL_WORKPLACES];
}

export function workplaceLabel(mode: string | null | undefined): string {
  return WORKPLACE_OPTIONS.find((option) => option.value === mode)?.label ?? "İş Yerinde";
}

export function workplaceSummary(raw: string | null | undefined): string {
  const selected = parseWorkplaceModes(raw);
  if (selected.length === ALL_WORKPLACES.length) {
    return "Tüm çalışma düzenleri";
  }
  return selected.map((mode) => workplaceLabel(mode)).join(", ");
}

function fold(value: string): string {
  return value.toLocaleLowerCase("tr")
    .replaceAll("ı", "i")
    .replaceAll("i̇", "i")
    .replaceAll("ş", "s")
    .replaceAll("ğ", "g")
    .replaceAll("ü", "u")
    .replaceAll("ö", "o")
    .replaceAll("ç", "c");
}

function containsAny(haystack: string, needles: string[]): boolean {
  return needles.some((needle) => haystack.includes(needle));
}

export function classifyWorkplace(job: {
  title: string;
  city: string | null;
  summary: string;
  workplaceMode?: string;
}): WorkplaceMode {
  if (job.workplaceMode === "ONSITE" || job.workplaceMode === "REMOTE" || job.workplaceMode === "HYBRID") {
    return job.workplaceMode;
  }
  const titleCity = fold(`${job.title}\n${job.city ?? ""}`);
  const summaryHead = fold(job.summary.slice(0, 120));
  const folded = fold(`${job.title}\n${job.city ?? ""}\n${job.summary}`);
  const hybrid = containsAny(folded, ["hibrit", "hybrid"]);
  const remote = containsAny(titleCity, ["uzaktan", "remote", "home office", "homeoffice", "evden calis", "work from home", "wfh"])
    || containsAny(summaryHead, ["uzaktan", "remote", "home office", "homeoffice", "evden calis", "work from home", "wfh"])
    || containsAny(folded, ["uzaktan calis", "uzaktan is", "remote work", "remote job", "remote position", "remote full-time", "remote full time", "work from home", "home office", "homeoffice", "evden calis"]);
  const onsite = containsAny(folded, ["is yerinde", "isyerinde", "ofisten", "on-site", "onsite", "yerinde calisma"]);
  if (hybrid || (remote && onsite)) {
    return "HYBRID";
  }
  if (remote) {
    return "REMOTE";
  }
  return "ONSITE";
}
