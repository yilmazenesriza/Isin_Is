import { api } from "./api";
import { EMPTY_PROFILE, type JobSource, type Profile } from "./types";
import { ALL_WORKPLACES, parseWorkplaceModes, type WorkplaceMode } from "./workplace";

export const ALL_SOURCES: JobSource[] = [
  "KAMUILAN", "KARIYER_KAPISI", "RESMI_GAZETE", "CSB_YEREL", "ILAN_GOV", "ISKUR", "TUBITAK", "LINKEDIN", "KARIYER_NET"
];

const WORKPLACE_KEY = "isinis_start_workplaces";

export function saveStartWorkplaces(workplaces: WorkplaceMode[]) {
  sessionStorage.setItem(WORKPLACE_KEY, workplaces.join(","));
}

export function loadStartWorkplaces(): WorkplaceMode[] {
  return parseWorkplaceModes(sessionStorage.getItem(WORKPLACE_KEY));
}

export async function startShortSearch(occupation: string, city: string, workplaces: WorkplaceMode[], department = "") {
  const current = await api.profile().catch(() => EMPTY_PROFILE);
  const nextOccupation = occupation.trim();
  const occupations = [...(current.occupations ?? [])];
  if (nextOccupation && !occupations.some((item) => item.toLocaleLowerCase("tr") === nextOccupation.toLocaleLowerCase("tr"))) {
    occupations.unshift(nextOccupation);
  }
  const nextDepartment = department.trim();
  const profile: Profile = {
    ...EMPTY_PROFILE,
    ...current,
    city: city.trim(),
    department: nextDepartment || current.department,
    occupations: occupations.slice(0, 8)
  };
  await api.saveProfile(profile);
  saveStartWorkplaces(workplaces.length > 0 ? workplaces : ALL_WORKPLACES);
  return api.query(ALL_SOURCES, "", workplaces.length > 0 ? workplaces : ALL_WORKPLACES);
}
