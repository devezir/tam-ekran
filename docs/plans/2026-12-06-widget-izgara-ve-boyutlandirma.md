# Sistem Widget'ları İçin Tam Izgara, Uzun Basma ve Boyutlandırma Çerçevesi
- **Tarih:** 2026-12-06
- **Dal:** `feat/widget-izgara-ve-boyutlandirma`
- **Durum:** Onaylandı (`A + B + C`)

## 1. Amaç ve Kapsam
Sistem `AppWidget`'larını `widgetKapsayici` dikey listesinden çıkarıp `CellLayout` ızgarasına (`widget:<id>`) taşımak; uzun basma dokunmasını `TamEkranWidgetHostView` ile yakalayıp boş ekran menüsünü önlemek; sürükle-bırak ve 4 kenarlı yeniden boyutlandırma çerçevesi eklemek.

## 2. Mimari / Tasarım Kararları
- **A — `TamEkranWidgetHostView`:** `AppWidgetHostView` alt sınıfı `onInterceptTouchEvent` içinde `ViewConfiguration.getLongPressTimeout()` ile uzun basmayı yakalar; kısa dokunuş ve kaydırma widget'a gider, uzun basmada `onWidgetUzunBasildi` tetiklenir.
- **B — `widget:<id>` Izgara Modeli + Göç:** `MasaustuKaydi.turBelirle` `widget:` önekini `TUR_WIDGET` olarak tanır. `WidgetYoneticisi` mevcut `PREF_WIDGETLAR_JSON` kayıtlarını ilk yüklemede `MasaustuModelDeposu` içine taşır; `MasaustuGorunumKontrolcusu` sistem widget'larını doğrudan `CellLayout` hücresine `(cellX, cellY, spanX, spanY)` yerleştirir.
- **C — `WidgetBoyutlandirmaCercevesi`:** Seçilen widget etrafında 4 kenar tutamaçlı çerçeve çizilir; sürükleyince `spanX`/`spanY` güncellenir, `updateAppWidgetSize` çağrılır ve `MasaustuModelDeposu`na kaydedilir.

## 3. Adımlar ve Test Planı
- [ ] `TamEkranWidgetHostView.java` + `WidgetYoneticisi` `onCreateView`
- [ ] `MasaustuKaydi` / `MasaustuGorunumKontrolcusu` / `AnaEkranActivity` `widget:<id>` ızgara entegrasyonu ve göç
- [ ] `WidgetBoyutlandirmaCercevesi.java`
- [ ] `tests/KalicilikVeGocTestleri.java` birim testleri
- [ ] `python build.py` + `python test.py` doğrulaması ve `main`'e birleştirme
