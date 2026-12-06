# 📋 Tam Ekran - Gelecek Planlar ve Gelişim Listesi

Bu liste, ileride projeye kazandırılması planlanan ancak mevcut performansı ve hafifliği korumak amacıyla bekletilen özellikleri içerir.

---

### ⏳ Bekleyen Özellikler ve İyileştirmeler

- [ ] **Çoklu Dil Genişletmesi (10 dil):**
  - **Açıklama:** Arayüzü Türkçe ve İngilizce dışındaki dillere de çevirmek.
  - **Mevcut Durum:** 2026-12-06 itibarıyla hazırlanan 9 dil taslağında 118 anahtarın 108'i Türkçe ile aynıydı; bu yüzden taslaklar `docs/i18n-wip/` altına alındı ve yayın kapsamı TR + EN olarak sabitlendi. Yeniden etkinleştirme adımları `docs/i18n-wip/README.md` içinde.

- [ ] **Sabit Metinlerin `strings.xml`'e Taşınması:**
  - **Açıklama:** `res/layout/*.xml` ve Java içinde hâlâ çok sayıda sabit Türkçe metin var (ayarlar başlıkları, diyalog mesajları, widget seçici vb.). Tam yerelleştirme için önce bu metinlerin kaynaklara taşınması gerekir.

- [ ] **Play Store Yayın Hazırlığı:**
  - **Açıklama:** Play App Signing / ayrı paket imza stratejisi, `QUERY_ALL_PACKAGES` ve `AccessibilityService` beyanları, Data Safety formu, mağaza görselleri ve `targetSdk 35` edge-to-edge testi.

- [ ] **GitHub Actions Bulut CI/CD Otomasyonu (Seçenek 4):**
  - **Açıklama:** GitHub üzerinden otomatik APK derleme, test çalıştırma ve release oluşturma hattı.
  - **Bekletilme Nedeni:** GitHub Actions ortamında önbellek sorunları, uzak anahtar yönetimi ve ağ gecikmeleri nedeniyle yerel derlemeye göre daha hantal kalması. Yerel ortamda `build.py` ve `derle.bat` ile 1.5 saniyede anında imzalı APK üretme hızı şimdilik tercih edilmektedir.

- [ ] **Android 14/15 Tahmini Geri Tuşu (Predictive Back Gesture):**
  - **Açıklama:** `OnBackInvokedDispatcher` ile modern cihazlarda yumuşak geri animasyon desteği.

- [ ] **Android 15 Edge-to-Edge Sistem Çubuğu Dinleyicisi:**
  - **Açıklama:** Mevcut interaktif güvenli alan kalibratörüne ek olarak yerel `WindowInsets` entegrasyonu.
