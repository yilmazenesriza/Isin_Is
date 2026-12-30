// Hands the preference list left in www.isinis.com.tr storage to isinis.com.tr.
// The receiving side is frontend/src/merkeziList.ts.
(function () {
  var KEY = "isinis-merkezi-list";
  var SOURCE = "https://www.isinis.com.tr";
  var TARGET = "https://isinis.com.tr";

  function read() {
    var raw = window.localStorage.getItem(KEY);
    var parsed;
    try {
      parsed = raw ? JSON.parse(raw) : [];
    } catch (e) {
      parsed = [];
    }
    if (!Array.isArray(parsed)) return [];
    return parsed.filter(function (item) {
      return typeof item === "string" && /^\d{1,20}$/.test(item);
    }).slice(0, 100);
  }

  if (window.location.origin !== SOURCE) {
    if (window.parent === window) window.location.replace(TARGET + "/merkezi-atama");
    return;
  }

  var codes;
  try {
    codes = read();
  } catch (e) {
    codes = null;
  }

  if (window.parent === window) {
    document.getElementById("durum").textContent = codes && codes.length
      ? "www adresinde kalan tercih kodların: " + codes.join(", ")
      : "Bu tarayıcıda www adresine kayıtlı tercih listesi yok.";
    return;
  }
  if (!codes) return;

  window.addEventListener("message", function (event) {
    if (event.origin !== TARGET || event.source !== window.parent) return;
    if (!event.data || event.data.type !== "isinis-tercih-alindi") return;
    try {
      window.localStorage.removeItem(KEY);
    } catch (e) {
      return;
    }
    window.parent.postMessage({ type: "isinis-tercih-silindi" }, TARGET);
  });
  window.parent.postMessage({ type: "isinis-tercih-liste", codes: codes }, TARGET);
})();
