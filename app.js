const SUPPORTED_LANGS = ["tr", "en", "de", "es", "pt", "ru", "ar"];

const I18N = {
  tr: {
    nav_features: "Özellikler", nav_video: "Tanıtım", nav_engines: "Root & Shizuku", nav_portal: "🌟 Tüm Uygulamalar",
    hero_badge: "❄️ Android APK · Root & Rootsuz (Shizuku) · %100 Reklamsız",
    hero_title: "Arka Planı Dondur.<br />Pilini ve RAM'ini Geri Kazan.",
    hero_sub: "Freezer HaYTooL; kullanmadığın Android uygulamalarını tek dokunuşla dondurup tekrar açmanı sağlayan, 1×1 akıllı widget'lı, anlık profil kayıtlı ve sıfır telemetrili hafif Android aracıdır.",
    btn_download: "⬇️ APK İndir", btn_github: "💻 GitHub Reposu",
    trust_1: "🛡️ Sıfır Telemetri", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Dil Desteği", trust_4: "📦 Yerel JSON Yedek",
    video_title: "Tanıtım Videosu",
    features_title: "Öne Çıkan Özellikler",
    f1_title: "1×1 Akıllı Widget'lar", f1_desc: "Seçtiğin uygulamanın ikonu ve adıyla ana ekrana 1×1 buton ekle. Donuksa açıp doğrudan başlatır, aktifse dondurur. Arkaplan rengi, saydamlık, yazı rengi ve buz efekti özelleştirilebilir.",
    f2_title: "Anlık Düzen (Snapshot) Profilleri", f2_desc: "O anki donuk ve aktif uygulama düzenini tek tıkla profil olarak kaydet, ikon seç ve ana ekrana profil widget'ı veya Hızlı Ayarlar karosu ekle.",
    f3_title: "Ekran Kapanınca Oto-Dondurma", f3_desc: "Widget'tan açtığın uygulamaları ekran kapandığında anında, 1 dk veya 5 dk sonra otomatik olarak yeniden dondurur.",
    f4_title: "JSON Yedek & Seri Widget Yükleme", f4_desc: "Tüm widget'larını, profillerini ve donuk uygulama listeni yerel JSON dosyasına yedekle; yeni cihazda widget'ları seri kuyrukla geri yükle.",
    f5_title: "Korumalı Uygulamalar & Çoklu Seçim", f5_desc: "Kritik uygulamalarını kilitleyip yanlışlıkla dondurulmasını engelle. Uzun basarak onlarca uygulamayı tek seferde dondur veya aç.",
    f6_title: "Canlı Senkronizasyon & A–Z Hızlı Erişim", f6_desc: "Harici uygulamalarla yapılan dondurmalarda widget'lar anında güncellenir. Kalıcı filtreler, boyut/tarih sıralaması ve A–Z harf çubuğu ile anında bul.",
    engines_title: "Hem Rootlu Hem Rootsuz Cihazlar İçin",
    e1_desc: "Rootlu cihazlarda anında çalışır; Ayarlar içinde tek tıkla Root Test aracı içerir.",
    e2_desc: "Root olmadan Kablosuz Hata Ayıklama + Shizuku ile tam dondurma ve açma gücü.",
    e3_desc: "Kurumsal veya ADB üzerinden Device Owner tanımlı cihazlar için yerel sistem desteği.",
    footer_portal: "🌐 HaYTooL Portalı", footer_privacy: "Gizlilik Politikası", footer_terms: "Kullanım Şartları"
  },
  en: {
    nav_features: "Features", nav_video: "Promo Video", nav_engines: "Root & Shizuku", nav_portal: "🌟 All Apps",
    hero_badge: "❄️ Android APK · Root & Non-Root (Shizuku) · 100% Ad-Free",
    hero_title: "Freeze Background Bloat.<br />Reclaim Battery &amp; RAM.",
    hero_sub: "Freezer HaYTooL is a lightweight, zero-telemetry Android app freezer with 1×1 smart widgets, snapshot profiles, screen-off auto re-freeze, and local JSON backup.",
    btn_download: "⬇️ Download APK", btn_github: "💻 GitHub Repository",
    trust_1: "🛡️ Zero Telemetry", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Languages", trust_4: "📦 Local JSON Backup",
    video_title: "Promo Video",
    features_title: "Key Features",
    f1_title: "1×1 Smart Widgets", f1_desc: "Pin a compact 1×1 button with the app's icon and name. Unfreezes & launches when frozen, freezes when active. Customize background color, opacity, text color, and frost effect.",
    f2_title: "Snapshot Profiles", f2_desc: "Capture your current frozen/active app layout in one tap, pick an icon, and apply it anytime from a Profile Widget or Quick Settings Tile — never toggles.",
    f3_title: "Screen-Off Auto Re-Freeze", f3_desc: "Automatically re-freezes apps launched via widget immediately, 1 min, or 5 min after turning off the screen.",
    f4_title: "JSON Backup & Batch Widget Restore", f4_desc: "Export widgets, profiles, and frozen apps to a local JSON file and batch-restore your home screen widgets rapidly.",
    f5_title: "Protected Apps & Multi-Select", f5_desc: "Lock critical apps against accidental freezing. Long-press to batch freeze or unfreeze dozens of apps at once.",
    f6_title: "Live Sync & A–Z Fast Index", f6_desc: "Widgets update live even when apps are frozen by external tools. Persistent filters, size/date sorting, and an A–Z index sidebar.",
    engines_title: "Built for Both Root & Non-Root Phones",
    e1_desc: "Works out of the box on rooted phones with a built-in one-tap Root Test in Settings.",
    e2_desc: "Full freeze/unfreeze power without root using Wireless Debugging + Shizuku.",
    e3_desc: "Native Android DevicePolicyManager support for ADB Device Owner setups.",
    footer_portal: "🌐 HaYTooL Portal", footer_privacy: "Privacy Policy", footer_terms: "Terms of Use"
  },
  de: {
    nav_features: "Funktionen", nav_video: "Video", nav_engines: "Root & Shizuku", nav_portal: "🌟 Alle Apps",
    hero_badge: "❄️ Android APK · Root & Ohne Root (Shizuku) · Werbefrei",
    hero_title: "Hintergrund-Apps einfrieren.<br />Akku &amp; RAM sparen.",
    hero_sub: "Freezer HaYTooL friert ungenutzte Android-Apps mit einem Tipp ein — mit 1×1-Widgets, Snapshot-Profilen, Auto-Einfrieren bei Bildschirm-Aus und lokalem JSON-Backup.",
    btn_download: "⬇️ APK herunterladen", btn_github: "💻 GitHub",
    trust_1: "🛡️ Keine Telemetrie", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Sprachen", trust_4: "📦 Lokales JSON-Backup",
    video_title: "Promo-Video",
    features_title: "Hauptfunktionen",
    f1_title: "1×1 Smart-Widgets", f1_desc: "Kompakter 1×1-Button mit App-Symbol. Taut auf und startet die App oder friert sie wieder ein.",
    f2_title: "Snapshot-Profile", f2_desc: "Aktuellen Zustand mit einem Tipp speichern und per Profil-Widget oder Schnelleinstellung wiederherstellen.",
    f3_title: "Auto-Einfrieren bei Bildschirm-Aus", f3_desc: "Friert per Widget gestartete Apps nach dem Sperren automatisch wieder ein.",
    f4_title: "JSON-Backup & Widget-Wiederherstellung", f4_desc: "Sichere Widgets, Profile und eingefrorene Apps lokal als JSON.",
    f5_title: "Geschützte Apps & Mehrfachauswahl", f5_desc: "Schütze wichtige Apps vor versehentlichem Einfrieren und bearbeite mehrere Apps gleichzeitig.",
    f6_title: "Live-Sync & A–Z Schnellindex", f6_desc: "Sofortige Widget-Synchronisierung, dauerhafte Filter, Sortierung und A–Z Leiste.",
    engines_title: "Für gerootete & ungerootete Geräte",
    e1_desc: "Sofort einsatzbereit mit integriertem Root-Test.",
    e2_desc: "Volle Kontrolle ohne Root dank Shizuku.",
    e3_desc: "Native Device-Owner-Unterstützung via ADB.",
    footer_portal: "🌐 HaYTooL Portal", footer_privacy: "Datenschutz", footer_terms: "Nutzungsbedingungen"
  },
  es: {
    nav_features: "Funciones", nav_video: "Video", nav_engines: "Root y Shizuku", nav_portal: "🌟 Todas las Apps",
    hero_badge: "❄️ Android APK · Root y Sin Root (Shizuku) · Sin Anuncios",
    hero_title: "Congela apps en segundo plano.<br />Ahorra batería y RAM.",
    hero_sub: "Freezer HaYTooL congela y descongela apps de Android con un toque: widgets 1×1, perfiles instantáneos, recongelado automático y copia JSON local.",
    btn_download: "⬇️ Descargar APK", btn_github: "💻 GitHub",
    trust_1: "🛡️ Cero Telemetría", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Idiomas", trust_4: "📦 Copia JSON Local",
    video_title: "Video de presentación",
    features_title: "Características Clave",
    f1_title: "Widgets 1×1 Inteligentes", f1_desc: "Botón compacto 1×1 personalizable en color, transparencia y efecto hielo.",
    f2_title: "Perfiles Snapshot", f2_desc: "Guarda tu estado actual y aplícalo con un toque desde un widget o ajuste rápido.",
    f3_title: "Recongelar al apagar pantalla", f3_desc: "Vuelve a congelar automáticamente las apps abiertas desde widget al bloquear la pantalla.",
    f4_title: "Copia JSON y Restauración en serie", f4_desc: "Respalda widgets, perfiles y apps congeladas en un archivo JSON local.",
    f5_title: "Apps Protegidas y Selección Múltiple", f5_desc: "Bloquea apps críticas y congela varias apps a la vez con pulsación larga.",
    f6_title: "Sincronización en vivo e Índice A–Z", f6_desc: "Actualización instantánea de widgets, filtros persistentes y barra rápida A–Z.",
    engines_title: "Para dispositivos con y sin Root",
    e1_desc: "Listo al instante en móviles con Root y test integrado.",
    e2_desc: "Sin Root gracias a Depuración Inalámbrica + Shizuku.",
    e3_desc: "Soporte nativo Device Owner mediante ADB.",
    footer_portal: "🌐 Portal HaYTooL", footer_privacy: "Privacidad", footer_terms: "Términos"
  },
  pt: {
    nav_features: "Recursos", nav_video: "Vídeo", nav_engines: "Root e Shizuku", nav_portal: "🌟 Todos os Apps",
    hero_badge: "❄️ Android APK · Root e Sem Root (Shizuku) · Sem Anúncios",
    hero_title: "Congele apps em segundo plano.<br />Economize bateria e RAM.",
    hero_sub: "Freezer HaYTooL congela e descongela apps Android com um toque: widgets 1×1, perfis instantâneos, recongelamento automático e backup JSON local.",
    btn_download: "⬇️ Baixar APK", btn_github: "💻 GitHub",
    trust_1: "🛡️ Zero Telemetria", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 Idiomas", trust_4: "📦 Backup JSON Local",
    video_title: "Vídeo promocional",
    features_title: "Principais Recursos",
    f1_title: "Widgets 1×1 Inteligentes", f1_desc: "Botão 1×1 personalizável com cor, transparência e efeito gelo.",
    f2_title: "Perfis Snapshot", f2_desc: "Salve o estado atual e aplique com um toque pelo widget ou bloco rápido.",
    f3_title: "Recongelar ao desligar tela", f3_desc: "Recongela automaticamente apps abertos por widget ao desligar a tela.",
    f4_title: "Backup JSON e Restauração em lote", f4_desc: "Exporte widgets, perfis e apps congelados em arquivo JSON local.",
    f5_title: "Apps Protegidos e Seleção Múltipla", f5_desc: "Bloqueie apps essenciais e congele vários apps de uma vez.",
    f6_title: "Sincronização ao vivo e Índice A–Z", f6_desc: "Widgets sempre sincronizados, filtros salvos e barra rápida A–Z.",
    engines_title: "Para aparelhos com e sem Root",
    e1_desc: "Funciona direto com Root e teste integrado.",
    e2_desc: "Sem Root usando Depuração Sem Fio + Shizuku.",
    e3_desc: "Suporte nativo Device Owner via ADB.",
    footer_portal: "🌐 Portal HaYTooL", footer_privacy: "Privacidade", footer_terms: "Termos"
  },
  ru: {
    nav_features: "Функции", nav_video: "Видео", nav_engines: "Root и Shizuku", nav_portal: "🌟 Все приложения",
    hero_badge: "❄️ Android APK · Root и без Root (Shizuku) · Без рекламы",
    hero_title: "Заморозьте лишние приложения.<br />Сохраните батарею и RAM.",
    hero_sub: "Freezer HaYTooL — лёгкий инструмент заморозки Android-приложений без телеметрии: виджеты 1×1, профили-снимки, автозаморозка и локальный JSON-бэкап.",
    btn_download: "⬇️ Скачать APK", btn_github: "💻 GitHub",
    trust_1: "🛡️ Без телеметрии", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 языков", trust_4: "📦 Локальный JSON-бэкап",
    video_title: "Промо-видео",
    features_title: "Ключевые возможности",
    f1_title: "Умные виджеты 1×1", f1_desc: "Компактная кнопка 1×1 с настройкой цвета фона, прозрачности, текста и эффекта льда.",
    f2_title: "Профили-снимки", f2_desc: "Сохраняйте текущее состояние в один клик и применяйте через виджет или плитку быстрых настроек.",
    f3_title: "Автозаморозка при выкл. экрана", f3_desc: "Автоматически замораживает запущенные через виджет приложения после блокировки экрана.",
    f4_title: "JSON-бэкап и пакетное восстановление", f4_desc: "Сохраняйте виджеты, профили и список замороженных приложений в JSON.",
    f5_title: "Защита приложений и мультивыбор", f5_desc: "Защищайте важные приложения от случайной заморозки и управляйте списком пакетно.",
    f6_title: "Живая синхронизация и индекс A–Z", f6_desc: "Мгновенное обновление виджетов, сохранение фильтров и быстрая панель букв.",
    engines_title: "Для устройств с Root и без Root",
    e1_desc: "Мгновенная работа с Root и встроенным тестом.",
    e2_desc: "Полная функциональность без Root через Shizuku.",
    e3_desc: "Поддержка Device Owner через ADB.",
    footer_portal: "🌐 Портал HaYTooL", footer_privacy: "Конфиденциальность", footer_terms: "Условия"
  },
  ar: {
    nav_features: "الميزات", nav_video: "فيديو", nav_engines: "Root و Shizuku", nav_portal: "🌟 كل التطبيقات",
    hero_badge: "❄️ تطبيق Android · يدعم Root وبدون Root (Shizuku) · بدون إعلانات",
    hero_title: "جمّد تطبيقات الخلفية.<br />وفّر البطارية والذاكرة.",
    hero_sub: "Freezer HaYTooL أداة خفيفة وبدون تتبع لتجميد وإلغاء تجميد تطبيقات Android بلمسة واحدة مع أدوات 1×1 وملفات الحالة والنسخ الاحتياطي JSON.",
    btn_download: "⬇️ تحميل APK", btn_github: "💻 GitHub",
    trust_1: "🛡️ بدون تتبع", trust_2: "⚡ Root + Shizuku + Device Owner", trust_3: "🌍 7 لغات", trust_4: "📦 نسخ احتياطي JSON",
    video_title: "فيديو تعريفي",
    features_title: "أبرز الميزات",
    f1_title: "أدوات 1×1 ذكية", f1_desc: "زر مدمج 1×1 مع تخصيص لون الخلفية والشفافية ولون النص وتأثير التجميد.",
    f2_title: "ملفات الحالة الفورية", f2_desc: "احفظ وضع التطبيقات الحالي بلمسة واحدة وطبّقه عبر أداة أو لوحة الإعدادات السريعة.",
    f3_title: "إعادة التجميد عند إغلاق الشاشة", f3_desc: "يعيد تجميد التطبيقات المفتوحة من الأداة تلقائياً بعد قفل الشاشة.",
    f4_title: "نسخ احتياطي JSON واستعادة متسلسلة", f4_desc: "احفظ الأدوات والملفات والتطبيقات المجمدة في ملف JSON محلي.",
    f5_title: "حماية التطبيقات والتحديد المتعدد", f5_desc: "اقفل التطبيقات المهمة ضد التجميد الخاطئ وتحكم بعدة تطبيقات دفعة واحدة.",
    f6_title: "مزامنة فورية وفهرس A–Z", f6_desc: "تحديث فوري للأدوات وفلاتر محفوظة وشريط أحرف سريع.",
    engines_title: "يعمل مع Root وبدون Root",
    e1_desc: "يعمل فوراً على الأجهزة بصلاحية Root مع اختبار مدمج.",
    e2_desc: "قوة تجميد كاملة بدون Root عبر Shizuku.",
    e3_desc: "دعم Device Owner عبر ADB.",
    footer_portal: "🌐 بوابة HaYTooL", footer_privacy: "الخصوصية", footer_terms: "الشروط"
  }
};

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
    const nextUrl = `${cleanPath}/${lang}`;
    if (location.pathname !== nextUrl) {
      history.replaceState(null, "", nextUrl);
    }
  } else {
    if (location.hash !== `#${lang}`) {
      history.replaceState(null, "", `#${lang}`);
    }
  }
}

function applyLang(lang, updateUrl = true) {
  const safeLang = SUPPORTED_LANGS.includes(lang) ? lang : "en";
  const dict = I18N[safeLang] || I18N.en;
  document.documentElement.lang = safeLang;
  document.documentElement.dir = safeLang === "ar" ? "rtl" : "ltr";

  document.querySelectorAll("[data-i18n]").forEach(el => {
    const key = el.getAttribute("data-i18n");
    if (dict[key]) el.innerHTML = dict[key];
  });

  document.querySelectorAll(".lang-btn").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.lang === safeLang);
  });

  const videoEl = document.getElementById("promoVideo");
  const sourceEl = document.getElementById("promoSource");
  if (videoEl && sourceEl) {
    const targetSrc = safeLang === "tr" ? "assets/promo-tr.mp4" : "assets/promo-en.mp4";
    if (!sourceEl.getAttribute("src")?.endsWith(targetSrc)) {
      sourceEl.setAttribute("src", targetSrc);
      videoEl.load();
    }
  }

  localStorage.setItem("freezer_site_lang", safeLang);
  if (updateUrl) syncLangUrl(safeLang);
}

applyLang(detectInitialLang(), true);

document.querySelectorAll(".lang-btn").forEach(btn => {
  btn.addEventListener("click", () => applyLang(btn.dataset.lang, true));
});

function applyTheme(theme) {
  document.documentElement.setAttribute("data-theme", theme);
  const logoSrc = theme === "light" ? "assets/logo-light.svg" : "assets/logo-dark.svg";
  const brandLogo = document.getElementById("brandLogo");
  if (brandLogo) brandLogo.src = logoSrc;
  const favicon = document.getElementById("siteFavicon");
  if (favicon) favicon.href = logoSrc;
  localStorage.setItem("freezer_site_theme", theme);
}

const savedTheme = localStorage.getItem("freezer_site_theme") || "dark";
applyTheme(savedTheme);
document.getElementById("themeToggle")?.addEventListener("click", () => {
  const cur = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
  applyTheme(cur);
});
