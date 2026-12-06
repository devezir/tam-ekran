# Tam Ekran: Eksiksiz Ana Arayüz — Gizlilik Politikası / Privacy Policy

**Son Güncelleme:** 2026-12-06  
**Geliştirici:** devezir (`https://github.com/devezir/tam-ekran`)

---

## Türkçe

**Tam Ekran**, cihazınızda tamamen yerel (çevrimdışı) çalışan, sıfır reklam, sıfır analitik ve sıfır veri toplama ilkesine sahip bir Android başlatıcısıdır (launcher).

1. **Toplanan Veriler:** Tam Ekran hiçbir kişisel verinizi, konumunuzu, kişilerinizi, kullanım geçmişinizi veya cihaz kimliğinizi **toplamaz, saklamaz ve üçüncü taraflarla paylaşmaz**. Tüm ayarlarınız ve masaüstü düzeniniz yalnızca kendi cihazınızda (`SharedPreferences`) tutulur.
2. **İzinlerin Kullanım Amaçları:**
   - **Tüm Paketleri Sorgulama (`QUERY_ALL_PACKAGES`):** Ana ekran ve uygulama çekmecesinde yüklü uygulamalarınızı listelemek için kullanılır.
   - **Erişilebilirlik Servisi (`AccessibilityService`):** Yalnızca isteğe bağlı "çift dokunmayla ekranı kilitleme" ve sistem eylemleri için kullanılır; ekran içeriğiniz okunmaz veya kaydedilmez.
   - **Bildirim Erişimi (`NotificationListenerService`):** Yalnızca isteğe bağlı olarak uygulama simgelerinde okunmamış bildirim rozeti (nokta/sayı) göstermek için kullanılır; bildirim metinleri okunmaz ve saklanmaz.
   - **Kullanım İstatistikleri (`PACKAGE_USAGE_STATS`):** Yalnızca isteğe bağlı olarak cihaz içi Kullanım Raporu ekranında gösterilir; dışarıya aktarılmaz.

---

## English

**Tam Ekran** is a local-only Android launcher with zero ads, zero analytics, and zero data collection.

1. **Data Collection:** Tam Ekran does **not** collect, store, transmit, or share any personal data, location, contacts, or usage history. All preferences and home screen layouts remain strictly on your device.
2. **Permissions:**
   - **`QUERY_ALL_PACKAGES`:** Used solely to list and launch installed apps on your home screen and app drawer.
   - **`AccessibilityService`:** Optional, used solely for double-tap screen lock and system actions; screen content is never read or recorded.
   - **`NotificationListenerService`:** Optional, used solely to display unread notification badges on app icons; notification contents are never read or stored.
   - **`PACKAGE_USAGE_STATS`:** Optional, used solely to display local device usage statistics inside the Usage Report dialog.
