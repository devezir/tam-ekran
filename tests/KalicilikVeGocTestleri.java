package tests;

import com.tamekran.launcher.AyarBankasi;
import com.tamekran.launcher.CellLayout;
import com.tamekran.launcher.DilYoneticisi;
import com.tamekran.launcher.DockYoneticisi;
import com.tamekran.launcher.KlasorKapakYoneticisi;
import com.tamekran.launcher.MasaustuButunlukDenetleyici;
import com.tamekran.launcher.MasaustuKaydi;
import com.tamekran.launcher.MasaustuModelDeposu;
import com.tamekran.launcher.MasaustuYoneticisi;
import com.tamekran.launcher.PaketDegisimAlicisi;
import com.tamekran.launcher.SuruklemeKontrolcusu;
import com.tamekran.launcher.SuruklemeVerisi;
import com.tamekran.launcher.UygulamaKilidiYoneticisi;
import com.tamekran.launcher.WidgetYoneticisi;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SahteBaglam (AyarBankasi.TestDepoSaglayici) kullanarak SharedPreferences bağımlı
 * Dock, Klasör Kapak Modu, Uygulama Kilidi ve AyarBankasi kalıcılık akışlarını JVM'de doğrular.
 */
public final class KalicilikVeGocTestleri {

    public interface Dogrulayici {
        void dogrula(String testAdi, boolean kosul);
    }

    private KalicilikVeGocTestleri() {}

    public static void calistir(Dogrulayici d) {
        System.out.println("\n[21/21] SahteBaglam ile Kalıcılık ve Depo Testleri:");
        File geciciKlasor = new File(System.getProperty("java.io.tmpdir"), "tamekran_test_" + System.currentTimeMillis());
        SahteBaglam sahte = new SahteBaglam(geciciKlasor);
        AyarBankasi.setTestSaglayici(sahte);
        try {
            // 1. DockYoneticisi kalıcı kayıt, ekleme ve silme
            DockYoneticisi.dockKaydet(null, Arrays.asList("com.app.bir/Main", "com.app.iki/Main"));
            List<String> yuklenenDock = DockYoneticisi.dockYukle(null);
            d.dogrula("Kalıcılık Dock: 2 öğe kaydedilip geri okundu", yuklenenDock.size() == 2);
            DockYoneticisi.docktanKaldir(null, "com.app.bir/Main");
            d.dogrula("Kalıcılık Dock: Kaldırma sonrası 1 öğe kaldı", DockYoneticisi.dockYukle(null).size() == 1);

            // 2. KlasorKapakYoneticisi kalıcı istisna önceliği
            KlasorKapakYoneticisi.setGenelKapakModu(null, true);
            KlasorKapakYoneticisi.setKlasorKapakModu(null, "k_99", false);
            d.dogrula("Kalıcılık Kapak Modu: Genel açıkken klasöre özel kapatma kalıcı olur",
                    !KlasorKapakYoneticisi.isKlasorKapakModu(null, "k_99"));
            d.dogrula("Kalıcılık Kapak Modu: İstisnasız klasör genel ayarı izler",
                    KlasorKapakYoneticisi.isKlasorKapakModu(null, "k_100"));

            // 3. V2 model önbelleği sıfırlama (v2ModeliniSifirla)
            AyarBankasi.putString(null, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, "[{\"pkg\":\"x\"}]");
            MasaustuModelDeposu.v2ModeliniSifirla(null);
            d.dogrula("Kalıcılık V2 Sıfırlama: PREF_MODEL_V2_KLASIK temizlendi",
                    AyarBankasi.getString(null, MasaustuModelDeposu.PREF_MODEL_V2_KLASIK, null) == null);

            // 4. UygulamaKilidiYoneticisi kalıcı JSON kaydı
            UygulamaKilidiYoneticisi.pinBelirle(null, "1234");
            d.dogrula("UygulamaKilidiYoneticisi: PIN ayarlandı ve doğrulandı",
                    UygulamaKilidiYoneticisi.pinAyarliMi(null) && UygulamaKilidiYoneticisi.pinDogrula(null, "1234"));
            UygulamaKilidiYoneticisi.kilitle(null, "com.gizli.app");
            d.dogrula("UygulamaKilidiYoneticisi: Kilitlenen paket kalıcı olarak kilitli görünür",
                    UygulamaKilidiYoneticisi.kilitliMi(null, "com.gizli.app"));
            UygulamaKilidiYoneticisi.kilidiKaldir(null, "com.gizli.app");
            d.dogrula("UygulamaKilidiYoneticisi: Kilidi kaldırılan paket açılır",
                    !UygulamaKilidiYoneticisi.kilitliMi(null, "com.gizli.app"));

            // 5. Masaüstü Doluluk, Taşma ve Sınır Senaryoları
            System.out.println("\n[22/22] Masaüstü Doluluk, Taşma ve Sınır Senaryoları:");

            // 5a. V2 Klasör silinip masaüstüne dökülürken sayfa 0 doluysa (3x3 = 9 hücre) taşanlar Sayfa 2'ye akar
            MasaustuModelDeposu.ModelDurumu doluDurum = new MasaustuModelDeposu.ModelDurumu();
            doluDurum.toplamSayfa = 1;
            doluDurum.sutun = 3;
            doluDurum.satir = 3; // Minimum geçerli ızgara: 3x3 = 9 hücre
            String kDolu = MasaustuModelDeposu.bosKlasorOlusturBellek(doluDurum, 0, "DoluKlasor"); // (0,0)
            MasaustuModelDeposu.klasoreUygulamaEkleBellek(doluDurum, kDolu, "com.t1/Main");
            MasaustuModelDeposu.klasoreUygulamaEkleBellek(doluDurum, kDolu, "com.t2/Main");
            int idx = 1;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (r == 0 && c == 0) continue;
                    doluDurum.ogeler.add(new MasaustuKaydi("d" + idx, MasaustuKaydi.TUR_UYGULAMA,
                            "com.d" + idx + "/Main", "D" + idx, MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                    idx++;
                }
            }
            MasaustuModelDeposu.klasoruSilVeMasaustuneDokBellek(doluDurum, kDolu);
            d.dogrula("Dolu Sayfada Klasör Çözülmesi: İlk öğe boşalan (0,0)'ı alır, taşan 1 öğe Sayfa 2'ye geçer",
                    doluDurum.toplamSayfa == 2
                    && doluDurum.sayfaOgeleri(0).size() == 9
                    && doluDurum.sayfaOgeleri(1).size() == 1);

            // 5b. Çoklu hücreli Widget (2x1) varken dolu hücrelere simge yerleşemez
            List<MasaustuYoneticisi.MasaustuOgesi> widgetSayfa = new ArrayList<MasaustuYoneticisi.MasaustuOgesi>();
            widgetSayfa.add(new MasaustuYoneticisi.MasaustuOgesi("arac:serit_arama", 0, 0, 2, 1));
            widgetSayfa.add(new MasaustuYoneticisi.MasaustuOgesi("com.cakisan/Main", 1, 0, 1, 1));
            MasaustuButunlukDenetleyici.hucreCakismalariniOnar(widgetSayfa, 2, 2);
            MasaustuYoneticisi.MasaustuOgesi onarilan = widgetSayfa.get(1);
            d.dogrula("Widget Çarpışma Koruması: (1,0)'daki simge 2x1 widget altındaki boş satıra (y=1) kaydırılır",
                    onarilan.cellY == 1);

            // 5c. Izgara küçültme (4x4 -> 2x2) sonrası taşan öğeler yeni koordinatlara sığdırılır
            List<MasaustuYoneticisi.MasaustuOgesi> kucultSayfa = new ArrayList<MasaustuYoneticisi.MasaustuOgesi>();
            kucultSayfa.add(new MasaustuYoneticisi.MasaustuOgesi("com.s1/Main", 0, 0));
            kucultSayfa.add(new MasaustuYoneticisi.MasaustuOgesi("com.s2/Main", 3, 3));
            MasaustuButunlukDenetleyici.hucreCakismalariniOnar(kucultSayfa, 2, 2);
            MasaustuYoneticisi.MasaustuOgesi s2 = kucultSayfa.get(1);
            d.dogrula("Izgara Küçültme: (3,3) koordinatındaki simge 2x2 sınırları içine (cx<2, cy<2) taşınır",
                    s2.cellX >= 0 && s2.cellX < 2 && s2.cellY >= 0 && s2.cellY < 2);

            // 5d. İki katmanlı modda PREF_OTOMATIK_MASAUSTUNE_EKLE varsayılanı true, kapatıldığında kalıcı false olur
            boolean varsayilanOtoEkle = AyarBankasi.getBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
            AyarBankasi.putBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, false);
            boolean guncelOtoEkle = AyarBankasi.getBoolean(null, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
            d.dogrula("Otomatik Masaüstüne Ekle: Varsayılan true, kapatılınca kalıcı false",
                    varsayilanOtoEkle && !guncelOtoEkle);

            // 5e. V2 Model Bütünlük: Sayfa 0 tamamen doluyken (3x3=9) fazladan eklenen sınır dışı öğe Sayfa 1'e değil mevcut sayfaya sıkışmaz/bozulmaz
            MasaustuModelDeposu.ModelDurumu tasmaDurum = new MasaustuModelDeposu.ModelDurumu();
            tasmaDurum.toplamSayfa = 1;
            tasmaDurum.sutun = 3;
            tasmaDurum.satir = 3;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    tasmaDurum.ogeler.add(new MasaustuKaydi("f_" + r + "_" + c, MasaustuKaydi.TUR_UYGULAMA,
                            "com.f." + r + "." + c + "/Main", "F", MasaustuKaydi.CONTAINER_MASAUSTU, 0, c, r, 1, 1));
                }
            }
            // Sınır dışı 10. öğe (sayfa=0, cellX=0, cellY=3)
            tasmaDurum.ogeler.add(new MasaustuKaydi("f_extra", MasaustuKaydi.TUR_UYGULAMA,
                    "com.f.extra/Main", "Extra", MasaustuKaydi.CONTAINER_MASAUSTU, 0, 0, 3, 1, 1));
            MasaustuModelDeposu.butunlukDogrulaVeOnar(tasmaDurum);
            d.dogrula("V2 Dolu Sayfa Bütünlük: Taşan 10. öğe sayfa sınırını bozmadan korunur veya taşınır",
                    tasmaDurum.ogeler.size() == 10);

            // 5f. İki katmanlı modda varsayılan sayfa doluysa sonraki sayfada boş yer bulma (Senaryo 1)
            Map<Integer, List<MasaustuYoneticisi.MasaustuOgesi>> ikiKatmanHarita =
                    new HashMap<Integer, List<MasaustuYoneticisi.MasaustuOgesi>>();
            List<MasaustuYoneticisi.MasaustuOgesi> s0 = new ArrayList<MasaustuYoneticisi.MasaustuOgesi>();
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    s0.add(new MasaustuYoneticisi.MasaustuOgesi("com.s0." + r + "." + c, c, r));
                }
            }
            ikiKatmanHarita.put(0, s0);
            ikiKatmanHarita.put(1, new ArrayList<MasaustuYoneticisi.MasaustuOgesi>());
            int[] sonuc1 = MasaustuYoneticisi.bosYerVeyaYeniSayfaBul(ikiKatmanHarita, 0, 2, 3, 3);
            d.dogrula("Dolu Sayfa Sonraki Sayfaya Akış: Sayfa 0 doluysa Sayfa 1 (0,0) seçilir",
                    sonuc1[0] == 1 && sonuc1[1] == 0 && sonuc1[2] == 0 && sonuc1[3] == 2);

            // 5g. İki katmanlı modda tüm sayfalar doluysa otomatik yeni sayfa açma (Senaryo 2)
            List<MasaustuYoneticisi.MasaustuOgesi> s1 = ikiKatmanHarita.get(1);
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    s1.add(new MasaustuYoneticisi.MasaustuOgesi("com.s1." + r + "." + c, c, r));
                }
            }
            int[] sonuc2 = MasaustuYoneticisi.bosYerVeyaYeniSayfaBul(ikiKatmanHarita, 0, 2, 3, 3);
            d.dogrula("Tüm Sayfalar Dolu Yeni Sayfa: Sayfa 2 (indeks 2) açılır ve toplam 3 sayfa olur",
                    sonuc2[0] == 2 && sonuc2[1] == 0 && sonuc2[2] == 0 && sonuc2[3] == 3);

            // 5h. Sürükleme hedef modu kuralları (Klasörleme vs Widget Engeli)
            d.dogrula("Sürükleme Hedefi: Uygulama -> Uygulama klasörleme halkası (HEDEF_KLASOR)",
                    CellLayout.suruklemeHedefModuHesapla(false, false, true, false, false, false, false) == CellLayout.HEDEF_KLASOR);
            d.dogrula("Sürükleme Hedefi: Widget -> Widget bırakma engellenir (HEDEF_ENGELLI)",
                    CellLayout.suruklemeHedefModuHesapla(true, false, true, true, false, false, false) == CellLayout.HEDEF_ENGELLI);
            d.dogrula("Sürükleme Hedefi: Uygulama -> Widget bırakma engellenir (HEDEF_ENGELLI)",
                    CellLayout.suruklemeHedefModuHesapla(false, false, true, true, false, false, false) == CellLayout.HEDEF_ENGELLI);
            d.dogrula("Sürükleme Hedefi: Boş alana bırakma (HEDEF_BOS)",
                    CellLayout.suruklemeHedefModuHesapla(true, false, false, false, false, false, true) == CellLayout.HEDEF_BOS);

            // 5i. Widget seçici gruplama, sıralama ve arama filtresi testleri
            List<WidgetYoneticisi.EkranAraciOgesi> wOgeler = new ArrayList<WidgetYoneticisi.EkranAraciOgesi>();
            WidgetYoneticisi.EkranAraciOgesi w1 = new WidgetYoneticisi.EkranAraciOgesi();
            w1.paketAdi = "com.saat"; w1.uygulamaAdi = "Saat"; w1.aracAdi = "Dijital Saat";
            WidgetYoneticisi.EkranAraciOgesi w2 = new WidgetYoneticisi.EkranAraciOgesi();
            w2.paketAdi = "com.saat"; w2.uygulamaAdi = "Saat"; w2.aracAdi = "Analog Saat";
            WidgetYoneticisi.EkranAraciOgesi w3 = new WidgetYoneticisi.EkranAraciOgesi();
            w3.paketAdi = "com.hava"; w3.uygulamaAdi = "Hava Durumu"; w3.aracAdi = "Günlük Tahmin";
            wOgeler.add(w1);
            wOgeler.add(w2);
            wOgeler.add(w3);

            List<WidgetYoneticisi.WidgetGrubu> gruplar = WidgetYoneticisi.gruplaVeSirala(wOgeler);
            d.dogrula("Widget Gruplama: 3 widget 2 uygulama grubunda alfabetik sıralanır (Hava Durumu -> Saat)",
                    gruplar.size() == 2 && "Hava Durumu".equals(gruplar.get(0).uygulamaAdi)
                    && "Saat".equals(gruplar.get(1).uygulamaAdi)
                    && gruplar.get(1).widgetlar.size() == 2
                    && "Analog Saat".equals(gruplar.get(1).widgetlar.get(0).aracAdi));
            d.dogrula("Widget Arama Filtresi: Alt widget adıyla (Dijital) uygulama grubunu bulur",
                    WidgetYoneticisi.filtreleGruplar(gruplar, "dijital").size() == 1);
            d.dogrula("Widget İçi Filtre: Saat içinde 'analog' 1 sonuç döner",
                    WidgetYoneticisi.filtreleWidgetlar(gruplar.get(1).widgetlar, "analog").size() == 1);

            // 5j. Sürükleme kaldırma kuralı (Masaüstü/Dock gizlenir, Çekmece gizlenmez)
            d.dogrula("Sürükleme Kaldırma: Masaüstü ve Dock kaynağı gizlenir, Çekmece gizlenmez",
                    SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_MASAUSTU)
                    && SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_DOCK)
                    && !SuruklemeKontrolcusu.kaynakGorunumuGizlenmeliMi(SuruklemeVerisi.KAYNAK_CEKMECE));

            // 5k. Sistem widget'ları (widget:<id>) TUR_WIDGET olarak tanınır
            d.dogrula("Widget Izgara Modeli: widget:42 TUR_WIDGET olarak tanınır",
                    MasaustuKaydi.turBelirle("widget:42") == MasaustuKaydi.TUR_WIDGET);

            // 5l. DilYoneticisi: yayın kapsamı Sistem + TR + EN (diğerleri docs/i18n-wip'te)
            d.dogrula("DilYoneticisi: 3 seçenek (Sistem + TR + EN) ve Locale dönüşümü doğru",
                    DilYoneticisi.DIL_KODLARI.length == 3
                    && "en".equals(DilYoneticisi.localeOlustur("en").getLanguage())
                    && "tr".equals(DilYoneticisi.localeOlustur("tr").getLanguage())
                    && DilYoneticisi.localeOlustur("") == null
                    && "Sistem Dili (Otomatik)".equals(DilYoneticisi.getDilAdi("bilinmeyen")));
        } finally {
            AyarBankasi.setTestSaglayici(null);
            diziniSil(geciciKlasor);
        }
    }

    private static void diziniSil(File f) {
        if (f == null || !f.exists()) return;
        File[] cocuklar = f.listFiles();
        if (cocuklar != null) {
            for (File c : cocuklar) {
                diziniSil(c);
            }
        }
        f.delete();
    }
}
