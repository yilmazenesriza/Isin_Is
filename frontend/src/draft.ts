import { api } from "./api";
import { EMPTY_PROFILE, type Profile } from "./types";

const KEY = "isinis_profile_draft";

export function loadProfileDraft(): Profile | null {
  const raw = sessionStorage.getItem(KEY);
  if (!raw) return null;
  try {
    return { ...EMPTY_PROFILE, ...JSON.parse(raw) as Profile, id: null, ready: false, gender: "BELIRTILMEDI" };
  } catch {
    return null;
  }
}

export function saveProfileDraft(profile: Profile) {
  sessionStorage.setItem(KEY, JSON.stringify({ ...profile, id: null, ready: false, gender: "BELIRTILMEDI" }));
}

export function profileHasSignal(profile: Profile) {
  return Boolean(
    profile.fullName.trim()
    || profile.city.trim()
    || profile.department.trim()
    || profile.experienceSummary.trim()
    || (profile.occupations?.length ?? 0) > 0
    || (profile.osymNitelikCodes?.length ?? 0) > 0
    || (profile.skills?.length ?? 0) > 0
    || (profile.keywords?.length ?? 0) > 0
    || profile.kpssP1 != null
    || profile.kpssP2 != null
    || profile.kpssP3 != null
  );
}

export async function applyProfileDraft() {
  const draft = loadProfileDraft();
  if (!draft || !profileHasSignal(draft)) {
    sessionStorage.removeItem(KEY);
    return;
  }
  const current = await api.profile();
  if (current.ready) {
    sessionStorage.removeItem(KEY);
    return;
  }
  await api.saveProfile({ ...current, ...draft, id: current.id });
  sessionStorage.removeItem(KEY);
}
