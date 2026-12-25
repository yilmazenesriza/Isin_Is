const GOOGLE_TAG_ID = "GTM-PPVF22TF";
const ADS_ID = "AW-18652712553";
const SIGNUP_CONVERSION = "AW-18652712553/CfnHCOf5j9MdEOmcp75F";
const SIGNUP_FLAG = "isinis_ads_signup";

type Gtag = (...args: unknown[]) => void;

declare global {
  interface Window {
    dataLayer?: unknown[];
    gtag?: Gtag;
  }
}

// gtag.js expects `arguments` objects inside dataLayer, not plain arrays.
function gtag(..._args: unknown[]) {
  window.dataLayer = window.dataLayer || [];
  // eslint-disable-next-line prefer-rest-params
  window.dataLayer.push(arguments);
}

export function initAds() {
  if (document.querySelector(`script[src*="id=${GOOGLE_TAG_ID}"]`)) return;
  window.gtag = gtag;
  gtag("js", new Date());
  gtag("config", GOOGLE_TAG_ID);
  gtag("config", ADS_ID);
  const script = document.createElement("script");
  script.async = true;
  script.src = `https://www.googletagmanager.com/gtag/js?id=${GOOGLE_TAG_ID}`;
  document.head.appendChild(script);
}

export function markSignupIntent() {
  sessionStorage.setItem(SIGNUP_FLAG, "1");
}

export function trackSignup() {
  (window.gtag ?? gtag)("event", "conversion", { send_to: SIGNUP_CONVERSION });
}

export function trackSignupIfPending() {
  if (sessionStorage.getItem(SIGNUP_FLAG) !== "1") return;
  sessionStorage.removeItem(SIGNUP_FLAG);
  trackSignup();
}
