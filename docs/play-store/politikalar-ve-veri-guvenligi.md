# Play Store Politikaları ve Veri Güvenliği

- **Paket:** `com.tamekran.launcher`
- **İlke:** Yerel çalışma, sıfır reklam, sıfır analitik, sıfır veri toplama.

---

## 1. İzinler ve Gerekçeler

Play Console'da hassas izin/erişim beyanı istenirse aşağıdaki metinler kullanılabilir.

| İzin / Bileşen | Neden | Kullanıcıya gösterim |
|---|---|---|
| `QUERY_ALL_PACKAGES` | Ana ekran, çekmece ve arama için kurulu uygulamaları listelemek. Başlatıcının temel işlevi. | Uygulama ilk açılışta uygulama listesini gösterir; ayrı bir izin diyaloğu yoktur. |
| `AccessibilityService` (`KilitErisilebilirlikServisi`) | İsteğe bağlı "çift dokunuşla ekranı kilitle" eylemi. Ekran içeriği okunmaz/kaydedilmez. | Ayarlar → Ekran Kilitleme İzni ekranında açıklama ve sistem ayarına yönlendirme. |
| `NotificationListenerService` (`BildirimDinleyiciServisi`) | İsteğe bağlı rozet (nokta/sayı) gösterimi. Bildirim metinleri okunmaz/saklanmaz. | Ayarlar → Bildirim Rozetleri; sistem izin ekranına yönlendirme. |
| `PACKAGE_USAGE_STATS` | İsteğe bağlı yerel kullanım raporu. Veri dışarı çıkmaz. | Ayarlar → Kullanım İstatistikleri. |
| `WRITE_SETTINGS` | Hızlı araçlar (parlaklık vb.) için sistem ayarı değişikliği. | Yalnızca kullanıcı eylemiyle. |
| `BIND_DEVICE_ADMIN` / `CihazYoneticiAlicisi` | Eski Android sürümlerinde ekran kilitleme. | Kullanıcı onayıyla etkinleştirilir. |
| `REQUEST_DELETE_PACKAGES` | Uygulama kaldırma akışını başlatmak. | Yalnızca kullanıcı "Kaldır" dediğinde. |
| `SET_WALLPAPER`, `EXPAND_STATUS_BAR`, `VIBRATE`, `FLASHLIGHT`, kamera | Duvar kağıdı, bildirim paneli, titreşim, fener ve QR gibi isteğe bağlı araçlar. | Kullanıcı eylemiyle. |
| `INTERNET`, `ACCESS_NETWORK_STATE` | GitHub OTA güncelleme denetimi (yalnızca GitHub APK kanalında). | Play derlemesinde OTA kapalıdır. |
| `REQUEST_INSTALL_PACKAGES` | GitHub APK kanalında doğrudan güncelleme. | **Play derlemesinden otomatik kaldırılır.** |

> `QUERY_ALL_PACKAGES` için Play Console'da "Package visibility" beyanı gerekir.
> Başlatıcılar bu izin için uygun kategoriye girer; yine de beyan formunu doldurun.

---

## 2. AccessibilityService Politikası (yüksek risk)

Play'in Erişilebilirlik API politikası, erişilebilirlik servislerinin yalnızca erişilebilirlik
amaçlarıyla kullanılmasını ister. Ekran kilitleme bir erişilebilirlik işlevi olmadığı için
uygulama incelemede reddedilebilir veya kaldırma isteği alabilir.

**Azaltma seçenekleri:**

1. **Play derlemesinde erişilebilirlik servisini devre dışı bırak** ve yalnızca
   `DevicePolicyManager` (cihaz yöneticisi) ile ekran kilitlemeyi sun. Bu, en güvenli seçenektir.
2. Servisi tutacaksan:
   - Kullanıcıya, sistem ayarına yönlendirmeden **önce** uygulama içinde açık bir onay
     ekranı göster: ne yapıldığı, hangi verinin okunmadığı, nasıl kapatılacağı.
   - Gizlilik politikasında ve mağaza kaydında aynı açıklamayı yinele.
   - Yalnızca kullanıcı etkinleştirdiğinde çalıştır; varsayılan kapalı olsun.
3. Cihaz yöneticisi yolu Android 9+ için sınırlı olsa da Play politikası açısından
   erişilebilirlikten daha düşük risklidir.

**Mevcut durum:** Servis isteğe bağlı ve varsayılan kapalı. Yine de yayın öncesi
uygulama içi onay ekranı eklenmesi önerilir (GELISIM_LISTESI.md).

---

## 3. Data Safety Formu (önerilen yanıtlar)

| Soru | Yanıt |
|---|---|
| Uygulama kullanıcı verisi topluyor mu? | **Hayır** |
| Veri paylaşıyor mu? | **Hayır** |
| Veriler aktarım sırasında şifreleniyor mu? | Uygulanamaz (veri aktarımı yok) |
| Kullanıcı veri silmeyi talep edebilir mi? | Uygulanamaz (hesap/veri toplama yok) |
| Toplanan veri türleri | Yok |
| Reklam/analitik SDK'sı | Yok |
| Üçüncü taraf SDK | Yok (sıfır harici kütüphane) |
| Konum, kişiler, mesajlar, fotoğraf/video, ses, dosyalar | Toplanmıyor |
| Uygulama etkinliği, arama geçmişi, yükleme geçmişi | Toplanmıyor (yerel sayaçlar cihazda kalır) |
| Cihaz kimliği | Toplanmıyor |

**Not:** GitHub OTA denetimi yalnızca GitHub APK kanalında çalışır ve hiçbir kullanıcı verisi
göndermez; yalnızca `version.json` indirir. Play derlemesinde bu özellik kapalıdır.

**Gizlilik politikası URL'si:**
`https://github.com/devezir/tam-ekran/blob/main/PRIVACY.md`

---

## 4. İçerik Derecelendirmesi ve Hedef Kitle

- **Kategori:** Kişiselleştirme (Personalization) — başlatıcı.
- **Reklam içeriyor mu?** Hayır.
- **Uygulama içi satın alma?** Hayır.
- **Hedef kitle:** 13 yaş ve üzeri.
- **Çocuklara yönelik mi?** Hayır (çocuk gizliliği politikaları kapsamı dışında).
- **Kullanıcı tarafından oluşturulan içerik / sosyal özellik / konum paylaşımı:** Yok.
- **Haber, sağlık, finans, devlet, COVID-19:** Hayır.

Ankette şiddet, cinsellik, uyuşturucu, kumar, korku ve dil bölümlerini uygulamanın
gerçek davranışına göre "yok" olarak işaretleyin. Duvar kağıdı/simge kişiselleştirmesi
derecelendirmeyi yükseltmez.

---

## 5. Mağaza Kaydı Tutarlılığı

Şu ifadeler her yerde aynı olmalı: uygulama içi açıklama, gizlilik politikası, Play kaydı.

- "Sıfır reklam, sıfır analitik, sıfır veri toplama."
- "Tüm ayarlar ve masaüstü düzeni yalnızca cihazda saklanır."
- "Erişilebilirlik servisi isteğe bağlıdır; ekran içeriği okunmaz."
- "Bildirim dinleyici isteğe bağlıdır; bildirim metinleri okunmaz."
