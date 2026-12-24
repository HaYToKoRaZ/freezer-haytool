# Changelog - Release History / Sürüm Günlüğü

This file contains version-based details of improvements, bug fixes, and optimizations made in the **Freezer HaYTooL** Android application.
Bu dosyada, **Freezer HaYTooL** Android uygulamasında yapılan geliştirmeler, hata düzeltmeleri ve optimizasyonlar sürüm bazlı olarak listelenmektedir.

## [1.0.7] - 2026-12-25
- **fix(signing/ci):** Sabit ortak imza anahtarı (`sharedDebug` + GitHub Secrets) eklendi; yerel derleme ve GitHub Releases APK'ları artık aynı anahtarla imzalandığından kaldırmadan üstüne güncellenir.
- **feat(ui/about):** Hakkında ekranına sıfır ek kütüphaneli kristal logo nefes ışıltısı ve kademeli kart giriş animasyonu eklendi.
- **feat(web/hyperframes):** Web sitesi Google Fonts (`Plus Jakarta Sans`, `Inter`, `Cairo`) ve 5 gerçek ekran görüntüsünü dönen etkileşimli **3D HyperFrames vitrini** ile güncellendi.

## [1.0.6] - 2026-12-25
- **docs(screenshots/readme):** `v1.0.5` ile çakışmasız alınan 5 gerçek uygulama ekran görüntüsü `README.md` ve `websites/` vitrin galerisine eklendi; `websites` dalına özel `README.md` oluşturuldu.

## [1.0.5] - 2026-12-25
- **fix(ui/edge-to-edge):** Android 15+ (SDK 35) edge-to-edge ekranlarda üst durum çubuğu, alt navigasyon çubuğu ve kamera çentiği çakışmaları `SystemBarInsets` ile tüm 7 ekranda giderildi.

## [1.0.4] - 2026-12-25
- **refactor(updater/menu):** **"Güncellemeleri Kontrol Et"** seçeneği Hakkında sayfasından kaldırılarak ana ekran üst menüsüne (`⋮`) taşındı.

## [1.0.3] - 2026-12-25
- **feat(permissions/startup):** **Açılışta otomatik yetki/backend kontrolü eklendi.** Root yoksa ve Shizuku çalışıyorsa ilk açılışta Shizuku izni otomatik istenir; güncelleme kontrolü için `ACCESS_NETWORK_STATE` izni tanımlandı.

## [1.0.2] - 2026-12-25
- **feat(updater):** **Uygulama içi Güncelleme Kontrolü (`UpdateChecker`) eklendi.** Hakkında sayfasından tek tıkla GitHub Releases son sürümü kontrol edilir; yeni sürüm varsa doğrudan indirme bağlantısı sunulur (`INTERNET` izni yalnızca kullanıcı isteğiyle kullanılır).
- **fix(seo/http-200):** **7 dil için gerçek statik sayfalar (`/en/`, `/tr/`, `/de/`, `/es/`, `/pt/`, `/ru/`, `/ar/`) oluşturuldu.** GitHub Pages'te dil bağlantılarının `404` ve `noindex` dönmesi tamamen giderildi; her sayfa HTTP 200, `index, follow`, `canonical`, `Open Graph`, `Twitter Card` ve `JSON-LD` taşır.
- **feat(web/mobile):** Web sitesi mobil görünümü sadeleştirildi (gizlenen masaüstü nav/süs öğeleri, kompakt 2×2 widget grid, tam genişlik butonlar).

## [1.0.1] - 2026-12-25
- **fix(ci/gitignore):** **GitHub Actions APK derleme hatası giderildi.** `.gitignore` içindeki `backup/` kuralı `/backup/` olarak düzeltilerek `main/app/src/main/java/com/haytool/freezer/backup/` ve `ui/backup/` paketlerinin GitHub'a gönderilmesi sağlandı.
- **feat(seo/websites):** **İngilizce odaklı tam SEO paketi uygulandı:** `meta author (HaYTo)`, `meta publisher (HaYTooL)`, `canonical`, `Open Graph`, `Twitter Card`, `BreadcrumbList` + `SoftwareApplication` JSON-LD, `manifest.json`, çok boyutlu `favicon.ico`, `apple-touch-icon.png` (`180×180`), tüm dış linklerde `rel="nofollow noopener noreferrer" target="_blank"` ve açıklayıcı `title` etiketleri.

## [1.0.0] - 2026-12-25
- **feat(release/v1.0.0):** **Freezer HaYTooL v1.0.0 kararlı sürümüne yükseldi.**
- **feat(i18n/7-languages):** **7 bayraklı dil desteği** eklendi (`🇹🇷 Türkçe`, `🇬🇧 English`, `🇩🇪 Deutsch`, `🇪🇸 Español`, `🇵🇹 Português`, `🇷🇺 Русский`, `🇸🇦 العربية` RTL destekli).
- **feat(widget/frost-toggle):** Ayarlar'a **"Widget İkonlarında Donma Efekti"** anahtarı eklendi (açık/kapalı anında tüm widget'lara yansır).
- **feat(ui/icon-sync):** Uygulama ikonu değiştirildiğinde (`Temaya Göre`, `Açık`, `Koyu`, `HaYTo`) ana sayfa üst çubuk ikonu, Hakkında ve Ayarlar önizleme ikonu da anında güncellenir.
- **feat(web/readme):** **`websites/` tanıtım sitesi** (7 bayraklı canlı dil seçici, koyu/açık tema, gizlilik & şartlar) ve bayraklı **`README.md`** oluşturuldu.

## [0.1.4] - 2026-12-24
- **fix(widget/live-sync):** **Harici dondurma/açma canlı senkronizasyonu (`PackageStateReceiver`) eklendi.** Başka bir uygulama, ADB veya Sistem Ayarları üzerinden bir uygulama dondurulduğunda ya da açıldığında Freezer HaYTooL widget'ı anında canlı güncellenir.
- **fix(widget/1x1-size):** Uygulama ve Profil widget'larının başlangıç boyutu kesin **1×1 ikon boyutuna** sabitlendi (`minWidth/Height 40dp`, `resizeMode="none"`, `targetCellWidth/Height="1"`).
- **fix(widget/default-action):** Widget tıklama davranışı varsayılan olarak **`Dondur / Aç + Uygulamayı Başlat`** (`UNFREEZE_AND_LAUNCH`) yapıldı.
- **fix(settings/wrap):** Ayarlar ekranındaki yatay kaydırmalı tüm chip grupları (İkon, Dil, Arkaplan Rengi, Saydamlık, Yazı Rengi, Otomatik Dondurma) sağa taşmadan alt satıra düzgün sarılacak şekilde güncellendi.

## [0.1.3] - 2026-12-24
- **feat(ui/list-navigation):** **Kalıcı filtre/sıralama**, **Başa / Sona Dön** hızlı butonları ve `Ad (A-Z)` sıralamasında sağ kenarda **A–Z Hızlı Harf Çubuğu** (`AlphabetIndexView`) eklendi.
- **feat(power-features):** **4 yeni güç özelliği eklendi:** Uzun basarak **Çoklu Seçim & Toplu Dondur/Aç**, **Korumalı Uygulamalar (🛡️ Kilit)**, **Ekran Kapanınca Otomatik Tekrar Dondurma** (`AutoRefreezeManager`) ve **Hızlı Ayarlar (Quick Settings) Profil Karosu** (`ProfileTileService`).
- **feat(settings/redesign):** **Ayarlar ekranı baştan tasarlandı:** 4 temiz kategori kartı, dinamik **Widget Arkaplan Rengi (6 renk) × Saydamlık (`%0–%100`) × 8 Yazı Rengi** ve canlı önizleme.
- **fix(icon/version):** Uygulama ikonu seçeneği **"HaYTo"** olarak güncellendi ve şeffaf `12-removebg-preview.png` (500×500) mavi köşesiz doğrudan bağlandı; `versionName` içindeki `-debug` eki kaldırıldı (`v0.1.3`).

## [0.1.2] - 2026-12-24
- **feat(ui/redesign):** **Arctic Slate & Ice Cyan Material 3 tasarımı**, tek satır başlık + sürüm rozeti (`v0.1.2`), tek satır kompakt ikonlu filtre/sıralama çubuğu (`Donuklar Önce`, `Ad A-Z`, `Yüklenme Tarihi`, `Boyut`) ve kartlarda APK boyut bilgisi eklendi.
- **feat(profiles/snapshot):** **Profiller anlık düzen yakalama (Snapshot) mimarisine geçirildi.** "Mevcut Düzeni Kaydet" ile o anki tüm donuk/aktif düzen tek tıkla kaydedilir, 8 hazır ikondan biri seçilebilir ve profil tıklandığında kesin olarak o düzene geçer (asla toggle yapmaz).
- **feat(widget/launch-mode):** **Ayarlar'a Widget Tıklama Davranışı** (`Dondur / Donmasını Kaldır` vs `Dondur / Aç + Uygulamayı Başlat`) eklendi.
- **feat(theme/launcher-icon):** **Uygulama İkonu Değiştirici** (`Temaya Göre Otomatik`, `Açık`, `Koyu`, `HHK Logo`) eklendi (`hhk.ico` 256×256 PNG olarak projeye dahil edildi).
- **feat(menu/store):** Uygulama seçenekleri menüsüne **Mağazada Aç** (`Play Store`) eklendi ve `.agents/releases/` APK çıktıları otomatik olarak `Freezer-HaYTooL-vX.Y.Z-<variant>.apk` adıyla kaydedilmeye başlandı.

## [0.1.1] - 2026-12-24
- **feat(profiles):** **Profiller (Ev / İş / Oyun Modları) ve 1x1 Profil Widget'ı eklendi.** Her profil için uygulama bazlı `Dondur / Aç` kuralları tanımlanabilir, adı değiştirilebilir, tek tıkla uygulanabilir ve ana ekrana profil widget'ı olarak eklenebilir (`ProfileRepository`, `ProfileRunner`, `ProfileWidgetProvider`, `ProfilesActivity`, `ProfileEditActivity`).
- **feat(settings):** **Modüler Ayarlar ekranı (`SettingsActivity`) eklendi.** Ana ekrandaki aktif mod bandı kaldırılarak Ayarlar'a taşındı; canlı **Root Test Et** butonu, **Açık / Koyu / Sistem Tema**, **Bayraklı Dil Seçici** (`🇹🇷 Türkçe`, `🇬🇧 English`, `🌐 Sistem`) ve canlı önizlemeli **Widget Yazı Rengi & Arkaplan Saydamlığı (`%0–%80`)** eklendi.
- **feat(about):** **Hakkında & Neden Freezer HaYTooL? (`AboutActivity`)** sayfası eklendi (amaç özeti, güncel sürüm, HaYTooL Portalı, GitHub ve `korazhayto@gmail.com` iletişim bağlantıları).
- **feat(backup):** **Yerel JSON Yedekleme & Seri Widget Geri Yükleme** eklendi (widget listesi, donuk uygulamalar ve profiller tek `.json` dosyasına kaydedilir; geri yüklerken widget'lar seri sırayla eklenir).
- **fix(ui/widget):** **Widget 1x1 kompakt başlangıç boyutu** ayarlandı (`minWidth/Height 40dp`, `maxResize 110dp`, kompakt padding), ana uygulama listesinde ikonlardaki donma efekti kaldırılarak yalnızca widget'lara özel bırakıldı ve yeni çok katmanlı buz kristali uygulama ikonu eklendi.

## [0.1.0] - 2026-12-24
- **feat(core):** **Root (`su`), Shizuku (rootsuz) ve Device Owner (ADB) otomatik algılamalı dondurma/açma motoru (`FreezerEngine`) eklendi.**
- **feat(ui):** **Ana ekran uygulaması (`MainActivity`) eklendi:** Anlık arama, Durum filtresi (`Tümü / Dondurulmuş / Aktif`), Tür filtresi (`Tümü / Kullanıcı / Sistem`), tek tıkla dondur/aç ve `⋮` menüsünden **Widget Oluştur** desteği.
- **feat(widget):** **1x1 Uygulama Dondur / Aç Widget'ı (`AppToggleWidgetProvider` + `WidgetConfigActivity`) eklendi.**
- **chore(init):** **HaYTooL standart proje iskeleti ve 12 yerel skill (`.agents/skills/`) kuruldu.**
