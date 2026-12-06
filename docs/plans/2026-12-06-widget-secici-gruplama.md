# Gruplu ve Aramalı Widget Seçici (2 Aşamalı Akış)
- **Tarih:** 2026-12-06
- **Dal:** `main`
- **Durum:** Onaylandı (`1a, 2a, 3a`)

## 1. Amaç ve Kapsam
Widget eklerken 50–100+ widget'ı tek düz listede göstermek yerine, önce widget sağlayabilen uygulamaları listelemek; seçilen uygulamanın widget'larını aynı koyu diyalog içinde göstermek ve üstte canlı arama filtresi sunmak.

## 2. Mimari / Tasarım Kararları
- **Saf Java Gruplama (`WidgetGrubu` + `gruplaVeSirala`):** `EkranAraciOgesi` listesini `paketAdi` (yoksa `uygulamaAdi`) bazında gruplar, her grubun içindeki widget'ları ve grupları alfabetik sıralar.
- **2 Aşamalı Tek Diyalog (`1a, 2a`):** Aşama 1'de uygulamalar (`Simge + Uygulama Adı + "N araç"`), Aşama 2'de seçilen uygulamanın widget'ları (`aracAdi + boyutMetni`) gösterilir. Alt barda Tasarım Felsefesi'ne uygun `AkisSatiriLayout` + `ArayuzYardimcisi.dugmeOlustur(...)` (`← Uygulamalar` ve `İptal`) kullanılır.
- **Canlı Arama (`3a`):** Aşama 1'de hem uygulama adını hem içindeki widget adlarını, Aşama 2'de o uygulamanın widget'larını anlık filtreler.

## 3. Adımlar ve Test Planı
- [ ] `WidgetYoneticisi.java`: `WidgetGrubu`, `gruplaVeSirala`, `filtreleGruplar` ve 2 aşamalı koyu seçici
- [ ] `tests/KalicilikVeGocTestleri.java`: Gruplama, sıralama ve arama filtresi birim testleri
- [ ] `python build.py` + `python test.py` doğrulaması
