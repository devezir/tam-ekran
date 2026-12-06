# Sürükleme Canlı Hedef Önizlemesi ve Widget Bırakma Koruması
- **Tarih:** 2026-12-05
- **Dal:** `main`
- **Durum:** Onaylandı

## 1. Amaç ve Kapsam
Sürükle-bırak sırasında kullanıcıya parmağının altındaki hedefin ne yapacağını canlı göstermek (klasörleme halkası, boş hücre çerçevesi, geçersiz/dolu alan uyarısı) ve widget üzerine widget/simge bırakılmasını engellemek.

## 2. Mimari / Tasarım Kararları
- `CellLayout` üzerine sıfır kütüphaneli (saf `Canvas` + `Paint`) `setSuruklemeHedefi(cellX, cellY, spanX, spanY, mod)` ve `suruklemeHedefiniTemizle()` eklenir (`HEDEF_YOK=0`, `HEDEF_BOS=1`, `HEDEF_KLASOR=2`, `HEDEF_ENGELLI=3`).
- `SuruklemeKontrolcusu` (`ACTION_DRAG_LOCATION`) parmağın ekran koordinatını `SuruklemeDinleyicisi.onMasaustuSurukleniyor(veri, screenX, screenY)` üzerinden `AnaEkranActivity`'ye iletir; `ACTION_DROP` ve `ACTION_DRAG_ENDED` anında `onSuruklemeBitti()` ile temizler.
- Saf Java karar mantığı (`hedefModuHesapla`) birim testleriyle doğrulanır; widget veya dolu `spanX x spanY` alanına bırakma engellenir.

## 3. Adımlar ve Test Planı
- [ ] `CellLayout.java` canlı önizleme çizimi
- [ ] `SuruklemeKontrolcusu.java` + `AnaEkranActivity.java` canlı güncelleme ve widget bırakma engeli
- [ ] `tests/KalicilikVeGocTestleri.java` birim testleri
- [ ] `python build.py` + `python test.py` doğrulaması
