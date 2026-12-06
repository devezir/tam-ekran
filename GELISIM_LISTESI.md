# 📋 Tam Ekran - Gelecek Planlar ve Gelişim Listesi

Bu liste, ileride projeye kazandırılması planlanan ancak mevcut performansı ve hafifliği korumak amacıyla bekletilen özellikleri içerir.

---

### ⏳ Bekleyen Özellikler ve İyileştirmeler

- [ ] **Çoklu Dil Genişletmesi (10 dil):**
  - **Açıklama:** Arayüzü Türkçe ve İngilizce dışındaki dillere de çevirmek.
  - **Mevcut Durum:** 2026-12-06 itibarıyla hazırlanan 9 dil taslağında 118 anahtarın 108'i Türkçe ile aynıydı; bu yüzden taslaklar `docs/i18n-wip/` altına alındı ve yayın kapsamı TR + EN olarak sabitlendi. Yeniden etkinleştirme adımları `docs/i18n-wip/README.md` içinde.

- [ ] **Sabit Metinlerin `strings.xml`'e Taşınması:**
  - **Açıklama:** `res/layout/*.xml` ve Java içinde hâlâ çok sayıda sabit Türkçe metin var (ayarlar başlıkları, diyalog mesajları, widget seçici vb.). Tam yerelleştirme için önce bu metinlerin kaynaklara taşınması gerekir.
  - **Ölçüm (2026-12-06):** 146 layout metni + 241 Java UI satırı. Fazlı uygulama planı: `docs/plans/2026-12-06-tam-yerellestirme.md`.
  - **Durum:** Faz 1 (Ayarlar ekranı) tamamlandı — layout ve `AyarlarActivity` metinleri TR+EN kaynaklarına taşındı, seçenek listeleri `string-array` oldu. Kalan: ana ekran/çekmece (Faz 2), araçlar/diyaloglar (Faz 3), kalan layout'lar (Faz 4).

- [ ] **Play Store Yayın Hazırlığı:**
  - **Teknik Durum:** `build.py --playstore` targetSdk 36 (Android 16), OTA kapalı, `REQUEST_INSTALL_PACKAGES` kaldırılmış ve AAB `bundletool validate` kontrollü üretiyor. Ayrıntılı rehber: `docs/play-store/yayin-rehberi.md`.
  - **Kalan:** Play App Signing / ayrı paket kararı, `QUERY_ALL_PACKAGES` ve `AccessibilityService` beyanları, Data Safety formu, mağaza görselleri ve gerçek cihazda Android 16 edge-to-edge/geri tuşu testi. Politika yanıtları: `docs/play-store/politikalar-ve-veri-guvenligi.md`.

- [ ] **GitHub Actions Bulut CI/CD Otomasyonu (Seçenek 4):**
  - **Açıklama:** GitHub üzerinden otomatik APK derleme, test çalıştırma ve release oluşturma hattı.
  - **Bekletilme Nedeni:** GitHub Actions ortamında önbellek sorunları, uzak anahtar yönetimi ve ağ gecikmeleri nedeniyle yerel derlemeye göre daha hantal kalması. Yerel ortamda `build.py` ve `derle.bat` ile 1.5 saniyede anında imzalı APK üretme hızı şimdilik tercih edilmektedir.

- [ ] **Android 14/15 Tahmini Geri Tuşu (Predictive Back Gesture):**
  - **Açıklama:** `OnBackInvokedDispatcher` ile modern cihazlarda yumuşak geri animasyon desteği.

- [ ] **Android 16 Edge-to-Edge Sistem Çubuğu Dinleyicisi:**
  - **Açıklama:** Play derlemesi targetSdk 36 olduğu için Android 16 edge-to-edge zorlaması geçerli. Mevcut interaktif güvenli alan kalibratörüne ek olarak yerel `WindowInsets` entegrasyonu ve gerçek cihaz testi gerekir.
