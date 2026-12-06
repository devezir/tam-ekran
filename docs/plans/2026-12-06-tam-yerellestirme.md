# Tam Yerelleştirme (Hardcoded Metinlerin Taşınması) — Plan

- **Tarih:** 2026-12-06
- **Durum:** Faz 1 tamamlandı (2026-12-06); Faz 2-4 planlı
- **Dal önerisi:** `feat/tam-yerellestirme`
- **İlgili:** `GELISIM_LISTESI.md` → "Sabit Metinlerin `strings.xml`'e Taşınması"

## 1. Sorun

Arayüzde Türkçe + İngilizce desteği var; ancak birçok metin `strings.xml` yerine doğrudan
layout ve Java içine yazılmış. Bu yüzden İngilizce seçildiğinde bazı ekranlar hâlâ Türkçe.

Ölçülen mevcut durum (2026-12-06):

| Kaynak | Sabit metin |
|---|---|
| `res/layout/*.xml` (`text`, `hint`, `title`, `contentDescription`) | 146 (4 dosya) |
| Java UI çağrıları (`setText`, `setTitle`, `setMessage`, toast, diyalog butonları) | 241 satır (28 dosya) |

En yoğun dosyalar: `activity_ayarlar.xml` (88), `diyalog_izgara_kalibrasyonu.xml` (32),
`diyalog_guvenli_alan.xml` (18), `AyarlarActivity.java` (42), `AnaEkranActivity.java` (16).

## 2. İlkeler

- Metinler `res/values/strings.xml` (TR) ve `res/values-en/strings.xml` (EN) altına taşınır.
- Dinamik parçalar `%1$s`, `%1$d` gibi **format string** olarak tanımlanır; Java tarafında
  `getString(R.string.anahtar, deger)` kullanılır.
- Emoji ve simgeler metnin parçasıysa çeviriye dahil edilir; yalnızca dil değişince
  değişmeyen sabitler korunur.
- `test.py` dil guard'ı zaten eksik/fazla anahtar, placeholder paritesi ve çevrilmemiş
  metni reddediyor; yeni anahtarlar bu kapıdan geçmeden birleştirilmez.
- Bir dosya bitmeden diğerine geçilmez; her faz sonunda `python test.py` + `python build.py`.

## 3. Fazlar

### Faz 1 — Ayarlar ekranı (en görünür eksik) ✅
- [x] `res/layout/activity_ayarlar.xml`: 79 metin `@string/...` kaynağına taşındı
  (kalan 8 metin yalnızca `▸` yön simgesi).
- [x] `AyarlarActivity.java`: dinamik buton etiketleri, diyalog başlıkları, toast'lar
  ve sürüm satırı `getString(...)` ile kaynaklardan okunuyor.
- [x] Seçenek listeleri `string-array` kaynaklarına taşındı: tema renkleri, arama
  sağlayıcıları, klasör/geçiş/dock/çekmece sıralaması, yazı stili/boyutu, simge şekli,
  hareket ve sallama eylemleri.
- [x] TR + EN paritesi (`test.py` dil guard'ı) ve `python build.py` doğrulandı.
- Kabul: Ayarlar ana ekranı tamamen İngilizce; TR'de metin kaybı yok. Alt diyaloglar
  (uygulama gizleme, sekme yönetimi, PIN, kalibratör) Faz 2-3 kapsamında.

### Faz 2 — Ana ekran, arama ve çekmece
- `AnaEkranActivity.java`, `AramaVeCekmeceKontrolcusu.java`, `GeriAlKontrolcusu.java`,
  `ArayuzYardimcisi.java`, `MasaustuGorunumKontrolcusu.java`.
- "Sayfa N", "X kaldırıldı", "Y taşındı" gibi dinamik metinler format string olur.

### Faz 3 — Araçlar ve diyaloglar
- `FenerYoneticisi`, `EkranKilitleyici`, `ApkPaylasimYardimcisi`, `HizliEylemlerDiyalogu`,
  `BildirimYoneticisi`, `Widget` seçici ve kalan diyaloglar.
- `diyalog_guvenli_alan.xml` + `diyalog_izgara_kalibrasyonu.xml` (50 metin).

### Faz 4 — Kalan layout'lar ve doğrulama
- `activity_ana_ekran.xml` ve kalan tüm layout metinleri.
- `test.py`'ye **bilgilendirici** (build'i durdurmayan) sabit metin sayacı eklenir;
  sayı sıfıra yaklaştıkça faz kapanışı ölçülür.
- Son adımda sayaç sıfırlanınca kontrol **zorunlu** hale getirilir.

## 4. Test Planı

- Her fazda: `python test.py` (dil guard + 322 birim testi) ve `python build.py`.
- TR/EN için `Ayarlar → Dil` üzerinden ekran ekran görsel kontrol.
- Format string'lerde eksik argüman riskine karşı birim testi: `String.format` çağrıları
  için en az bir örnek test (`tests/`).
- Placeholder paritesi `test.py` tarafından otomatik denetlenir.

## 5. Riskler

- **Yanlış context:** Toast'larda `context`, diyaloglarda `activity` kullanılmalı; toplu
  arama-değiştirme yerine dosya bazlı dikkatli düzenleme yapılır.
- **Uzun string birleştirmeleri:** Format string'e çevrilirken argüman sırası korunmalı.
- **Layout önizlemeleri:** Java çalışma anında üzerine yazdığı için yalnızca XML taşımak
  yetmez; Java tarafı da aynı fazda taşınmalı.
- **Kapsam kayması:** Fazlar ayrı commit'ler halinde ilerletilir; tek dev commit yapılmaz.
