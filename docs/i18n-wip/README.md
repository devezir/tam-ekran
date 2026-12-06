# Tamamlanmamış Çeviri Taslakları

Bu dizin, `res/values-*` altından **bilinçli olarak çıkarılmış** çeviri taslaklarını içerir.

- 2026-12-06 itibarıyla her dilde 118 anahtarın **108'i Türkçe ile birebir aynıydı**;
  yalnızca 10 metin çevrilmişti. Bu haliyle yayınlanması Play Store'da yanlış dil iddiası
  ve düşük kalite algısı yaratacağı için derleme dışına alındı.
- Şu anda yayınlanan diller: **Türkçe (`values`) + İngilizce (`values-en`)**.
- Bir dili yeniden etkinleştirmek için:
  1. İlgili `values-<dil>/strings.xml` dosyasını buradan `res/` altına taşıyın.
  2. Eksik anahtarları ve çevrilmemiş metinleri tamamlayın.
  3. `DilYoneticisi.DIL_KODLARI` / `DIL_ADLARI` listesine ekleyin.
  4. `python test.py` çalıştırın; guard eksik/fazla anahtar, placeholder uyumsuzluğu ve
     çevrilmemiş metin varsa derlemeyi durdurur.

> Not: Uygulama içinde hâlâ layout ve Java içinde sabit Türkçe metinler bulunuyor.
> Bu taslakları tamamlamadan önce o metinlerin `strings.xml`'e taşınması gerekir;
> aksi halde çeviri oranı düşük görünür.
