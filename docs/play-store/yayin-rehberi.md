# Tam Ekran — Google Play Yayın Rehberi

- **Son güncelleme:** 2026-12-06
- **Paket:** `com.tamekran.launcher`
- **Hedef:** Play Store'da ilk yayın + sonraki güncellemeler

> Bu dosya bir kontrol listesidir. Play Console'da hesap/uygulama oluşturma, form doldurma
> ve yükleme adımları kullanıcı tarafından yapılmalıdır.

---

## 1. Zorunlu Teknik Gereksinimler

| Gereksinim | Durum / Not |
|---|---|
| **targetSdkVersion** | **36 (Android 16)** olmalı. 31 Ağustos 2026 itibarıyla yeni uygulama ve güncellemeler için zorunlu; 1 Kasım 2026 uzatması da geçti. `build.py --playstore` bunu otomatik uygular. |
| **compileSdkVersion** | Şu an 33. Play bunu zorunlu tutmuyor ancak Android, `compileSdk >= targetSdk` önerir. İleride `android-36.jar` ile derlemek riskleri azaltır. |
| **Format** | Play'e yalnızca **AAB** yüklenir; Play APK'sı yüklenmez. |
| **İmza** | Yeni uygulamalarda **Play App Signing zorunlu**. Aşağıdaki imza kararına bakın. |
| **versionCode** | Her yüklemede artmalı. `version.json` tek doğruluk kaynağıdır. |
| **minSdk** | 8. Play kabul eder; ancak çok eski sürümler Play tarafından filtrelenebilir. |

### Derleme komutları

```powershell
# 1) Sürümü yükselt (changelog ile)
python build.py --bump patch "Kısa değişiklik özeti"

# 2) Test + normal APK (GitHub/OTA kanalı)
python build.py

# 3) Play Store AAB (targetSdk 36, OTA kapalı, REQUEST_INSTALL_PACKAGES yok)
python build.py --playstore
```

Çıktılar:

- `releases/TamEkran_v<vn>_vc<vc>.apk` → GitHub/OTA
- `releases/TamEkran_PlayStore_v<vn>_vc<vc>.aab` → Play Console
- `releases/TamEkran_PlayStore_v<vn>_vc<vc>.apk` → yalnızca yerel test

`--playstore` şu kontrolleri yapar ve başarısız olursa **durur**:

- `keystore/vezir-android.jks` mevcut mu?
- Geçici manifestte `REQUEST_INSTALL_PACKAGES` kaldırıldı mı?
- `targetSdkVersion=36` yazıldı mı?
- `bundletool.jar` mevcut mu?
- AAB `bundletool validate` ile geçerli mi?

---

## 2. İmza Stratejisi (kritik karar)

Play App Signing'de iki anahtar vardır:

- **App signing key:** Google'ın uygulamayı son kullanıcıya imzaladığı anahtar.
- **Upload key:** Sizin AAB'yi Play'e yüklerken kullandığınız anahtar.

Bu depo şu an `keystore/vezir-android.jks` ile AAB üretiyor. Play Console'da sihirbaz
açıldığında iki seçenek vardır:

### Seçenek A — Mevcut anahtarı app signing key olarak kullan (önerilen)

- Play App Signing'e girerken **"Use an existing key"** seçilir ve `vezir-android.jks`
  app signing key olarak yüklenir.
- Play, GitHub APK'sı ile **aynı imzayı** kullanır; aynı `com.tamekran.launcher`
  paketi iki kanalda da birbirini güncelleyebilir.
- Avantaj: Tek paket, tek kullanıcı kitlesi, kanal geçişi sorunsuz.
- Dikkat: Bu anahtarın yedeği ve parolası kaybolmamalı; Play Console dışında da saklanmalı.

### Seçenek B — Google yeni app signing key üretsin

- Play, uygulamayı Google'ın ürettiği anahtarla imzalar. GitHub APK'sı sizin anahtarınızla
  imzalanmaya devam eder.
- Aynı paket adıyla iki kanal arasında **geçiş yapılamaz** (imza uyuşmazlığı).
- Bu seçilirse Play için ayrı bir `applicationId` kullanılmalıdır
  (örn. `com.tamekran.launcher.play`). Bu, yeni bir ürün kimliği ve ayrı mağaza kaydı demektir.

> **Öneri:** Henüz Play'e yükleme yapılmadıysa **Seçenek A**. Böylece GitHub ve Play aynı
> imzayı paylaşır; ileride Play App Signing'in anahtar rotasyonu avantajından feragat edilir
> ama kanal bütünlüğü korunur.

### Upload key

- AAB'yi imzalamak için kullanılan anahtar. Play Console'da upload key olarak
  `vezir-android.jks` kullanılabilir; parola `keystore/playstore_signing.properties`
  veya `TAMEKRAN_KS_*` ortam değişkenlerinden okunur.
- `keystore/` gitignore'ludur; yedeklenmelidir.

---

## 3. Sürümleme

- `version.json` → `versionCode`, `versionName`, `apkSha256`, `history`.
- Her Play yüklemesinden önce `versionCode` artırılmalıdır; aynı kod ikinci kez yüklenemez.
- `--playstore` artık vc/vn değerlerini `version.json`'dan alır; sabit 1 kullanmaz.
- GitHub OTA ile Play aynı `version.json`'ı kullanır. Play yüklemesinden sonra GitHub
  kullanıcıları da yeni sürümü alır.

---

## 4. Yayın Adımları

1. **Play Console hesabı** ve uygulama kaydı (`com.tamekran.launcher`).
2. **Play App Signing** kararı (Bölüm 2).
3. **Uygulama içeriği** formları:
   - Gizlilik politikası: `https://github.com/devezir/tam-ekran/blob/main/PRIVACY.md`
   - Uygulama erişimi: Tüm özellikler girişsiz kullanılabilir.
   - Reklamlar: Hayır.
   - İçerik derecelendirmesi: Anketi doldurun (şiddet/cinsellik/uyuşturucu yok).
   - Hedef kitle: 13+ (çocuklara yönelik değil).
   - Haber uygulaması / COVID / devlet / finans / sağlık: Hayır.
4. **Veri güvenliği** formu: `politikalar-ve-veri-guvenligi.md` içindeki tabloyu kullanın.
5. **Mağaza kaydı**: `magaza-metinleri.md` + görseller.
6. **AAB yükle:** `releases/TamEkran_PlayStore_v<vn>_vc<vc>.aab`
7. **Test kanalları:** Internal testing → Closed testing → Production.
8. **Kademeli yayın:** İlk yayında %20 → %50 → %100; çökme/ANR oranlarını izleyin.

---

## 5. Yayın Öncesi Kontrol Listesi

- [ ] `python test.py` → 0 hata
- [ ] `python build.py` → 0 hata
- [ ] `python build.py --playstore` → AAB + validate OK
- [ ] AAB `versionCode` daha önce yüklenenden büyük
- [ ] `PRIVACY.md` GitHub `main` dalında erişilebilir (HTTP 200)
- [ ] Play App Signing kararı verildi ve anahtar yedeklendi
- [ ] `QUERY_ALL_PACKAGES` beyanı yapıldı
- [ ] AccessibilityService açıklaması ve kullanıcı onayı akışı hazır
- [ ] Bildirim dinleyici / kullanım istatistikleri / cihaz yöneticisi beyanları yapıldı
- [ ] Data Safety formu "veri toplanmıyor/paylaşılmıyor" ile tutarlı
- [ ] 512×512 ikon, 1024×500 öne çıkan görsel, en az 2 telefon ekran görüntüsü hazır
- [ ] Mağaza metinleri TR + EN
- [ ] Android 15/16 edge-to-edge ve geri tuşu davranışı gerçek cihazda test edildi
