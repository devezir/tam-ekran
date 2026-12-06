package com.tamekran.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

/**
 * Tam Ekran - Uygulama İçi Dil Yöneticisi (Sistem + TR + EN).
 * Android 2.2 (API 8) - Android 17 (API 36+) uyumlu, sıfır kütüphaneli Locale sarıcısı.
 *
 * Not: Diğer dillerin çeviri taslakları tamamlanana kadar derleme dışında tutulur
 * (bkz. docs/i18n-wip/README.md ve test.py dil guard'ı).
 */
public final class DilYoneticisi {

    public static final String PREF_UYGULAMA_DILI = "uygulama_dili";

    public static final String[] DIL_KODLARI = {
        "", "tr", "en"
    };

    public static final String[] DIL_ADLARI = {
        "Sistem Dili (Otomatik)",
        "Türkçe",
        "English"
    };

    private DilYoneticisi() {}

    public static String getSeciliDilKodu(Context context) {
        if (context == null) return "";
        return AyarBankasi.getString(context, PREF_UYGULAMA_DILI, "");
    }

    public static void setSeciliDilKodu(Context context, String kod) {
        if (context == null) return;
        AyarBankasi.putString(context, PREF_UYGULAMA_DILI, kod != null ? kod : "");
    }

    public static String getDilAdi(String kod) {
        if (kod == null) return DIL_ADLARI[0];
        for (int i = 0; i < DIL_KODLARI.length; i++) {
            if (DIL_KODLARI[i].equals(kod)) return DIL_ADLARI[i];
        }
        return DIL_ADLARI[0];
    }

    public static Locale localeOlustur(String kod) {
        if (kod == null || kod.trim().length() == 0) return null;
        return new Locale(kod);
    }

    /**
     * Dil değiştiyse Activity'yi yeniden oluşturur.
     * API 8-10'da Activity.recreate() bulunmadığı için Intent ile yeniden başlatır.
     *
     * @return Activity yeniden oluşturulduysa true
     */
    public static boolean gerekirseYenidenOlustur(Activity activity, String oncekiKod) {
        if (activity == null) return false;
        String simdiki = getSeciliDilKodu(activity);
        String onceki = oncekiKod != null ? oncekiKod : "";
        if (simdiki.equals(onceki)) return false;
        yenidenOlustur(activity);
        return true;
    }

    @SuppressWarnings("deprecation")
    public static void yenidenOlustur(Activity activity) {
        if (activity == null) return;
        if (Build.VERSION.SDK_INT >= 11) {
            activity.recreate();
        } else {
            Intent niyet = new Intent(activity, activity.getClass());
            activity.finish();
            activity.startActivity(niyet);
        }
    }

    @SuppressWarnings("deprecation")
    public static Context uygula(Context base) {
        if (base == null) return null;
        String kod = getSeciliDilKodu(base);
        Locale hedef = localeOlustur(kod);
        if (hedef == null) return base;

        Locale.setDefault(hedef);
        Resources res = base.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        if (Build.VERSION.SDK_INT >= 17) {
            config.setLocale(hedef);
            return base.createConfigurationContext(config);
        } else {
            config.locale = hedef;
            res.updateConfiguration(config, res.getDisplayMetrics());
            return base;
        }
    }
}
