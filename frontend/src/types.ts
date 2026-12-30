export type Gender = "BELIRTILMEDI" | "KADIN" | "ERKEK";
export type EducationLevel = "LISE" | "ONLISANS" | "LISANS" | "YUKSEK_LISANS" | "DOKTORA";
export type Target = "KAMU" | "OZEL" | "HER_IKISI";
export type Sector = "KAMU" | "OZEL";
export type WorkplaceMode = "ONSITE" | "REMOTE" | "HYBRID";
export type JobSource =
  | "KAMUILAN"
  | "KARIYER_KAPISI"
  | "ILAN_GOV"
  | "ISKUR"
  | "LINKEDIN"
  | "KARIYER_NET"
  | "RESMI_GAZETE"
  | "CSB_YEREL"
  | "TUBITAK";

export interface Profile {
  id: number | null;
  fullName: string;
  birthDate: string | null;
  gender: Gender;
  city: string;
  preferredCities: string[];
  educationLevel: EducationLevel;
  department: string;
  university: string;
  graduationYear: number | null;
  kpssP1: number | null;
  kpssP2: number | null;
  kpssP3: number | null;
  kpssOnlisans: number | null;
  kpssOrtaogretim: number | null;
  experienceYears: number | null;
  experienceSummary: string;
  occupations: string[];
  osymNitelikCodes: string[];
  ydsScore: number | null;
  alesScore: number | null;
  /** null = bilinmiyor; [] = ehliyet yok; ["B"] = B sınıfı */
  licenses: string[] | null;
  skills: string[];
  keywords: string[];
  target: Target;
  disabilityReport: boolean;
  ready: boolean;
}

export interface Reason {
  code: string;
  label: string;
  detail: string;
}

export interface Job {
  id: number;
  source: JobSource;
  title: string;
  organization: string;
  city: string | null;
  url: string;
  publishedAt: string | null;
  deadline: string | null;
  summary: string;
  sector: Sector;
  municipality: boolean;
  workplaceMode?: WorkplaceMode;
}

export interface SourceLink {
  source: JobSource;
  url: string;
}

export interface Match {
  id: number;
  score: number;
  verdict: "UYGUN" | "KONTROL";
  fresh: boolean;
  createdAt: string;
  lastSeenAt: string;
  job: Job;
  reasons: Reason[];
  /** Aynı ilanın diğer kaynaklardaki sayfaları (KK + ilan.gov vb.) */
  publishedSources: SourceLink[];
}

export interface SourceReport {
  source: JobSource;
  status: string;
  fetched: number;
  matched: number;
  message: string;
}

export interface QueryRun {
  id: number;
  startedAt: string;
  finishedAt: string | null;
  status: string;
  newMatchCount: number;
  totalMatchCount: number;
  sources: SourceReport[];
  publishedWindow?: string;
  workplaceModes?: string;
}

export interface MerkeziReason {
  code: string;
  label: string;
  detail: string;
}

export interface MerkeziCadre {
  code: string;
  title: string;
  organization: string;
  city: string | null;
  quota: number;
  teskilat: string;
  employment: string;
  kpssType: string;
  nitelik: string[];
  nitelikText: string;
  note: string;
  verdict: "UYGUN" | "KONTROL";
  score: number;
  reasons: MerkeziReason[];
}

export interface MerkeziAtama {
  catalogReady: boolean;
  code: string;
  title: string;
  organization: string;
  preferenceStart: string;
  preferenceEnd: string;
  preferenceStartLabel: string;
  preferenceEndLabel: string;
  feeLabel: string;
  maxPreferences: number;
  guideUrl: string;
  applyUrl: string;
  announcementUrl: string;
  cadreCount: number;
  quotaTotal: number;
  profileReady: boolean;
  nitelikSelected: boolean;
  level: string;
  kpssType: string;
  uygunCount: number;
  kontrolCount: number;
  matchedCount: number;
  message: string;
  pendingGuideTitle: string;
  pendingGuideUrl: string;
  cadres: MerkeziCadre[];
}

export interface MerkeziSavedCadre {
  code: string;
  title: string;
  organization: string;
  city: string | null;
}

export interface MerkeziPreferences {
  account: string;
  codes: string[];
  revision: number;
  cadres: MerkeziSavedCadre[];
  conflict: boolean;
  added: number;
  skipped: string[];
}

export interface MerkeziNitelik {
  code: string;
  condition: string;
  programs: string[];
  levels: string[];
}

export const SOURCE_LABEL: Record<JobSource, string> = {
  KAMUILAN: "Kamu İlan",
  KARIYER_KAPISI: "Kariyer Kapısı",
  ILAN_GOV: "ilan.gov.tr",
  ISKUR: "İŞKUR",
  LINKEDIN: "LinkedIn",
  KARIYER_NET: "Kariyer.net",
  RESMI_GAZETE: "Resmî Gazete",
  CSB_YEREL: "ÇŞB Yerel Yönetimler",
  TUBITAK: "TÜBİTAK Kariyer"
};

export const EMPTY_PROFILE: Profile = {
  id: null,
  fullName: "",
  birthDate: null,
  gender: "BELIRTILMEDI",
  city: "",
  preferredCities: [],
  educationLevel: "LISANS",
  department: "",
  university: "",
  graduationYear: null,
  kpssP1: null,
  kpssP2: null,
  kpssP3: null,
  kpssOnlisans: null,
  kpssOrtaogretim: null,
  experienceYears: null,
  experienceSummary: "",
  occupations: [],
  osymNitelikCodes: [],
  ydsScore: null,
  alesScore: null,
  licenses: null,
  skills: [],
  keywords: [],
  target: "HER_IKISI",
  disabilityReport: false,
  ready: false
};
