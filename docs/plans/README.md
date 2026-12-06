# Tam Ekran — Tasarım ve Uygulama Planları (`docs/plans/`)

Büyük özellikler, mimari değişiklikler ve çok adımlı refaktörler için kalıcı karar arşivi.

## Dosya Adlandırma
`YYYY-MM-DD-<kisa-konu>.md` (örn. `2026-11-27-akis-tasarim-felsefesi.md`)

## Plan Şablonu
```markdown
# <Başlık>
- **Tarih:** YYYY-MM-DD
- **Dal:** `feat/<konu>` (veya `main`)
- **Durum:** Taslak | Onaylandı | Tamamlandı

## 1. Amaç ve Kapsam
Kısa problem tanımı ve hedeflenen çıktı.

## 2. Mimari / Tasarım Kararları
`SPEC.md` ile uyum, seçilen yaklaşım ve vazgeçilen alternatifler.

## 3. Adımlar ve Test Planı
- [ ] `tests/` altında eklenecek birim testleri
- [ ] Uygulanacak dosya değişiklikleri
- [ ] `python build.py` + `python test.py` doğrulaması
```
