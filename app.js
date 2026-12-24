const SUPPORTED_LANGS = ["tr", "en", "de", "es", "pt", "ru", "ar"];

const I18N = {
  tr: {
    nav_features: "Özellikler", nav_profiles: "Profiller", nav_engines: "Root & Shizuku", nav_portal: "🌟 Tüm Uygulamalar",
    hero_badge: "❄️ Android APK · Root & Rootsuz (Shizuku) · %100 Reklamsız",
    hero_title: "Arka Planı Dondur.<br />Pilini ve RAM'ini Geri Kazan.",
    hero_sub: "Freezer HaYTooL; kullanmadığın Android uygulamalarını tek dokunuşla dondurup tekrar açmanı sağlayan, 1×1 akıllı widget'lı, anlık profil kayıtlı ve sıfır telemetrili hafif Android aracıdır.",
    btn_download: "⬇️ APK İndir", btn_github: "💻 GitHub Reposu",
    trust_1: "🛡️ Sıfır Telemetri", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Dil Desteği",
    stage_live_title: "1×1 Akıllı Widget", stage_ram: "RAM Kullanımı", stage_battery: "Pil Tasarrufu",
    stage_frozen: "❄️ DONUK", stage_open: "🚀 AÇILDI",
    stage2_badge: "📸 ANLIK DÜZEN (SNAPSHOT) PROFILLERI", stage2_title: "Tek Dokunuşla Kesin Düzene Geç",
    stage2_desc: "Mevcut donuk ve aktif uygulama düzenini tek tıkla profil olarak kaydet. Profil widget'ına veya Hızlı Ayarlar karosuna dokunduğunda cihazın asla tersini yapmadan kesin olarak o düzene geçer.",
    stage2_notoggle: "Kesin Durum · Toggle Yok",
    prof_night: "🌙 Gece Modu", prof_work: "💼 Odak Modu", prof_game: "🎮 Oyun Modu",
    features_title: "Öne Çıkan Özellikler",
    f1_title: "1×1 Akıllı Widget'lar", f1_desc: "Seçtiğin uygulamanın ikonu ve adıyla ana ekrana 1×1 buton ekle. Donuksa açıp doğrudan başlatır, aktifse dondurur. Arkaplan rengi, saydamlık, yazı rengi ve buz efekti özelleştirilebilir.",
    f2_title: "Anlık Düzen (Snapshot) Profilleri", f2_desc: "O anki donuk ve aktif uygulama düzenini tek tıkla profil olarak kaydet, ikon seç ve ana ekrana profil widget'ı veya Hızlı Ayarlar karosu ekle.",
    f3_title: "Ekran Kapanınca Oto-Dondurma", f3_desc: "Widget'tan açtığın uygulamaları ekran kapandığında anında, 1 dk veya 5 dk sonra otomatik olarak yeniden dondurur.",
    f4_title: "JSON Yedek & Seri Widget Yükleme", f4_desc: "Tüm widget'larını, profillerini ve donuk uygulama listeni yerel JSON dosyasına yedekle; yeni cihazda widget'ları seri kuyrukla geri yükle.",
    f5_title: "Korumalı Uygulamalar & Çoklu Seçim", f5_desc: "Kritik uygulamalarını kilitleyip yanlışlıkla dondurulmasını engelle. Uzun basarak onlarca uygulamayı tek seferde dondur veya aç.",
    f6_title: "Canlı Senkronizasyon & A–Z Hızlı Erişim", f6_desc: "Harici uygulamalarla yapılan dondurmalarda widget'lar anında güncellenir. Kalıcı filtreler, boyut/tarih sıralaması ve A–Z harf çubuğu ile anında bul.",
    shots_title: "Uygulama Ekran Görüntüleri", shots_sub: "Android cihazdan alınmış gerçek ve güncel ekran görüntüleri. Büyütmek için herhangi birine dokunun.",
    shot_main: "Ana Ekran & Filtreler", shot_profiles: "Anlık Düzen Profilleri", shot_settings: "Ayarlar & 7 Dil", shot_backup: "JSON Yedekleme", shot_about: "Hakkında & Ekosistem",
    hf_real_badge: "✨ CANLI HYPERFRAMES VİTRİN", hf_real_title: "Gerçek Arayüz. Sıfır Süsleme.",
    hf_real_desc: "Telefondan alınan 5 gerçek ekran arasında geçiş yap. Her dokunuşta tarama geçişiyle uygulamanın tüm akışını keşfet.",
    engines_title: "Hem Rootlu Hem Rootsuz Cihazlar İçin",
    e1_desc: "Rootlu cihazlarda anında çalışır; Ayarlar içinde tek tıkla Root Test aracı içerir.",
    e2_desc: "Root olmadan Kablosuz Hata Ayıklama + Shizuku ile tam dondurma ve açma gücü.",
    e3_desc: "Kurumsal veya ADB üzerinden Device Owner tanımlı cihazlar için yerel sistem desteği.",
    footer_portal: "🌐 HaYTooL Portalı", footer_privacy: "Gizlilik Politikası", footer_terms: "Kullanım Şartları"
  },
  en: {
    nav_features: "Features", nav_profiles: "Profiles", nav_engines: "Root & Shizuku", nav_portal: "🌟 All Apps",
    hero_badge: "❄️ Android APK · Root & Non-Root (Shizuku) · 100% Ad-Free",
    hero_title: "Freeze Background Bloat.<br />Reclaim Battery &amp; RAM.",
    hero_sub: "Freezer HaYTooL is a lightweight, zero-telemetry Android app freezer with 1×1 smart widgets, snapshot profiles, screen-off auto re-freeze, and local JSON backup.",
    btn_download: "⬇️ Download APK", btn_github: "💻 GitHub Repository",
    trust_1: "🛡️ Zero Telemetry", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Languages",
    stage_live_title: "1×1 Smart Widget", stage_ram: "RAM Usage", stage_battery: "Battery Saved",
    stage_frozen: "❄️ FROZEN", stage_open: "🚀 LAUNCHED",
    stage2_badge: "📸 SNAPSHOT PROFILES", stage2_title: "Restore Exact State in One Tap",
    stage2_desc: "Save your current frozen and active apps as a snapshot profile. Tapping your Profile Widget or Quick Settings Tile always restores that exact layout — never toggles.",
    stage2_notoggle: "Exact State · Zero Toggle",
    prof_night: "🌙 Night Mode", prof_work: "💼 Focus Mode", prof_game: "🎮 Gaming Mode",
    features_title: "Key Features",
    f1_title: "1×1 Smart Widgets", f1_desc: "Pin a compact 1×1 button with the app's icon and name. Unfreezes & launches when frozen, freezes when active. Customize background color, opacity, text color, and frost effect.",
    f2_title: "Snapshot Profiles", f2_desc: "Capture your current frozen/active app layout in one tap, pick an icon, and apply it anytime from a Profile Widget or Quick Settings Tile — never toggles.",
    f3_title: "Screen-Off Auto Re-Freeze", f3_desc: "Automatically re-freezes apps launched via widget immediately, 1 min, or 5 min after turning off the screen.",
    f4_title: "JSON Backup & Batch Widget Restore", f4_desc: "Export widgets, profiles, and frozen apps to a local JSON file and batch-restore your home screen widgets rapidly.",
    f5_title: "Protected Apps & Multi-Select", f5_desc: "Lock critical apps against accidental freezing. Long-press to batch freeze or unfreeze dozens of apps at once.",
    f6_title: "Live Sync & A–Z Fast Index", f6_desc: "Widgets update live even when apps are frozen by external tools. Persistent filters, size/date sorting, and an A–Z index sidebar.",
    shots_title: "App Screenshots", shots_sub: "Real screenshots captured straight from an Android device. Tap any screen to zoom in.",
    shot_main: "Main Screen & Filters", shot_profiles: "Snapshot Profiles", shot_settings: "Settings & 7 Languages", shot_backup: "JSON Backup", shot_about: "About & Ecosystem",
    hf_real_badge: "✨ LIVE HYPERFRAMES SHOWCASE", hf_real_title: "Real App UI. Zero Fluff.",
    hf_real_desc: "Cycle smoothly through all 5 real screenshots captured from a physical Android device with interactive transitions.",
    engines_title: "Built for Both Root & Non-Root Phones",
    e1_desc: "Works out of the box on rooted phones with a built-in one-tap Root Test in Settings.",
    e2_desc: "Full freeze/unfreeze power without root using Wireless Debugging + Shizuku.",
    e3_desc: "Native Android DevicePolicyManager support for ADB Device Owner setups.",
    footer_portal: "🌐 HaYTooL Portal", footer_privacy: "Privacy Policy", footer_terms: "Terms of Use"
  }
};

// Fallback extra languages reuse EN stage labels while keeping localized core headings
["de", "es", "pt", "ru", "ar"].forEach(code => {
  I18N[code] = Object.assign({}, I18N.en);
});
I18N.de.hero_title = "Hintergrund-Apps einfrieren.<br />Akku &amp; RAM sparen.";
I18N.de.btn_download = "⬇️ APK herunterladen";
I18N.es.hero_title = "Congela apps en segundo plano.<br />Ahorra batería y RAM.";
I18N.es.btn_download = "⬇️ Descargar APK";
I18N.pt.hero_title = "Congele apps em segundo plano.<br />Economize bateria e RAM.";
I18N.pt.btn_download = "⬇️ Baixar APK";
I18N.ru.hero_title = "Заморозьте лишние приложения.<br />Сохраните батарею и RAM.";
I18N.ru.btn_download = "⬇️ Скачать APK";
I18N.ar.hero_title = "جمّد تطبيقات الخلفية.<br />وفّر البطارية والذاكرة.";
I18N.ar.btn_download = "⬇️ تحميل APK";

let currentLang = "tr";

function detectInitialLang() {
  const pathSeg = location.pathname.replace(/\/+$/, "").split("/").pop()?.toLowerCase();
  if (SUPPORTED_LANGS.includes(pathSeg)) return pathSeg;
  const queryLang = new URLSearchParams(location.search).get("lang")?.toLowerCase();
  if (SUPPORTED_LANGS.includes(queryLang)) return queryLang;
  const hashLang = location.hash.replace(/^#\/?/, "").toLowerCase();
  if (SUPPORTED_LANGS.includes(hashLang)) return hashLang;
  const stored = localStorage.getItem("freezer_site_lang");
  if (SUPPORTED_LANGS.includes(stored)) return stored;
  return navigator.language.toLowerCase().startsWith("tr") ? "tr" : "en";
}

function syncLangUrl(lang) {
  if (location.protocol === "http:" || location.protocol === "https:") {
    const cleanPath = location.pathname
      .replace(/\/index\.html$/i, "")
      .replace(new RegExp("/(" + SUPPORTED_LANGS.join("|") + ")/?$", "i"), "")
      .replace(/\/+$/, "");
    const nextUrl = `${cleanPath}/${lang}/`;
    if (location.pathname !== nextUrl) {
      history.replaceState(null, "", nextUrl);
    }
  } else if (location.hash !== `#${lang}`) {
    history.replaceState(null, "", `#${lang}`);
  }
}

function applyLang(lang, updateUrl = true) {
  currentLang = SUPPORTED_LANGS.includes(lang) ? lang : "en";
  const dict = I18N[currentLang] || I18N.en;
  document.documentElement.lang = currentLang;
  document.documentElement.dir = currentLang === "ar" ? "rtl" : "ltr";

  document.querySelectorAll("[data-i18n]").forEach(el => {
    const key = el.getAttribute("data-i18n");
    if (dict[key]) el.innerHTML = dict[key];
  });
  document.querySelectorAll(".lang-btn").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.lang === currentLang);
  });

  localStorage.setItem("freezer_site_lang", currentLang);
  if (updateUrl) syncLangUrl(currentLang);
  renderHeroStageState(heroIsFrozen);
  renderProfileStage(activeProfileKey, false);
}

// === LIVE .hf-stage 1: Hero Widget Freeze / Launch Cycle ===
let heroIsFrozen = true;
function renderHeroStageState(frozen) {
  const dict = I18N[currentLang] || I18N.en;
  const tile = document.getElementById("tileMain");
  const badge = document.getElementById("heroStateBadge");
  const ripple = document.getElementById("tileRipple");
  const ramVal = document.getElementById("ramValue");
  const ramBar = document.getElementById("ramBar");
  const batVal = document.getElementById("batValue");
  const batBar = document.getElementById("batBar");
  if (!tile || !badge) return;

  tile.classList.toggle("hf-tile-frozen", frozen);
  tile.classList.toggle("hf-tile-open", !frozen);
  tile.classList.add("hf-pulse");
  setTimeout(() => tile.classList.remove("hf-pulse"), 220);

  if (ripple) {
    ripple.classList.remove("fire");
    void ripple.offsetWidth;
    ripple.classList.add("fire");
  }

  badge.textContent = frozen ? dict.stage_frozen : dict.stage_open;
  badge.classList.toggle("is-open", !frozen);

  if (ramVal && ramBar) {
    ramVal.textContent = frozen ? "34%" : "68%";
    ramBar.style.width = frozen ? "34%" : "68%";
  }
  if (batVal && batBar) {
    batVal.textContent = frozen ? "+42%" : "+18%";
    batBar.style.width = frozen ? "86%" : "48%";
  }
}

setInterval(() => {
  heroIsFrozen = !heroIsFrozen;
  renderHeroStageState(heroIsFrozen);
}, 2800);

document.getElementById("tileMain")?.addEventListener("click", () => {
  heroIsFrozen = !heroIsFrozen;
  renderHeroStageState(heroIsFrozen);
});

// === LIVE .hf-stage 2: Snapshot Profile Switcher ===
const PROFILE_PRESETS = {
  night: [true, true, false, true, true, true],
  work:  [false, true, true, true, false, true],
  game:  [true, true, true, true, true, false]
};
const PROFILE_ORDER = ["night", "work", "game"];
let activeProfileKey = "night";

function renderProfileStage(key, animate = true) {
  activeProfileKey = key;
  const dict = I18N[currentLang] || I18N.en;
  const states = PROFILE_PRESETS[key] || PROFILE_PRESETS.night;
  const frozenCount = states.filter(Boolean).length;
  const activeCount = states.length - frozenCount;

  const chip = document.getElementById("activeProfileChip");
  const meta = document.getElementById("activeProfileMeta");
  const scan = document.getElementById("profileScan");
  if (chip) chip.textContent = dict["prof_" + key] || key;
  if (meta) meta.textContent = `${frozenCount} ❄️ · ${activeCount} ⚡`;

  if (animate && scan) {
    scan.classList.remove("sweep");
    void scan.offsetWidth;
    scan.classList.add("sweep");
  }

  document.querySelectorAll("#profileMatrix .hf-mini-app").forEach((el, idx) => {
    const isFrz = states[idx];
    el.classList.toggle("frozen", isFrz);
    el.classList.toggle("active", !isFrz);
    const iconEl = el.querySelector("i");
    if (iconEl) iconEl.textContent = isFrz ? "❄️" : "⚡";
  });

  document.querySelectorAll("#profileTabs .p-pill").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.profile === key);
  });
}

document.querySelectorAll("#profileTabs .p-pill").forEach(btn => {
  btn.addEventListener("click", () => renderProfileStage(btn.dataset.profile, true));
});

setInterval(() => {
  const nextIdx = (PROFILE_ORDER.indexOf(activeProfileKey) + 1) % PROFILE_ORDER.length;
  renderProfileStage(PROFILE_ORDER[nextIdx], true);
}, 3600);

// === THEME & INIT ===
function applyTheme(theme) {
  document.documentElement.setAttribute("data-theme", theme);
  const pfx = document.body.dataset.assetPrefix || "";
  const logoSrc = theme === "light" ? `${pfx}assets/logo-light.svg` : `${pfx}assets/logo-dark.svg`;
  const brandLogo = document.getElementById("brandLogo");
  if (brandLogo) brandLogo.src = logoSrc;
  const favicon = document.getElementById("siteFavicon");
  if (favicon) favicon.href = logoSrc;
  localStorage.setItem("freezer_site_theme", theme);
}

applyTheme(localStorage.getItem("freezer_site_theme") || "dark");
document.getElementById("themeToggle")?.addEventListener("click", () => {
  const cur = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
  applyTheme(cur);
});

applyLang(detectInitialLang(), true);
document.querySelectorAll(".lang-btn").forEach(btn => {
  btn.addEventListener("click", () => applyLang(btn.dataset.lang, true));
});

// === SCREENSHOTS LIGHTBOX ===
const shotLightbox = document.getElementById("shotLightbox");
const shotLightboxImg = document.getElementById("shotLightboxImg");
function closeLightbox() {
  if (!shotLightbox) return;
  shotLightbox.classList.remove("open");
  shotLightbox.setAttribute("aria-hidden", "true");
}
document.querySelectorAll(".shot-card").forEach(card => {
  card.addEventListener("click", () => {
    const img = card.querySelector("img");
    if (!img || !shotLightbox || !shotLightboxImg) return;
    shotLightboxImg.src = img.src;
    shotLightboxImg.alt = img.alt;
    shotLightbox.classList.add("open");
    shotLightbox.setAttribute("aria-hidden", "false");
  });
});
document.getElementById("shotLightboxClose")?.addEventListener("click", closeLightbox);
shotLightbox?.addEventListener("click", e => { if (e.target === shotLightbox) closeLightbox(); });
document.addEventListener("keydown", e => { if (e.key === "Escape") closeLightbox(); });

// === HYPERFRAMES REAL-SCREENSHOT 3D STAGE ===
const hfImgs = Array.from(document.querySelectorAll("#hfRealScreen img"));
const hfPills = Array.from(document.querySelectorAll("#hfScreenPills .hf-s-pill"));
const hfRealScan = document.getElementById("hfRealScan");
let hfRealIdx = 0;

function showHfScreen(idx, sweep = true) {
  if (!hfImgs.length) return;
  hfRealIdx = (idx + hfImgs.length) % hfImgs.length;
  hfImgs.forEach((img, i) => img.classList.toggle("active", i === hfRealIdx));
  hfPills.forEach((btn, i) => btn.classList.toggle("active", i === hfRealIdx));
  if (sweep && hfRealScan) {
    hfRealScan.classList.remove("sweep");
    void hfRealScan.offsetWidth;
    hfRealScan.classList.add("sweep");
  }
}

hfPills.forEach((btn, i) => {
  btn.addEventListener("click", () => showHfScreen(i, true));
});

if (hfImgs.length) {
  setInterval(() => showHfScreen(hfRealIdx + 1, true), 3800);
}
