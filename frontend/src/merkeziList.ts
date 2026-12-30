import { useEffect, useSyncExternalStore } from "react";
import { api } from "./api";
import type { MerkeziPreferences, MerkeziSavedCadre } from "./types";

const LIST_KEY = "isinis-merkezi-list";
const WWW_DONE_KEY = "isinis_www_tercih_checked";
const SITE_ORIGIN = "https://isinis.com.tr";
const WWW_ORIGIN = "https://www.isinis.com.tr";
const WWW_TIMEOUT_MS = 4000;

export interface MerkeziListState {
  /** Account e-mail, or null for a guest. */
  account: string | null;
  status: "loading" | "ready" | "error";
  codes: string[];
  saved: Record<string, MerkeziSavedCadre>;
  saving: boolean;
  merging: boolean;
  saveError: string;
  loadError: string;
  notice: string;
}

const initial: MerkeziListState = {
  account: null,
  status: "loading",
  codes: [],
  saved: {},
  saving: false,
  merging: false,
  saveError: "",
  loadError: "",
  notice: ""
};

let state = initial;
let revision = 0;
let confirmed: string[] = [];
let limit = 30;
let generation = 0;
let inflight: Promise<void> | null = null;
let wwwPull = false;
let loading: { account: string | null; done: Promise<void> } | null = null;
const listeners = new Set<() => void>();

function set(patch: Partial<MerkeziListState>) {
  state = { ...state, ...patch };
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

function same(a: string[], b: string[]) {
  return a.length === b.length && a.every((code, index) => code === b[index]);
}

function clean(value: unknown): string[] {
  if (!Array.isArray(value)) return [];
  return [...new Set(value.filter((item): item is string => typeof item === "string" && item.length > 0))];
}

function readLocal(): string[] {
  try {
    const raw = window.localStorage.getItem(LIST_KEY);
    return raw ? clean(JSON.parse(raw)) : [];
  } catch {
    return [];
  }
}

function writeLocal(codes: string[]): boolean {
  try {
    if (codes.length === 0) window.localStorage.removeItem(LIST_KEY);
    else window.localStorage.setItem(LIST_KEY, JSON.stringify(codes));
    return true;
  } catch {
    return false;
  }
}

function message(err: unknown, fallback: string) {
  return err instanceof Error && !(err instanceof TypeError) && err.message ? err.message : fallback;
}

function overflowText(skipped: string[]) {
  return skipped.length
    ? ` Liste ${limit} tercihle dolduğu için şu kodlar eklenemedi: ${skipped.join(", ")}.`
    : "";
}

/**
 * Moves a list left on www.isinis.com.tr into this origin's storage.
 * Resolves with the number of codes taken from there.
 */
function pullFromWww(room: (local: string[]) => number): Promise<{ added: number; skipped: string[] }> {
  const none = { added: 0, skipped: [] as string[] };
  try {
    if (window.location.origin !== SITE_ORIGIN || window.localStorage.getItem(WWW_DONE_KEY)) {
      return Promise.resolve(none);
    }
  } catch {
    return Promise.resolve(none);
  }
  return new Promise((resolve) => {
    const frame = document.createElement("iframe");
    frame.hidden = true;
    frame.tabIndex = -1;
    frame.setAttribute("aria-hidden", "true");
    frame.src = `${WWW_ORIGIN}/tercih-aktar/index.html`;
    let received = false;
    let result = none;

    const finish = () => {
      window.clearTimeout(timer);
      window.removeEventListener("message", onMessage);
      frame.remove();
      resolve(result);
    };
    const markDone = () => {
      try {
        window.localStorage.setItem(WWW_DONE_KEY, "1");
      } catch {
        // The check simply runs again next time.
      }
    };
    const onMessage = (event: MessageEvent) => {
      if (event.origin !== WWW_ORIGIN || event.source !== frame.contentWindow || !event.data) return;
      if (event.data.type === "isinis-tercih-silindi" && received) {
        markDone();
        finish();
        return;
      }
      if (event.data.type !== "isinis-tercih-liste" || received || !Array.isArray(event.data.codes)) return;
      received = true;
      if (event.data.codes.length === 0) {
        markDone();
        finish();
        return;
      }
      const local = readLocal();
      const fresh = clean(event.data.codes).filter((code) => /^\d{1,20}$/.test(code) && !local.includes(code));
      const space = Math.max(0, room(local));
      const taken = fresh.slice(0, space);
      if (!writeLocal([...local, ...taken])) {
        finish();
        return;
      }
      result = { added: taken.length, skipped: fresh.slice(space) };
      frame.contentWindow?.postMessage({ type: "isinis-tercih-alindi" }, WWW_ORIGIN);
    };
    const timer = window.setTimeout(finish, WWW_TIMEOUT_MS);
    window.addEventListener("message", onMessage);
    document.body.appendChild(frame);
  });
}

function adopt(view: MerkeziPreferences, patch: Partial<MerkeziListState> = {}) {
  revision = view.revision;
  confirmed = view.codes;
  const saved = { ...state.saved };
  for (const cadre of view.cadres) saved[cadre.code] = cadre;
  set({ codes: view.codes, saved, ...patch });
}

function joinNotice(...parts: string[]) {
  return parts.filter(Boolean).join(" ");
}

/** Sends browser-kept codes to the account and forgets them only after the server accepts. */
async function mergeLocal(account: string): Promise<{ view: MerkeziPreferences; notice: string } | null> {
  const local = readLocal().slice(0, 100);
  if (local.length === 0) return null;
  const view = await api.mergeMerkeziPreferences(account, local);
  writeLocal(readLocal().filter((code) => !local.includes(code)));
  let notice = "";
  if (view.added > 0 || view.skipped.length > 0) {
    notice = (view.added > 0
      ? `Bu tarayıcıdaki ${view.added} tercih hesabına aktarıldı.`
      : "Bu tarayıcıdaki tercihler aktarılamadı.") + overflowText(view.skipped);
  }
  return { view, notice };
}

async function recoverFromWww() {
  if (wwwPull) return;
  wwwPull = true;
  try {
    const found = await pullFromWww((local) => (state.account ? 100 - local.length : limit - local.length));
    if (found.added === 0 && found.skipped.length === 0) return;
    if (loading) await loading.done;
    if (state.status !== "ready") return;
    const account = state.account;
    if (!account) {
      const notice = `www.isinis.com.tr adresinde kalan ${found.added} tercih bu listeye taşındı.${overflowText(found.skipped)}`;
      set({ codes: readLocal(), notice });
      return;
    }
    while (inflight) await inflight;
    if (state.account !== account || state.saveError) return;
    const mine = generation;
    // Hold edits back while the merge runs so they build on the merged list.
    set({ saving: true, merging: true });
    inflight = (async () => {
      try {
        const merged = await mergeLocal(account);
        if (merged && mine === generation) adopt(merged.view, { notice: joinNotice(state.notice, merged.notice) });
      } catch {
        // The codes stay in this browser and move on the next visit.
      } finally {
        inflight = null;
        if (mine === generation) set({ saving: false, merging: false });
      }
    })();
    await inflight;
  } finally {
    wwwPull = false;
  }
}

async function load(account: string | null) {
  const mine = ++generation;
  set({ ...initial, account });
  revision = 0;
  confirmed = [];
  while (inflight) await inflight;
  if (mine !== generation) return;

  if (!account) {
    set({ status: "ready", codes: readLocal() });
    return;
  }
  try {
    const merged = await mergeLocal(account);
    const view = merged ? merged.view : await api.merkeziPreferences();
    if (view.account.toLowerCase() !== account.toLowerCase()) {
      throw new Error("Oturumdaki hesap değişti. Sayfayı yenile.");
    }
    if (mine !== generation) return;
    adopt(view, { status: "ready", notice: merged?.notice ?? "" });
  } catch (err) {
    if (mine !== generation) return;
    set({ status: "error", loadError: message(err, "Bağlantı kurulamadı.") });
  }
}

function startLoad(account: string | null) {
  if (loading && loading.account === account) return loading.done;
  const entry = {
    account,
    done: load(account).finally(() => {
      if (loading === entry) loading = null;
    })
  };
  loading = entry;
  void entry.done.then(() => {
    if (state.status === "ready") void recoverFromWww();
  });
  return entry.done;
}

async function flush() {
  const account = state.account;
  const mine = generation;
  if (!account) return;
  // After a failure the server may have stored the request, so send once more regardless.
  let force = Boolean(state.saveError);
  set({ saving: true, saveError: "" });
  try {
    while (mine === generation && (force || !same(state.codes, confirmed))) {
      force = false;
      const view = await api.saveMerkeziPreferences(account, state.codes, revision);
      if (mine !== generation) return;
      if (view.conflict) {
        adopt(view, {
          notice: "Listen başka bir sekmede veya cihazda değişmişti. Güncel liste gösteriliyor; son değişikliğini yeniden yapabilirsin."
        });
        return;
      }
      adopt(view, { codes: state.codes });
    }
  } catch (err) {
    if (mine === generation) set({ saveError: message(err, "Bağlantı kurulamadı.") });
  } finally {
    inflight = null;
    if (mine === generation) set({ saving: false });
  }
}

function save() {
  if (!inflight && (state.saveError || !same(state.codes, confirmed))) inflight = flush();
}

function update(change: (current: string[]) => string[]) {
  if (state.status !== "ready" || state.merging) return;
  if (!state.account) {
    const next = change(state.saveError ? state.codes : readLocal());
    const ok = writeLocal(next);
    set({ codes: next, saveError: ok ? "" : "Tarayıcı kaydı engelledi." });
    return;
  }
  const next = change(state.codes);
  if (same(next, state.codes)) return;
  set({ codes: next });
  save();
}

async function refresh() {
  const account = state.account;
  if (state.status !== "ready") return;
  if (!account) {
    if (!state.saveError) set({ codes: readLocal() });
    return;
  }
  if (inflight || state.saveError) return;
  const mine = generation;
  try {
    const view = await api.merkeziPreferences();
    if (mine !== generation || inflight || state.saveError) return;
    if (view.account.toLowerCase() !== account.toLowerCase()) return;
    if (view.revision > revision) adopt(view);
  } catch {
    // Keep showing the last known list.
  }
}

function retry() {
  if (state.status === "error") void startLoad(state.account);
  else if (state.account) save();
}

export function useMerkeziList(account: string | null, authLoading: boolean, max: number | undefined) {
  const snapshot = useSyncExternalStore(subscribe, () => state);
  const active = !authLoading && max !== undefined;

  useEffect(() => {
    if (!active || max === undefined) return;
    limit = max;
    // Keep pending or unsaved edits when the same member comes back to the page.
    if (account && state.account === account && state.status === "ready" && (inflight || state.saveError)) {
      save();
    } else {
      void startLoad(account);
    }
    const onStorage = (event: StorageEvent) => {
      if (event.key === LIST_KEY || event.key === null) void refresh();
    };
    const onVisible = () => {
      if (document.visibilityState === "visible") void refresh();
    };
    const onLeave = (event: BeforeUnloadEvent) => {
      if (state.account && state.saveError) event.preventDefault();
    };
    window.addEventListener("storage", onStorage);
    window.addEventListener("focus", onVisible);
    document.addEventListener("visibilitychange", onVisible);
    window.addEventListener("beforeunload", onLeave);
    return () => {
      window.removeEventListener("storage", onStorage);
      window.removeEventListener("focus", onVisible);
      document.removeEventListener("visibilitychange", onVisible);
      window.removeEventListener("beforeunload", onLeave);
    };
  }, [account, active, max]);

  const current = active && snapshot.account === account ? snapshot : initial;
  return { ...current, update, retry };
}
