# Dil Kapsamı ve Sağlamlaştırma
- **Tarih:** 2026-12-06
- **Dal:** `feat/saglamlastirma-dil-kapsami`
- **Durum:** Onaylandı

## 1. Amaç ve Kapsam
Yarım kalan çoklu dil çalışmasını yayına uygun hale getirmek ve Play Store öncesi
teknik kapıları sağlamlaştırmak. Kapsam:

- 118 anahtarın 108'i Türkçe kalan 9 dil taslağını derleme dışına almak (TR + EN kalır).
- `python build.py` ve `python test.py` kapılarını düz PowerShell'de çalışır hale getirmek.
- Statik guard'ı "anahtar var mı" kontrolünden "gerçekten çevrilmiş mi" kontrolüne taşımak.
- Gizlilik politikası dosyasını ve `docs/` dizinini git allowlist'ine almak.
- `Activity.recreate()` çağrısını API 8 uyumlu hale getirmek ve dil değişimini ana ekrana yansıtmak.
- Play Store derlemesinde `versionCode`/`versionName` değerlerini `version.json`'dan almak,
  temiz klonda çökmeyi ve sessiz AAB atlamasını önlemek.

## 2. Mimari / Tasarım Kararları
- **Dürüst kapsam:** Eksik çeviriler `res/` altından çıkarılıp `docs/i18n-wip/` altında arşivlenir;
  böylece Play Store "10 dil" iddiası oluşmaz ve yanlış çeviri yayınlanmaz.
- **Tek doğruluk kaynağı:** Dil listesi `DilYoneticisi` içinde TR + EN olarak sadeleştirilir;
  testler bu listeyi ve `res/values-*` dosyalarını birlikte doğrular.
- **Uyumluluk:** `recreate()` yalnızca API 11+ için çağrılır; alt sürümlerde Intent ile yeniden başlatılır.
- **Build güvenliği:** Play modu `version.json` değerlerini kullanır, `apkSha256` alanını değiştirmez,
  bundletool yoksa sessizce devam etmez.
- **Play hedefi:** 31 Ağustos 2026 itibarıyla yeni uygulamalar için zorunlu olan **targetSdk 36
  (Android 16)** kullanılır; Play keystore'u yoksa derleme fail-closed durur ve AAB doğrulanır.

## 3. Adımlar ve Test Planı
- [x] Eksik 9 dili `docs/i18n-wip/` altına taşı; `res/values-*` yalnızca `en` kalsın.
- [x] `test.py` guard: eksik/fazla anahtar, placeholder paritesi ve çevrilmemiş metin denetimi.
- [x] `build.py`: UTF-8 çıktı güvenliği, Play versionCode/versionName, AAB zorunluluğu ve doğrulaması.
- [x] `DilYoneticisi` + `AyarlarActivity` + `AnaEkranActivity` + `PinKisayolOnayActivity` dil akışı.
- [x] `PRIVACY.md`, `docs/` ve plan dosyaları git allowlist'ine eklensin.
- [x] `python test.py` (322/322) ve `python build.py` sıfır hatayla doğrulandı.
- [x] `python build.py --playstore` targetSdk 36 AAB üretimi ve `bundletool validate` doğrulandı.
- [x] Play yayın rehberi, politika/Data Safety yanıtları ve mağaza metinleri `docs/play-store/` altına eklendi.
- [x] Değişiklikler `feat/saglamlastirma-dil-kapsami` dalında commit edilip `main`'e fast-forward ile birleştirildi.
- [x] `PRIVACY.md` `main` dalına push edildi; GitHub üzerinden erişilebilir (HTTP 200).
