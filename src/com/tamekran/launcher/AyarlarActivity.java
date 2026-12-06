package com.tamekran.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tam Ekran - Başlatıcı Ayarları (Nova Seviyesi Özelleştirme)
 * Saf Java, %100 Türkçe, sıfır kütüphane bağımlılığı.
 */
public class AyarlarActivity extends Activity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(DilYoneticisi.uygula(newBase));
    }

    public static final String AYARLAR_PREF = AyarBankasi.AYARLAR_PREF;
    public static final String ANAHTAR_IZGARA_SUTUN = AyarBankasi.ANAHTAR_IZGARA_SUTUN;
    public static final String ANAHTAR_IZGARA_SATIR = AyarBankasi.ANAHTAR_IZGARA_SATIR;
    public static final String ANAHTAR_CEKMECE_SUTUN = AyarBankasi.ANAHTAR_CEKMECE_SUTUN;
    public static final String ANAHTAR_CEKMECE_SATIR = AyarBankasi.ANAHTAR_CEKMECE_SATIR;
    public static final String PREF_TAM_EKRAN_MODU = AyarBankasi.PREF_TAM_EKRAN_MODU;
    public static final String PREF_SIK_KULLANILANLAR_MODU = AyarBankasi.PREF_SIK_KULLANILANLAR_MODU;

    private SharedPreferences ayarlar;
    private TextView yaziDurum;
    private TextView yaziAktifPaket;
    private TextView yaziGizliSayisi;

    private Button dugmeMasaustuModu;
    private Button dugmeVarsayilanBaslatici;
    private static final int REQUEST_DOSYADAN_YEDEK = 4001;

    private SimgePaketiYoneticisi simgeMotoru;

    private interface SecimAksiyonu {
        void secildi(int which);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ayarlar);

        ayarlar = AyarBankasi.getAyarlar(this);
        simgeMotoru = new SimgePaketiYoneticisi(this);

        bilesenleriAyarla();
    }

    @Override
    protected void onResume() {
        super.onResume();
        durumlariGuncelle();
    }

    private void bilesenleriAyarla() {
        akordeonlariVeAramayiAyarla();

        Button dugmeGeri = (Button) findViewById(R.id.dugme_geri);
        if (dugmeGeri != null) {
            dugmeGeri.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // --- HIZLI İŞLEM: Varsayılan Başlatıcı ---
        dugmeVarsayilanBaslatici = (Button) findViewById(R.id.dugme_varsayilan_baslatici);
        if (dugmeVarsayilanBaslatici != null) {
            dugmeVarsayilanBaslatici.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SistemAraclariYardimcisi.varsayilanBaslaticiAyarla(AyarlarActivity.this);
                }
            });
        }

        // --- KATEGORİ 1: Masaüstü ---
        dugmeMasaustuModu = (Button) findViewById(R.id.dugme_masaustu_modu);
        if (dugmeMasaustuModu != null) {
            dugmeMasaustuModu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_klasik_mod),
                        getString(R.string.ay_tek_katman_mod)
                    };
                    int aktif = MasaustuYoneticisi.getMasaustuModu(AyarlarActivity.this);
                    AyarDiyalogYardimcisi.tekliSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_ana_ekran_duzeni), secenekler, aktif, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which != MasaustuYoneticisi.getMasaustuModu(AyarlarActivity.this)) {
                                MasaustuYoneticisi.setMasaustuModu(AyarlarActivity.this, which);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                String msg = (which == MasaustuYoneticisi.MOD_TEK_KATMAN_SERP)
                                    ? getString(R.string.ay_tek_katman_secildi)
                                    : getString(R.string.ay_klasik_secildi);
                                ArayuzYardimcisi.toastUzun(AyarlarActivity.this, msg);
                            }
                        }
                    });
                }
            });
        }

        Button dugmeSayfaSayisi = (Button) findViewById(R.id.dugme_sayfa_sayisi);
        if (dugmeSayfaSayisi != null) {
            dugmeSayfaSayisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final int[] degerler = new int[]{1, 2, 3, 4, 5, 7};
                    final String[] secenekler = new String[degerler.length];
                    for (int i = 0; i < degerler.length; i++) {
                        secenekler[i] = getString(R.string.ay_sayfa_secenegi, degerler[i]);
                    }
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_masaustu_sayfa_sayisi), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            MasaustuYoneticisi.setSayfaSayisi(AyarlarActivity.this, degerler[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_sayfa_guncellendi, degerler[which]));
                        }
                    });
                }
            });
        }

        baglaToggle(R.id.dugme_sonsuz_kaydirma, MasaustuYoneticisi.PREF_SONSUZ_KAYDIRMA, false);
        baglaSecim(R.id.dugme_arama_motoru, getString(R.string.ay_arama_saglayicisi), getResources().getStringArray(R.array.dizi_arama_motorlari), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AramaMotoruYoneticisi.setAktifMotor(AyarlarActivity.this, which);
            }
        });
        baglaToggle(R.id.dugme_masaustu_kilit, YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false);
        baglaToggle(R.id.dugme_dock_gorunurluk, YedeklemeYoneticisi.PREF_DOCK_GORUNUR, true);

        Button dugmeDockSayisi = (Button) findViewById(R.id.dugme_dock_sayisi);
        if (dugmeDockSayisi != null) {
            dugmeDockSayisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_dock_studyosu_secenek),
                        getString(R.string.ay_simge_adedi, 3),
                        getString(R.string.ay_simge_adedi_varsayilan, 4),
                        getString(R.string.ay_simge_adedi, 5),
                        getString(R.string.ay_simge_adedi, 6),
                        getString(R.string.ay_simge_adedi, 7)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_dock_simge_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                            } else {
                                int[] degerler = new int[]{0, 3, 4, 5, 6, 7};
                                AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, degerler[which]));
                                durumlariGuncelle();
                            }
                        }
                    });
                }
            });
        }

        Button dugmeDockYuksekligi = (Button) findViewById(R.id.dugme_dock_yuksekligi);
        if (dugmeDockYuksekligi != null) {
            dugmeDockYuksekligi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_dock_studyosu_secenek2),
                        getString(R.string.ay_dp_kompakt), getString(R.string.ay_dp_sade),
                        getString(R.string.ay_dp_standart), getString(R.string.ay_dp_ferah),
                        getString(R.string.ay_dp_genis)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_dock_ayarlari), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_DOCK_KALIBRATORU, -1);
                            } else {
                                int[] degerler = new int[]{0, 56, 64, 72, 80, 88};
                                AyarBankasi.setDockYuksekligi(AyarlarActivity.this, degerler[which]);
                                durumlariGuncelle();
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_gecis_efekti, getString(R.string.ay_gecis_efekti), getResources().getStringArray(R.array.dizi_gecis_efektleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AyarBankasi.editorKaydet(ayarlar.edit().putInt(YedeklemeYoneticisi.PREF_GECIS_EFEKTI, which));
            }
        });

        baglaSecim(R.id.dugme_klasor_sekli, getString(R.string.ay_klasor_sekli), getResources().getStringArray(R.array.dizi_klasor_sekilleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                KlasorSimgeUretici.setKlasorSekli(AyarlarActivity.this, which);
            }
        });

        Button dugmeMasaustuDolgu = (Button) findViewById(R.id.dugme_masaustu_dolgu);
        if (dugmeMasaustuDolgu != null) {
            dugmeMasaustuDolgu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_guvenli_alan_baslat),
                        getString(R.string.ay_kucuk_6),
                        getString(R.string.ay_standart_14),
                        getString(R.string.ay_genis_22),
                        getString(R.string.ay_sifirla_0)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_guvenli_alan), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1);
                            } else {
                                int[] degerler = new int[]{0, 6, 14, 22, 0};
                                int val = degerler[which];
                                GuvenliAlanYoneticisi.kaydet(AyarlarActivity.this, val, val, val, val);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_kenar_guncellendi, val));
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_dock_stili, getString(R.string.ay_dock_stili), getResources().getStringArray(R.array.dizi_dock_stilleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                DockArkaPlanYoneticisi.setStil(AyarlarActivity.this, which);
            }
        });

        baglaToggle(R.id.dugme_otomatik_masaustune_ekle, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true);
        baglaToggle(R.id.dugme_duvar_kagidi_kaydirma, YedeklemeYoneticisi.PREF_DUVAR_KAGIDI_KAYDIRMA, true);
        baglaToggle(R.id.dugme_klasor_kapak_modu, KlasorKapakYoneticisi.PREF_KLASOR_KAPAK_MODU_GENEL, false);

        // --- KATEGORİ 2: Simgeler ve Bildirim Rozetleri ---
        Button dugmeBildirimRozetleri = (Button) findViewById(R.id.dugme_bildirim_rozetleri);
        if (dugmeBildirimRozetleri != null) {
            dugmeBildirimRozetleri.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_rozet_kapali),
                        getString(R.string.ay_rozet_sayi),
                        getString(R.string.ay_rozet_nokta)
                    };
                    final int[] degerler = new int[]{
                        BildirimYoneticisi.ROZET_KAPALI,
                        BildirimYoneticisi.ROZET_SAYI,
                        BildirimYoneticisi.ROZET_NOKTA
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_bildirim_rozet_turu), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            int secilen = degerler[which];
                            BildirimYoneticisi.setRozetTuru(AyarlarActivity.this, secilen);
                            durumlariGuncelle();

                            if (secilen != BildirimYoneticisi.ROZET_KAPALI && !BildirimYoneticisi.izinVerildiMi(AyarlarActivity.this)) {
                                AyarDiyalogYardimcisi.onayDiyalogu(AyarlarActivity.this,
                                    getString(R.string.ay_bildirim_erisimi),
                                    getString(R.string.ay_bildirim_erisimi_mesaj),
                                    getString(R.string.izin_ver), new Runnable() {
                                        @Override
                                        public void run() {
                                            BildirimYoneticisi.izinEkraniAc(AyarlarActivity.this);
                                        }
                                    });
                            }
                        }
                    });
                }
            });
        }

        Button dugmeSimgeBoyutu = (Button) findViewById(R.id.dugme_simge_boyutu);
        if (dugmeSimgeBoyutu != null) {
            dugmeSimgeBoyutu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_simge_kalibrator),
                        getString(R.string.ay_kucuk_80), getString(R.string.ay_standart_100),
                        getString(R.string.ay_buyuk_115), getString(R.string.ay_ekstra_buyuk_130)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_simge_boyutu_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU);
                            } else {
                                int[] degerler = new int[]{0, 80, 100, 115, 130};
                                AyarBankasi.setSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.setMasaustuSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.setCekmeceSimgeBoyutu(AyarlarActivity.this, degerler[which]);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_simge_boyutu_guncellendi, degerler[which]));
                            }
                        }
                    });
                }
            });
        }

        Button dugmeTemaRengi = (Button) findViewById(R.id.dugme_tema_rengi);
        if (dugmeTemaRengi != null) {
            dugmeTemaRengi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String[] renkIsimleri = getResources().getStringArray(R.array.dizi_tema_renkleri);
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_vurgu_rengi), renkIsimleri, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            TemaYoneticisi.setVurguRengi(AyarlarActivity.this, TemaYoneticisi.RENK_DEGERLERI[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_tema_guncellendi, getResources().getStringArray(R.array.dizi_tema_renkleri)[which]));
                        }
                    });
                }
            });
        }

        yaziAktifPaket = (TextView) findViewById(R.id.yazi_aktif_simge_paketi);
        Button dugmeSimgePaketi = (Button) findViewById(R.id.dugme_simge_paketi);
        if (dugmeSimgePaketi != null) {
            dugmeSimgePaketi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    simgePaketiSecimDiyalogu();
                }
            });
        }

        yaziGizliSayisi = (TextView) findViewById(R.id.yazi_gizli_sayisi);
        Button dugmeUygulamaGizle = (Button) findViewById(R.id.dugme_uygulamalari_gizle);
        if (dugmeUygulamaGizle != null) {
            dugmeUygulamaGizle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    uygulamaGizlemeDiyalogu();
                }
            });
        }

        baglaToggle(R.id.dugme_simge_etiketleri_degistir, YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER, true);
        baglaToggle(R.id.dugme_tam_ekran_modu, PREF_TAM_EKRAN_MODU, false);
        baglaToggle(R.id.dugme_sik_kullanilanlar_modu, PREF_SIK_KULLANILANLAR_MODU, true);
        baglaToggle(R.id.dugme_cekmece_sekmeleri_goster, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true);

        baglaSecim(R.id.dugme_cekmece_siralamasi, getString(R.string.ay_menu_siralamasi), getResources().getStringArray(R.array.dizi_cekmece_siralama), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                CekmeceSiralamasi.setSiralamaTuru(AyarlarActivity.this, which);
            }
        });

        Button dugmeCekmeceSaydamlik = (Button) findViewById(R.id.dugme_cekmece_saydamlik);
        if (dugmeCekmeceSaydamlik != null) {
            dugmeCekmeceSaydamlik.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String[] secenekler = new String[]{
                        getString(R.string.ay_seffaflik_studyosu),
                        getString(R.string.ay_seffaflik_100), getString(R.string.ay_seffaflik_85),
                        getString(R.string.ay_seffaflik_65), getString(R.string.ay_seffaflik_40),
                        getString(R.string.ay_seffaflik_10)
                    };
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_menu_seffaflik_baslik), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            if (which == 0) {
                                canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE);
                            } else {
                                int[] degerler = new int[]{0, 100, 85, 65, 40, 10};
                                AyarBankasi.putInt(AyarlarActivity.this, AyarBankasi.PREF_CEKMECE_SAYDAMLIK, degerler[which]);
                                AyarBankasi.degisiklikDamgasiGuncelle(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_menu_seffaflik_guncellendi));
                            }
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_yazi_stili, getString(R.string.ay_yazi_stili), getResources().getStringArray(R.array.dizi_yazi_stilleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                YaziStiliYoneticisi.setYaziStili(AyarlarActivity.this, which);
            }
        });

        Button dugmeSimgeYaziBoyutu = (Button) findViewById(R.id.dugme_simge_yazi_boyutu);
        if (dugmeSimgeYaziBoyutu != null) {
            dugmeSimgeYaziBoyutu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_yazi_boyutu_baslik), getResources().getStringArray(R.array.dizi_yazi_boyutlari), new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            YaziStiliYoneticisi.setYaziBoyutu(AyarlarActivity.this, YaziStiliYoneticisi.BOYUT_DEGERLERI[which]);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_yazi_boyutu_guncellendi, getResources().getStringArray(R.array.dizi_yazi_boyutlari)[which]));
                        }
                    });
                }
            });
        }

        baglaToggle(R.id.dugme_metin_golgesi, YaziStiliYoneticisi.PREF_METIN_GOLGESI, true);
        baglaToggle(R.id.dugme_simge_normalizasyonu, SimgeNormalizasyonYoneticisi.PREF_SIMGE_NORMALIZASYONU, false);

        baglaSecim(R.id.dugme_simge_sekli, getString(R.string.ay_simge_sekli), getResources().getStringArray(R.array.dizi_simge_sekilleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                SimgeNormalizasyonYoneticisi.setSimgeSekli(AyarlarActivity.this, which);
            }
        });

        Button dugmeSekmeleriYonet = (Button) findViewById(R.id.dugme_sekmeleri_yonet);
        if (dugmeSekmeleriYonet != null) {
            dugmeSekmeleriYonet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<UygulamaBilgisi> apps = UygulamaYukleyici.tumunuYukle(AyarlarActivity.this);
                    SekmeYonetimDiyalogu.goster(AyarlarActivity.this, apps, new SekmeYonetimDiyalogu.SekmeGuncellemeDinleyicisi() {
                        @Override
                        public void onSekmelerGuncellendi() {
                            durumlariGuncelle();
                        }
                    });
                }
            });
        }

        // --- KATEGORİ 3: Ekran Hareketleri & Kilit İzni ---
        Button dugmePilKisitlamasi = (Button) findViewById(R.id.dugme_pil_kisitlamasi);
        if (dugmePilKisitlamasi != null) {
            if (android.os.Build.VERSION.SDK_INT < 23) {
                dugmePilKisitlamasi.setVisibility(View.GONE);
            } else {
                dugmePilKisitlamasi.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        SistemAraclariYardimcisi.pilKisitlamaRehberiGoster(AyarlarActivity.this);
                    }
                });
            }
        }

        Button dugmeKilitYetkisi = (Button) findViewById(R.id.dugme_kilit_yetkisi);
        if (dugmeKilitYetkisi != null) {
            dugmeKilitYetkisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (EkranKilitleyici.kilitYetkisiVarMi(AyarlarActivity.this)) {
                        EkranKilitleyici.kilitle(AyarlarActivity.this);
                    } else {
                        EkranKilitleyici.izinDiyaloguGoster(AyarlarActivity.this);
                    }
                }
            });
        }

        hareketButonuAyarla(R.id.dugme_hareket_asagi, HareketYoneticisi.PREF_HAREKET_ASAGI, HareketYoneticisi.EYLEM_BILDIRIMLER);
        hareketButonuAyarla(R.id.dugme_hareket_yukari, HareketYoneticisi.PREF_HAREKET_YUKARI, HareketYoneticisi.EYLEM_CEKMECE);
        hareketButonuAyarla(R.id.dugme_hareket_cift_tik, HareketYoneticisi.PREF_HAREKET_CIFT_TIK, HareketYoneticisi.EYLEM_KILITLE);
        hareketButonuAyarla(R.id.dugme_hareket_iki_asagi, HareketYoneticisi.PREF_HAREKET_IKI_ASAGI, HareketYoneticisi.EYLEM_HIZLI_AYARLAR);
        hareketButonuAyarla(R.id.dugme_hareket_iki_yukari, HareketYoneticisi.PREF_HAREKET_IKI_YUKARI, HareketYoneticisi.EYLEM_AYARLAR);
        hareketButonuAyarla(R.id.dugme_hareket_ana_ekran, HareketYoneticisi.PREF_HAREKET_ANA_EKRAN, HareketYoneticisi.EYLEM_YOK);
        hareketButonuAyarla(R.id.dugme_hareket_geri_tusu, HareketYoneticisi.PREF_HAREKET_GERI_TUSU, HareketYoneticisi.EYLEM_YOK);

        Button dugmeUzunBasmaMasaustu = (Button) findViewById(R.id.dugme_uzun_basma_masaustu);
        if (dugmeUzunBasmaMasaustu != null) {
            dugmeUzunBasmaMasaustu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(AyarlarActivity.this, true);
                }
            });
        }

        Button dugmeUzunBasmaCekmece = (Button) findViewById(R.id.dugme_uzun_basma_cekmece);
        if (dugmeUzunBasmaCekmece != null) {
            dugmeUzunBasmaCekmece.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HizliEylemlerDiyalogu.uzunBasmaOzellestirDiyalogu(AyarlarActivity.this, false);
                }
            });
        }

        Button dugmeGuvenliAlan = (Button) findViewById(R.id.dugme_guvenli_alan);
        if (dugmeGuvenliAlan != null) {
            dugmeGuvenliAlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_GUVENLI_ALAN, -1);
                }
            });
        }

        Button dugmeVarsayilanSayfa = (Button) findViewById(R.id.dugme_varsayilan_sayfa);
        if (dugmeVarsayilanSayfa != null) {
            dugmeVarsayilanSayfa.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int toplam = Math.max(1, MasaustuYoneticisi.getSayfaSayisi(AyarlarActivity.this));
                    String[] secenekler = new String[toplam];
                    for (int i = 0; i < toplam; i++) {
                        secenekler[i] = (i + 1) + ". Sayfa";
                    }
                    int aktif = Math.max(0, Math.min(toplam - 1, MasaustuYoneticisi.getVarsayilanSayfa(AyarlarActivity.this)));
                    AyarDiyalogYardimcisi.tekliSecimDiyalogu(AyarlarActivity.this, "Varsayılan Ana Sayfa", secenekler, aktif, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            MasaustuYoneticisi.setVarsayilanSayfa(AyarlarActivity.this, which);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_varsayilan_sayfa_ayarlandi, which + 1));
                        }
                    });
                }
            });
        }

        baglaSecim(R.id.dugme_hareket_sallama, getString(R.string.ay_sallama_baslik), getResources().getStringArray(R.array.dizi_sallama_eylemleri), new SecimAksiyonu() {
            @Override
            public void secildi(int which) {
                AyarBankasi.editorKaydet(ayarlar.edit().putInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, which));
            }
        });

        // --- KATEGORİ 4: Izgara ---
        Button dugmeMasaustuIzgaraCanli = (Button) findViewById(R.id.dugme_masaustu_izgara_canli);
        if (dugmeMasaustuIzgaraCanli != null) {
            dugmeMasaustuIzgaraCanli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_MASAUSTU);
                }
            });
        }

        Button dugmeCekmeceIzgaraCanli = (Button) findViewById(R.id.dugme_cekmece_izgara_canli);
        if (dugmeCekmeceIzgaraCanli != null) {
            dugmeCekmeceIzgaraCanli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    canliKalibratorAc(AnaEkranActivity.EXTRA_AC_IZGARA_KALIBRATORU, IzgaraKalibratoru.MOD_CEKMECE);
                }
            });
        }

        // --- KATEGORİ: Güvenlik, Gizlilik ve Dijital Denge ---
        Button dugmeUygulamaKilidi = (Button) findViewById(R.id.dugme_uygulama_kilidi);
        if (dugmeUygulamaKilidi != null) {
            dugmeUygulamaKilidi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    uygulamaKilidiYonetimDiyalogu();
                }
            });
        }

        Button dugmeKullanimRaporu = (Button) findViewById(R.id.dugme_kullanim_raporu);
        if (dugmeKullanimRaporu != null) {
            dugmeKullanimRaporu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    kullanimRaporuAc();
                }
            });
        }

        // --- KATEGORİ 5: Yedekleme ---
        Button dugmeYedekAl = (Button) findViewById(R.id.dugme_yedek_al);
        if (dugmeYedekAl != null) {
            dugmeYedekAl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean basarili = YedeklemeYoneticisi.yedekAl(AyarlarActivity.this);
                    if (basarili) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_alindi));
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_yedek_hata));
                    }
                }
            });
        }

        Button dugmeYedekYukle = (Button) findViewById(R.id.dugme_yedek_yukle);
        if (dugmeYedekYukle != null) {
            dugmeYedekYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean basarili = YedeklemeYoneticisi.yedeğiYukle(AyarlarActivity.this);
                    if (basarili) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_yuklendi));
                        durumlariGuncelle();
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.yedek_bulunamadi));
                    }
                }
            });
        }

        Button dugmeYedekPaylas = (Button) findViewById(R.id.dugme_yedek_paylas);
        if (dugmeYedekPaylas != null) {
            dugmeYedekPaylas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    YedeklemeYoneticisi.yedegiPaylas(AyarlarActivity.this);
                }
            });
        }

        Button dugmeYedekDosyadanSec = (Button) findViewById(R.id.dugme_yedek_dosyadan_sec);
        if (dugmeYedekDosyadanSec != null) {
            dugmeYedekDosyadanSec.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent niyet = new Intent(Intent.ACTION_GET_CONTENT);
                        niyet.setType("*/*");
                        startActivityForResult(Intent.createChooser(niyet, getString(R.string.ay_yedek_sec)), REQUEST_DOSYADAN_YEDEK);
                    } catch (Throwable t) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_dosya_secici_acilamadi));
                    }
                }
            });
        }

        Button dugmeYedekIndirilenlerKaydet = (Button) findViewById(R.id.dugme_yedek_indirilenler_kaydet);
        if (dugmeYedekIndirilenlerKaydet != null) {
            dugmeYedekIndirilenlerKaydet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean ok = YedeklemeYoneticisi.indirilenlereDisaAktar(AyarlarActivity.this);
                    if (ok) {
                        ArayuzYardimcisi.toastUzun(AyarlarActivity.this, getString(R.string.ay_yedek_indirilenlere_kaydedildi));
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_yedek_indirilenlere_kaydedilemedi));
                    }
                }
            });
        }

        Button dugmeYedekIndirilenlerYukle = (Button) findViewById(R.id.dugme_yedek_indirilenler_yukle);
        if (dugmeYedekIndirilenlerYukle != null) {
            dugmeYedekIndirilenlerYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean ok = YedeklemeYoneticisi.indirilenlerdenYukle(AyarlarActivity.this);
                    if (ok) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_yedek_indirilenlerden_yuklendi));
                        durumlariGuncelle();
                    } else {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_yedek_indirilenlerde_yok));
                    }
                }
            });
        }

        Button dugmeOtoYedekYukle = (Button) findViewById(R.id.dugme_oto_yedek_yukle);
        if (dugmeOtoYedekYukle != null) {
            dugmeOtoYedekYukle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final List<OtomatikYedeklemeYoneticisi.OtoYedekBilgisi> yedekler = OtomatikYedeklemeYoneticisi.otoYedekleriListele(AyarlarActivity.this);
                    if (yedekler == null || yedekler.isEmpty()) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_oto_yedek_yok));
                        return;
                    }
                    String[] basliklar = new String[yedekler.size()];
                    for (int i = 0; i < yedekler.size(); i++) {
                        OtomatikYedeklemeYoneticisi.OtoYedekBilgisi b = yedekler.get(i);
                        basliklar[i] = getString(R.string.ay_oto_yedek_secenegi, b.sira, b.tarihEtiketi);
                    }
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_oto_yedek_yukle_baslik), basliklar, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            boolean ok = OtomatikYedeklemeYoneticisi.otoYedektenGeriYukle(AyarlarActivity.this, yedekler.get(which).dosya);
                            if (ok) {
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_oto_yedek_yuklendi));
                                durumlariGuncelle();
                            } else {
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_oto_yedek_hata));
                            }
                        }
                    });
                }
            });
        }

        // --- KATEGORİ 6: Güncelleme ---
        Button dugmeSistemUygulamaBilgisi = (Button) findViewById(R.id.dugme_sistem_uygulama_bilgisi);
        if (dugmeSistemUygulamaBilgisi != null) {
            dugmeSistemUygulamaBilgisi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SistemAraclariYardimcisi.kisitliAyarlarIcinUygulamaBilgisiAc(AyarlarActivity.this);
                }
            });
        }

        Button dugmeKendiniApkPaylas = (Button) findViewById(R.id.dugme_kendini_apk_paylas);
        if (dugmeKendiniApkPaylas != null) {
            dugmeKendiniApkPaylas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ApkPaylasimYardimcisi.kendiniApkOlarakPaylasSecimli(AyarlarActivity.this);
                }
            });
        }

        yaziDurum = (TextView) findViewById(R.id.yazi_guncelleme_durum);
        Button dugmeGuncelle = (Button) findViewById(R.id.dugme_guncelleme_denetle);
        if (OzellikBayraklari.PLAY_STORE_MODU) {
            if (dugmeGuncelle != null) dugmeGuncelle.setVisibility(View.GONE);
            if (yaziDurum != null) yaziDurum.setVisibility(View.GONE);
        } else if (dugmeGuncelle != null) {
            dugmeGuncelle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (yaziDurum != null) {
                        yaziDurum.setVisibility(View.VISIBLE);
                        yaziDurum.setText(R.string.guncelleme_denetleniyor);
                    }
                    GuncellemeYoneticisi.guncellemeleriDenetle(AyarlarActivity.this, new GuncellemeYoneticisi.DurumDinleyici() {
                        @Override
                        public void durumGuncelle(final String mesaj) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (yaziDurum != null) {
                                        yaziDurum.setVisibility(View.VISIBLE);
                                        yaziDurum.setText(mesaj);
                                    }
                                }
                            });
                        }
                    });
                }
            });
        }

        // Sürüm Bilgisi
        TextView yaziSurum = (TextView) findViewById(R.id.yazi_surum_bilgisi);
        if (yaziSurum != null) {
            try {
                PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
                yaziSurum.setText(getString(R.string.ay_surum, pInfo.versionName));
            } catch (Throwable t) {
                LauncherLog.d("AyarlarActivity", "Surum bilgisi alinamadi: " + t.getMessage());
            }
        }

        Button dugmeDil = (Button) findViewById(R.id.dugme_uygulama_dili);
        if (dugmeDil != null) {
            final String[] dilAdlari = DilYoneticisi.DIL_ADLARI.clone();
            dilAdlari[0] = getString(R.string.ayar_dil_sistem);
            String seciliKod = DilYoneticisi.getSeciliDilKodu(this);
            String seciliAd = (seciliKod == null || seciliKod.length() == 0)
                    ? dilAdlari[0] : DilYoneticisi.getDilAdi(seciliKod);
            dugmeDil.setText(getString(R.string.ayar_uygulama_dili) + ": " + seciliAd);
            dugmeDil.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(
                            AyarlarActivity.this,
                            getString(R.string.ayar_uygulama_dili),
                            dilAdlari,
                            new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                                @Override
                                public void onSecildi(int which) {
                                    DilYoneticisi.setSeciliDilKodu(AyarlarActivity.this, DilYoneticisi.DIL_KODLARI[which]);
                                    ArayuzYardimcisi.toast(AyarlarActivity.this, dilAdlari[which]);
                                    DilYoneticisi.yenidenOlustur(AyarlarActivity.this);
                                }
                            });
                }
            });
        }

        Button dugmeGeriBildirim = (Button) findViewById(R.id.dugme_geri_bildirim);
        if (dugmeGeriBildirim != null) {
            dugmeGeriBildirim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String surum = "1.0.0";
                    try {
                        PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                        if (pi != null && pi.versionName != null) surum = pi.versionName;
                    } catch (Throwable t) {
                        LauncherLog.d("AyarlarActivity", "Surum alinamadi: " + t.getMessage());
                    }
                    Intent mail = new Intent(Intent.ACTION_SENDTO);
                    mail.setData(Uri.parse("mailto:" + getString(R.string.destek_eposta)));
                    mail.putExtra(Intent.EXTRA_SUBJECT, "Tam Ekran v" + surum + " (Android " + android.os.Build.VERSION.RELEASE + ")");
                    try {
                        startActivity(Intent.createChooser(mail, getString(R.string.ayar_geri_bildirim)));
                    } catch (Throwable t) {
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.destek_eposta));
                    }
                }
            });
        }

        Button dugmeDegerlendir = (Button) findViewById(R.id.dugme_play_degerlendir);
        if (dugmeDegerlendir != null) {
            dugmeDegerlendir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ArayuzYardimcisi.playStoreAc(AyarlarActivity.this, getPackageName());
                }
            });
        }

        Button dugmeGizlilik = (Button) findViewById(R.id.dugme_gizlilik_politikasi);
        if (dugmeGizlilik != null) {
            dugmeGizlilik.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/devezir/tam-ekran/blob/main/PRIVACY.md")));
                    } catch (Throwable t) {
                        LauncherLog.d("AyarlarActivity", "Gizlilik linki acilamadi: " + t.getMessage());
                    }
                }
            });
        }
    }

    private void hareketButonuAyarla(int butonId, final String anahtar, final int varsayilan) {
        final Button buton = (Button) findViewById(butonId);
        if (buton == null) return;
        int mevcutEylem = HareketYoneticisi.eylemiAl(this, anahtar, varsayilan);
        final String[] eylemMetinleri = getResources().getStringArray(R.array.dizi_hareket_eylemleri);
        buton.setText(eylemMetinleri[Math.max(0, Math.min(eylemMetinleri.length - 1, mevcutEylem))]);

        buton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, getString(R.string.ay_hareket_eylemi_sec), getResources().getStringArray(R.array.dizi_hareket_eylemleri), new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                    @Override
                    public void onSecildi(int which) {
                        HareketYoneticisi.eylemiKaydet(AyarlarActivity.this, anahtar, which);
                        buton.setText(getResources().getStringArray(R.array.dizi_hareket_eylemleri)[which]);
                        ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.ay_hareket_guncellendi));
                    }
                });
            }
        });
    }

    private void akordeonlariVeAramayiAyarla() {
        final int[] kartIds = new int[]{
                R.id.kart_akordeon_1, R.id.kart_akordeon_2, R.id.kart_akordeon_3, R.id.kart_akordeon_4,
                R.id.kart_akordeon_5, R.id.kart_akordeon_6, R.id.kart_akordeon_7, R.id.kart_akordeon_8
        };
        final int[] baslikIds = new int[]{
                R.id.baslik_akordeon_1, R.id.baslik_akordeon_2, R.id.baslik_akordeon_3, R.id.baslik_akordeon_4,
                R.id.baslik_akordeon_5, R.id.baslik_akordeon_6, R.id.baslik_akordeon_7, R.id.baslik_akordeon_8
        };
        final int[] icerikIds = new int[]{
                R.id.icerik_akordeon_1, R.id.icerik_akordeon_2, R.id.icerik_akordeon_3, R.id.icerik_akordeon_4,
                R.id.icerik_akordeon_5, R.id.icerik_akordeon_6, R.id.icerik_akordeon_7, R.id.icerik_akordeon_8
        };
        final int[] okIds = new int[]{
                R.id.ok_akordeon_1, R.id.ok_akordeon_2, R.id.ok_akordeon_3, R.id.ok_akordeon_4,
                R.id.ok_akordeon_5, R.id.ok_akordeon_6, R.id.ok_akordeon_7, R.id.ok_akordeon_8
        };

        final boolean[] acikDurumlar = new boolean[kartIds.length];
        for (int i = 0; i < kartIds.length; i++) {
            final int indeks = i;
            View baslik = findViewById(baslikIds[i]);
            final View icerik = findViewById(icerikIds[i]);
            final TextView ok = (TextView) findViewById(okIds[i]);
            if (baslik != null && icerik != null) {
                baslik.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean yeniDurum = icerik.getVisibility() != View.VISIBLE;
                        acikDurumlar[indeks] = yeniDurum;
                        icerik.setVisibility(yeniDurum ? View.VISIBLE : View.GONE);
                        if (ok != null) {
                            ok.setText(yeniDurum ? "▾" : "▸");
                        }
                    }
                });
            }
        }

        EditText girdiAra = (EditText) findViewById(R.id.girdi_ayar_ara);
        if (girdiAra != null) {
            girdiAra.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    ayarlariFiltrele(s != null ? s.toString() : "", kartIds, icerikIds, okIds, acikDurumlar);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void ayarlariFiltrele(
            String hamSorgu,
            int[] kartIds,
            int[] icerikIds,
            int[] okIds,
            boolean[] acikDurumlar) {
        String sorgu = turkceKucult(hamSorgu).trim();
        boolean aramaAktif = sorgu.length() > 0;

        for (int i = 0; i < kartIds.length; i++) {
            View kart = findViewById(kartIds[i]);
            ViewGroup icerik = (ViewGroup) findViewById(icerikIds[i]);
            TextView ok = (TextView) findViewById(okIds[i]);
            if (kart == null || icerik == null) continue;

            if (!aramaAktif) {
                kart.setVisibility(View.VISIBLE);
                for (int c = 0; c < icerik.getChildCount(); c++) {
                    icerik.getChildAt(c).setVisibility(View.VISIBLE);
                }
                icerik.setVisibility(acikDurumlar[i] ? View.VISIBLE : View.GONE);
                if (ok != null) ok.setText(acikDurumlar[i] ? "▾" : "▸");
                continue;
            }

            int eslesenSatir = 0;
            for (int c = 0; c < icerik.getChildCount(); c++) {
                View satir = icerik.getChildAt(c);
                String satirMetni = turkceKucult(gorunumMetniniTopla(satir));
                if (satirMetni.contains(sorgu)) {
                    satir.setVisibility(View.VISIBLE);
                    eslesenSatir++;
                } else {
                    satir.setVisibility(View.GONE);
                }
            }

            if (eslesenSatir > 0) {
                kart.setVisibility(View.VISIBLE);
                icerik.setVisibility(View.VISIBLE);
                if (ok != null) ok.setText("▾");
            } else {
                kart.setVisibility(View.GONE);
            }
        }
    }

    private static String gorunumMetniniTopla(View v) {
        if (v == null) return "";
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString() : "";
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < vg.getChildCount(); i++) {
                String parca = gorunumMetniniTopla(vg.getChildAt(i));
                if (parca.length() > 0) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(parca);
                }
            }
            return sb.toString();
        }
        return "";
    }

    private static String turkceKucult(String s) {
        if (s == null) return "";
        String kucuk = s.toLowerCase(Locale.US);
        StringBuilder sb = new StringBuilder(kucuk.length());
        for (int i = 0; i < kucuk.length(); i++) {
            char c = kucuk.charAt(i);
            switch (c) {
                case 'ç': case 'Ç': sb.append('c'); break;
                case 'ğ': case 'Ğ': sb.append('g'); break;
                case 'ı': case 'İ': sb.append('i'); break;
                case 'ö': case 'Ö': sb.append('o'); break;
                case 'ş': case 'Ş': sb.append('s'); break;
                case 'ü': case 'Ü': sb.append('u'); break;
                default: sb.append(c); break;
            }
        }
        return sb.toString();
    }

    private void canliKalibratorAc(String extraKey, int izgaraModu) {
        Intent intent = new Intent(AyarlarActivity.this, AnaEkranActivity.class);
        intent.putExtra(extraKey, true);
        if (izgaraModu >= 0) {
            intent.putExtra(AnaEkranActivity.EXTRA_IZGARA_MODU, izgaraModu);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        finish();
    }

    private void baglaToggle(int id, final String prefKey, final boolean varsayilan) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean mevcut = ayarlar.getBoolean(prefKey, varsayilan);
                    AyarBankasi.editorKaydet(ayarlar.edit().putBoolean(prefKey, !mevcut));
                    durumlariGuncelle();
                }
            });
        }
    }

    private void guncelleToggle(int id, String prefKey, boolean varsayilan, String baslik, String onDurum, String offDurum) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            boolean aktif = ayarlar.getBoolean(prefKey, varsayilan);
            b.setText(baslik + ": " + (aktif ? onDurum : offDurum));
        }
    }

    private void baglaSecim(int id, final String baslik, final String[] secenekler, final SecimAksiyonu aksiyon) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AyarDiyalogYardimcisi.listeSecimDiyalogu(AyarlarActivity.this, baslik, secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                        @Override
                        public void onSecildi(int which) {
                            aksiyon.secildi(which);
                            durumlariGuncelle();
                            ArayuzYardimcisi.toast(AyarlarActivity.this, baslik + ": " + secenekler[which]);
                        }
                    });
                }
            });
        }
    }

    private void guncelleSecim(int id, String baslik, String[] secenekler, int indeks) {
        Button b = (Button) findViewById(id);
        if (b != null) {
            if (indeks < 0 || indeks >= secenekler.length) indeks = 0;
            b.setText(baslik + ": " + secenekler[indeks]);
        }
    }

    private void durumlariGuncelle() {
        if (dugmeVarsayilanBaslatici != null) {
            boolean varsayilan = SistemAraclariYardimcisi.varsayilanBaslaticiMi(this);
            dugmeVarsayilanBaslatici.setText(varsayilan
                ? getString(R.string.ay_varsayilan_baslatici_etkin)
                : getString(R.string.ay_varsayilan_baslatici_ayarla));
        }

        if (dugmeMasaustuModu != null) {
            boolean tekKatman = MasaustuYoneticisi.isTekKatmanModu(this);
            dugmeMasaustuModu.setText(getString(R.string.ay_masaustu_modu,
                getString(tekKatman ? R.string.ay_mod_tek_katman : R.string.ay_mod_klasik)));
        }

        Button bSayfa = (Button) findViewById(R.id.dugme_sayfa_sayisi);
        if (bSayfa != null) {
            bSayfa.setText(getString(R.string.ay_sayfa_sayisi_durum, MasaustuYoneticisi.getSayfaSayisi(this)));
        }

        Button bVarsayilanSayfa = (Button) findViewById(R.id.dugme_varsayilan_sayfa);
        if (bVarsayilanSayfa != null) {
            int toplam = Math.max(1, MasaustuYoneticisi.getSayfaSayisi(this));
            int vs = Math.max(0, Math.min(toplam - 1, MasaustuYoneticisi.getVarsayilanSayfa(this)));
            bVarsayilanSayfa.setText(getString(R.string.ay_varsayilan_sayfa_durum, vs + 1));
        }

        guncelleToggle(R.id.dugme_sonsuz_kaydirma, MasaustuYoneticisi.PREF_SONSUZ_KAYDIRMA, false,
            getString(R.string.ay_sonsuz_kaydirma), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleSecim(R.id.dugme_arama_motoru, getString(R.string.ay_arama_saglayicisi),
            getResources().getStringArray(R.array.dizi_arama_motorlari), AramaMotoruYoneticisi.getAktifMotor(this));
        guncelleSecim(R.id.dugme_klasor_sekli, getString(R.string.ay_klasor_sekli),
            getResources().getStringArray(R.array.dizi_klasor_sekilleri), KlasorSimgeUretici.getKlasorSekli(this));
        guncelleSecim(R.id.dugme_cekmece_siralamasi, getString(R.string.ay_menu_siralamasi),
            getResources().getStringArray(R.array.dizi_cekmece_siralama), CekmeceSiralamasi.getSiralamaTuru(this));

        Button bSaydamlik = (Button) findViewById(R.id.dugme_cekmece_saydamlik);
        if (bSaydamlik != null) {
            bSaydamlik.setText(getString(R.string.ay_menu_seffaflik_baslik) + ": %" +
                ayarlar.getInt(YedeklemeYoneticisi.PREF_CEKMECE_SAYDAMLIK, 100));
        }

        guncelleSecim(R.id.dugme_hareket_sallama, getString(R.string.ay_sallama_baslik),
            getResources().getStringArray(R.array.dizi_sallama_eylemleri),
            ayarlar.getInt(SallamaAlgilayici.PREF_SALLAMA_EYLEMI, SallamaAlgilayici.EYLEM_KAPALI));
        guncelleToggle(R.id.dugme_masaustu_kilit, YedeklemeYoneticisi.PREF_MASAUSTU_KILITLI, false,
            getString(R.string.ay_masaustu_kilit), getString(R.string.ay_kilitli), getString(R.string.ay_acik_serbest));

        Button bDockSayisi = (Button) findViewById(R.id.dugme_dock_sayisi);
        if (bDockSayisi != null) {
            bDockSayisi.setText(getString(R.string.ay_dock_simge_sayisi_durum,
                ayarlar.getInt(YedeklemeYoneticisi.PREF_DOCK_SIMGE_SAYISI, 4)));
        }

        Button bDockYuksekligi = (Button) findViewById(R.id.dugme_dock_yuksekligi);
        if (bDockYuksekligi != null) {
            boolean kaydir = AyarBankasi.isDockKaydirilabilir(this);
            bDockYuksekligi.setText(getString(R.string.ay_dock_studyosu_durum,
                AyarBankasi.getDockYuksekligi(this), AyarBankasi.getDockSimgeBoyutu(this),
                getString(kaydir ? R.string.ay_kaydirilabilir : R.string.ay_sabit)));
        }

        guncelleToggle(R.id.dugme_dock_gorunurluk, YedeklemeYoneticisi.PREF_DOCK_GORUNUR, true,
            getString(R.string.ay_dock_gorunurluk), getString(R.string.ay_gorunur), getString(R.string.ay_gizli));

        Button bKilit = (Button) findViewById(R.id.dugme_uygulama_kilidi);
        if (bKilit != null) {
            boolean pinVar = UygulamaKilidiYoneticisi.pinAyarliMi(this);
            int sayi = UygulamaKilidiYoneticisi.kilitliPaketleriAl(this).size();
            String pinDurum = pinVar ? getString(R.string.ay_pin_aktif, sayi) : getString(R.string.ay_pin_kapali);
            bKilit.setText(getString(R.string.ay_uygulama_kilidi_durum, pinDurum));
        }

        guncelleSecim(R.id.dugme_gecis_efekti, getString(R.string.ay_gecis_efekti),
            getResources().getStringArray(R.array.dizi_gecis_efektleri),
            ayarlar.getInt(YedeklemeYoneticisi.PREF_GECIS_EFEKTI, SayfaliMasaustuGorunumu.EFEKT_STANDART));

        Button bRozet = (Button) findViewById(R.id.dugme_bildirim_rozetleri);
        if (bRozet != null) {
            int rozet = BildirimYoneticisi.getRozetTuru(this);
            String ad = (rozet == BildirimYoneticisi.ROZET_SAYI) ? getString(R.string.ay_rozet_sayi)
                : ((rozet == BildirimYoneticisi.ROZET_NOKTA) ? getString(R.string.ay_rozet_nokta) : getString(R.string.ay_rozet_kapali));
            bRozet.setText(getString(R.string.ay_rozet_durum, ad));
        }

        Button bSimgeBoyut = (Button) findViewById(R.id.dugme_simge_boyutu);
        if (bSimgeBoyut != null) {
            bSimgeBoyut.setText(getString(R.string.ay_simge_boyutu_durum,
                ayarlar.getInt(YedeklemeYoneticisi.PREF_SIMGE_BOYUTU, 100)));
        }

        Button bTema = (Button) findViewById(R.id.dugme_tema_rengi);
        if (bTema != null) {
            int mevcut = TemaYoneticisi.getVurguRengi(this);
            String[] renkIsimleri = getResources().getStringArray(R.array.dizi_tema_renkleri);
            String ad = renkIsimleri[0];
            for (int i = 0; i < TemaYoneticisi.RENK_DEGERLERI.length; i++) {
                if (TemaYoneticisi.RENK_DEGERLERI[i] == mevcut) {
                    ad = renkIsimleri[Math.min(i, renkIsimleri.length - 1)];
                    break;
                }
            }
            bTema.setText(getString(R.string.ay_tema_rengi_durum, ad));
        }

        String paket = ayarlar.getString(SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, "");
        if (yaziAktifPaket != null) {
            yaziAktifPaket.setText(paket.length() == 0 ? getString(R.string.varsayilan_simgeler) : paket);
        }

        List<String> gizliListesi = YedeklemeYoneticisi.gizlenenleriAl(this);
        if (yaziGizliSayisi != null) {
            yaziGizliSayisi.setText(getString(R.string.ay_gizli_sayisi, gizliListesi.size()));
        }

        guncelleToggle(R.id.dugme_simge_etiketleri_degistir, YedeklemeYoneticisi.PREF_ETIKETLERI_GOSTER, true,
            getString(R.string.ay_simge_etiketleri), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleToggle(R.id.dugme_tam_ekran_modu, PREF_TAM_EKRAN_MODU, false,
            getString(R.string.ay_tam_ekran), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleToggle(R.id.dugme_sik_kullanilanlar_modu, PREF_SIK_KULLANILANLAR_MODU, true,
            getString(R.string.ay_sik_kullanilanlar), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleToggle(R.id.dugme_cekmece_sekmeleri_goster, AyarBankasi.PREF_CEKMECE_SEKMELERI_GOSTER, true,
            getString(R.string.ay_cekmece_sekmeleri), getString(R.string.ay_gorunur), getString(R.string.ay_gizli));

        Button bYetki = (Button) findViewById(R.id.dugme_kilit_yetkisi);
        if (bYetki != null) {
            boolean yetkiVar = EkranKilitleyici.kilitYetkisiVarMi(this);
            bYetki.setText(yetkiVar ? getString(R.string.ay_ekran_kilidi_aktif) : getString(R.string.ay_ekran_kilidi_izin));
        }

        Button bPil = (Button) findViewById(R.id.dugme_pil_kisitlamasi);
        if (bPil != null && android.os.Build.VERSION.SDK_INT >= 23) {
            boolean sinirsiz = SistemAraclariYardimcisi.pilKisitlamasiSinirsizMi(this);
            bPil.setText(sinirsiz ? getString(R.string.ay_pil_sinirsiz) : getString(R.string.ay_pil_kisitli));
        }

        Button bDolgu = (Button) findViewById(R.id.dugme_masaustu_dolgu);
        if (bDolgu != null) {
            int sol = GuvenliAlanYoneticisi.getSol(this);
            int ust = GuvenliAlanYoneticisi.getUst(this);
            int sag = GuvenliAlanYoneticisi.getSag(this);
            int alt = GuvenliAlanYoneticisi.getAlt(this);
            bDolgu.setText(getString(R.string.ay_guvenli_alan_durum, sol, ust, sag, alt));
        }

        guncelleSecim(R.id.dugme_dock_stili, getString(R.string.ay_dock_stili),
            getResources().getStringArray(R.array.dizi_dock_stilleri), DockArkaPlanYoneticisi.getStil(this));
        guncelleToggle(R.id.dugme_otomatik_masaustune_ekle, PaketDegisimAlicisi.PREF_OTOMATIK_MASAUSTUNE_EKLE, true,
            getString(R.string.ay_otomatik_ekle), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleSecim(R.id.dugme_yazi_stili, getString(R.string.ay_yazi_stili),
            getResources().getStringArray(R.array.dizi_yazi_stilleri), YaziStiliYoneticisi.getYaziStili(this));

        Button bYaziBoyut = (Button) findViewById(R.id.dugme_simge_yazi_boyutu);
        if (bYaziBoyut != null) {
            int boyut = YaziStiliYoneticisi.getYaziBoyutu(this);
            String[] boyutIsimleri = getResources().getStringArray(R.array.dizi_yazi_boyutlari);
            String boyutAdi = boyutIsimleri[1];
            for (int i = 0; i < YaziStiliYoneticisi.BOYUT_DEGERLERI.length; i++) {
                if (YaziStiliYoneticisi.BOYUT_DEGERLERI[i] == boyut) {
                    boyutAdi = boyutIsimleri[Math.min(i, boyutIsimleri.length - 1)];
                    break;
                }
            }
            bYaziBoyut.setText(getString(R.string.ay_simge_yazi_boyutu_durum, boyutAdi));
        }

        int mS = getMasaustuSutunSayisi(this);
        int mR = getMasaustuSatirSayisi(this);
        int cS = getCekmeceSutunSayisi(this);
        int cR = getCekmeceSatirSayisi(this);

        Button bMIzgara = (Button) findViewById(R.id.dugme_masaustu_izgara_canli);
        if (bMIzgara != null) {
            bMIzgara.setText(getString(R.string.ay_masaustu_izgara_durum, mS, mR));
        }
        Button bCIzgara = (Button) findViewById(R.id.dugme_cekmece_izgara_canli);
        if (bCIzgara != null) {
            bCIzgara.setText(getString(R.string.ay_cekmece_izgara_durum, cS, cR));
        }

        guncelleToggle(R.id.dugme_metin_golgesi, YaziStiliYoneticisi.PREF_METIN_GOLGESI, true,
            getString(R.string.ay_metin_golgesi), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleToggle(R.id.dugme_duvar_kagidi_kaydirma, YedeklemeYoneticisi.PREF_DUVAR_KAGIDI_KAYDIRMA, true,
            getString(R.string.ay_duvar_kagidi), getString(R.string.ay_acik), getString(R.string.ay_kapali));

        Button bKapak = (Button) findViewById(R.id.dugme_klasor_kapak_modu);
        if (bKapak != null) {
            boolean kapak = KlasorKapakYoneticisi.isGenelKapakModu(this);
            bKapak.setText(getString(R.string.ay_klasor_kapak_durum,
                getString(kapak ? R.string.ay_kapak_acik : R.string.ay_kapak_ozel)));
        }

        guncelleToggle(R.id.dugme_simge_normalizasyonu, SimgeNormalizasyonYoneticisi.PREF_SIMGE_NORMALIZASYONU, false,
            getString(R.string.ay_simge_normalizasyonu), getString(R.string.ay_acik), getString(R.string.ay_kapali));
        guncelleSecim(R.id.dugme_simge_sekli, getString(R.string.ay_simge_sekli),
            getResources().getStringArray(R.array.dizi_simge_sekilleri), SimgeNormalizasyonYoneticisi.getSimgeSekli(this));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SistemAraclariYardimcisi.REQUEST_VARSAYILAN_BASLATICI) {
            durumlariGuncelle();
            if (SistemAraclariYardimcisi.varsayilanBaslaticiMi(this)) {
                ArayuzYardimcisi.toast(this, getString(R.string.varsayilan_baslatici_ayarlandi));
            }
            return;
        }

        if (requestCode == REQUEST_DOSYADAN_YEDEK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            boolean basarili = YedeklemeYoneticisi.dosyaIcerigindenYukle(this, data.getData());
            if (basarili) {
                ArayuzYardimcisi.toast(this, getString(R.string.ay_yedek_basarili));
                durumlariGuncelle();
            } else {
                ArayuzYardimcisi.toast(this, getString(R.string.yedek_gecersiz));
            }
        }
    }

    public static int getMasaustuSutunSayisi(Context context) {
        return AyarBankasi.getMasaustuSutun(context);
    }

    public static int getMasaustuSatirSayisi(Context context) {
        return AyarBankasi.getMasaustuSatir(context);
    }

    public static int getCekmeceSutunSayisi(Context context) {
        return AyarBankasi.getCekmeceSutun(context);
    }

    public static int getCekmeceSatirSayisi(Context context) {
        return AyarBankasi.getCekmeceSatir(context);
    }

    public static int getSatirSayisi(Context context) {
        return getMasaustuSatirSayisi(context);
    }

    private void izgaraKaydet(int sutun, int satir) {
        AyarBankasi.editorKaydet(ayarlar.edit()
            .putInt(ANAHTAR_IZGARA_SUTUN, sutun)
            .putInt(ANAHTAR_IZGARA_SATIR, satir)
            );
        MasaustuYoneticisi.izgaraSinirlariniUyarla(this, sutun, satir);
        ArayuzYardimcisi.toast(this, getString(R.string.ay_izgara_guncellendi, sutun, satir));
    }

    private void uygulamaKilidiYonetimDiyalogu() {
        if (!UygulamaKilidiYoneticisi.pinAyarliMi(this)) {
            UygulamaKilidiYoneticisi.yeniPinBelirleDiyalogu(this, new Runnable() {
                @Override
                public void run() {
                    durumlariGuncelle();
                    ArayuzYardimcisi.toastUzun(AyarlarActivity.this, getString(R.string.pin_belirlendi));
                }
            });
        } else {
            final Set<String> kilitliler = UygulamaKilidiYoneticisi.kilitliPaketleriAl(this);
            CharSequence[] secenekler = new CharSequence[]{
                getString(R.string.ay_pin_degistir),
                getString(R.string.ay_pin_sifirla_secenek, kilitliler.size())
            };

            AyarDiyalogYardimcisi.listeSecimDiyalogu(this, getString(R.string.ay_uygulama_kilidi_yonetimi), secenekler, new AyarDiyalogYardimcisi.SecimDinleyicisi() {
                @Override
                public void onSecildi(int which) {
                    if (which == 0) {
                        UygulamaKilidiYoneticisi.pinSorgulaVeCalistir(AyarlarActivity.this, new Runnable() {
                            @Override
                            public void run() {
                                UygulamaKilidiYoneticisi.yeniPinBelirleDiyalogu(AyarlarActivity.this, new Runnable() {
                                    @Override
                                    public void run() {
                                        durumlariGuncelle();
                                    }
                                });
                            }
                        });
                    } else if (which == 1) {
                        UygulamaKilidiYoneticisi.pinSorgulaVeCalistir(AyarlarActivity.this, new Runnable() {
                            @Override
                            public void run() {
                                UygulamaKilidiYoneticisi.pinSifirla(AyarlarActivity.this);
                                durumlariGuncelle();
                                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.pin_sifirlandi));
                            }
                        });
                    }
                }
            });
        }
    }

    private void kullanimRaporuAc() {
        List<UygulamaBilgisi> apps = UygulamaYukleyici.tumunuYukle(this);
        KullanimRaporuDiyalogu.goster(this, apps, null);
    }

    private void simgePaketiSecimDiyalogu() {
        final List<SimgePaketiYoneticisi.SimgePaketiBilgisi> paketler = simgeMotoru.yukluPaketleriBul();

        List<String> isimler = new ArrayList<String>();
        isimler.add(getString(R.string.varsayilan_simgeler));

        for (SimgePaketiYoneticisi.SimgePaketiBilgisi p : paketler) {
            isimler.add(p.baslik);
        }

        AyarDiyalogYardimcisi.listeSecimDiyalogu(this, getString(R.string.ayar_simge_paketi), isimler.toArray(new CharSequence[0]), new AyarDiyalogYardimcisi.SecimDinleyicisi() {
            @Override
            public void onSecildi(int which) {
                if (which == 0) {
                    AyarBankasi.editorKaydet(ayarlar.edit().putString(SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, ""));
                } else {
                    AyarBankasi.editorKaydet(ayarlar.edit().putString(SimgePaketiYoneticisi.ANAHTAR_AKTIF_PAKET, paketler.get(which - 1).paketAdi));
                }
                durumlariGuncelle();
                ArayuzYardimcisi.toast(AyarlarActivity.this, getString(R.string.simge_paketi_uygulandi));
            }
        });
    }

    private void uygulamaGizlemeDiyalogu() {
        List<UygulamaBilgisi> list = UygulamaYukleyici.tumunuYukle(this);
        UygulamaGizlemeDiyalogu.goster(this, list, new Runnable() {
            @Override
            public void run() {
                durumlariGuncelle();
            }
        });
    }
}
