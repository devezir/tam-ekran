package com.tamekran.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tam Ekran - Ekran Aracı (Widget) Entegrasyon Motoru
 * Nova Launcher benzeri yerel uygulama içi ekran aracı seçici, bağlama ve yönetim motoru.
 * Xiaomi MIUI/HyperOS ve modern Android 11+ cihazlarda çökme yapmaz, saf Java AppWidgetHost desteği sunar.
 */
public class WidgetYoneticisi {

    public static final int APPWIDGET_HOST_ID = 2026;
    public static final int REQUEST_CREATE_WIDGET = 3002;
    public static final int REQUEST_BIND_WIDGET = 3003;

    private static final String PREF_WIDGETLAR_JSON = "masaustu_widgetlar_json";
    private static final String STATE_BEKLEYEN_SAYFA = "widget_bekleyen_sayfa";
    private static final String STATE_BEKLEYEN_ID = "widget_bekleyen_id";
    private static final String STATE_BEKLEYEN_PROVIDER = "widget_bekleyen_provider";

    public interface WidgetIslemDinleyici {
        void onWidgetlerGuncellendi();
    }

    public static class WidgetKaydi {
        public int sayfa;
        public int widgetId;

        public WidgetKaydi(int sayfa, int widgetId) {
            this.sayfa = sayfa;
            this.widgetId = widgetId;
        }
    }

    public static class EkranAraciOgesi {
        public AppWidgetProviderInfo info;
        public String paketAdi;
        public String uygulamaAdi;
        public String aracAdi;
        public Drawable simge;
        public String boyutMetni;
    }

    public static class WidgetGrubu {
        public String paketAdi;
        public String uygulamaAdi;
        public Drawable simge;
        public final List<EkranAraciOgesi> widgetlar = new ArrayList<EkranAraciOgesi>();
    }

    /**
     * Ekran araçlarını uygulama/paket bazında gruplar; her grubun içini ve grupları alfabetik sıralar.
     */
    public static List<WidgetGrubu> gruplaVeSirala(List<EkranAraciOgesi> ogeler) {
        Map<String, WidgetGrubu> harita = new LinkedHashMap<String, WidgetGrubu>();
        if (ogeler != null) {
            for (EkranAraciOgesi oge : ogeler) {
                if (oge == null) continue;
                String anahtar = (oge.paketAdi != null && oge.paketAdi.trim().length() > 0)
                        ? oge.paketAdi
                        : (oge.uygulamaAdi != null ? oge.uygulamaAdi : "");
                WidgetGrubu grup = harita.get(anahtar);
                if (grup == null) {
                    grup = new WidgetGrubu();
                    grup.paketAdi = anahtar;
                    grup.uygulamaAdi = oge.uygulamaAdi != null ? oge.uygulamaAdi : anahtar;
                    grup.simge = oge.simge;
                    harita.put(anahtar, grup);
                }
                grup.widgetlar.add(oge);
            }
        }
        List<WidgetGrubu> sonuc = new ArrayList<WidgetGrubu>(harita.values());
        for (WidgetGrubu g : sonuc) {
            Collections.sort(g.widgetlar, new Comparator<EkranAraciOgesi>() {
                @Override
                public int compare(EkranAraciOgesi o1, EkranAraciOgesi o2) {
                    String a1 = o1.aracAdi != null ? o1.aracAdi : "";
                    String a2 = o2.aracAdi != null ? o2.aracAdi : "";
                    return a1.compareToIgnoreCase(a2);
                }
            });
        }
        Collections.sort(sonuc, new Comparator<WidgetGrubu>() {
            @Override
            public int compare(WidgetGrubu g1, WidgetGrubu g2) {
                String u1 = g1.uygulamaAdi != null ? g1.uygulamaAdi : "";
                String u2 = g2.uygulamaAdi != null ? g2.uygulamaAdi : "";
                return u1.compareToIgnoreCase(u2);
            }
        });
        return sonuc;
    }

    public static List<WidgetGrubu> filtreleGruplar(List<WidgetGrubu> gruplar, String sorgu) {
        List<WidgetGrubu> sonuc = new ArrayList<WidgetGrubu>();
        if (gruplar == null) return sonuc;
        String q = sorgu != null ? sorgu.trim().toLowerCase(Locale.getDefault()) : "";
        if (q.length() == 0) {
            sonuc.addAll(gruplar);
            return sonuc;
        }
        for (WidgetGrubu g : gruplar) {
            if (g == null) continue;
            if (g.uygulamaAdi != null && g.uygulamaAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                sonuc.add(g);
                continue;
            }
            for (EkranAraciOgesi oge : g.widgetlar) {
                if (oge.aracAdi != null && oge.aracAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                    sonuc.add(g);
                    break;
                }
            }
        }
        return sonuc;
    }

    public static List<EkranAraciOgesi> filtreleWidgetlar(List<EkranAraciOgesi> widgetlar, String sorgu) {
        List<EkranAraciOgesi> sonuc = new ArrayList<EkranAraciOgesi>();
        if (widgetlar == null) return sonuc;
        String q = sorgu != null ? sorgu.trim().toLowerCase(Locale.getDefault()) : "";
        if (q.length() == 0) {
            sonuc.addAll(widgetlar);
            return sonuc;
        }
        for (EkranAraciOgesi oge : widgetlar) {
            if (oge != null && oge.aracAdi != null && oge.aracAdi.toLowerCase(Locale.getDefault()).contains(q)) {
                sonuc.add(oge);
            }
        }
        return sonuc;
    }

    private Context context;
    private AppWidgetManager manager;
    private AppWidgetHost host;
    private int bekleyenSayfa = 0;
    private int bekleyenWidgetId = -1;
    private AppWidgetProviderInfo bekleyenProviderInfo = null;
    private WidgetIslemDinleyici bekleyenDinleyici = null;

    public WidgetYoneticisi(Context context) {
        this.context = context;
        this.manager = AppWidgetManager.getInstance(context);
        this.host = new AppWidgetHost(context, APPWIDGET_HOST_ID) {
            @Override
            protected AppWidgetHostView onCreateView(Context ctx, int appWidgetId, AppWidgetProviderInfo appWidget) {
                return new TamEkranWidgetHostView(ctx);
            }
        };
    }

    public void kaydetDurum(Bundle outState) {
        if (outState == null) return;
        outState.putInt(STATE_BEKLEYEN_SAYFA, bekleyenSayfa);
        outState.putInt(STATE_BEKLEYEN_ID, bekleyenWidgetId);
        if (bekleyenProviderInfo != null && bekleyenProviderInfo.provider != null) {
            outState.putString(STATE_BEKLEYEN_PROVIDER, bekleyenProviderInfo.provider.flattenToString());
        }
    }

    public void yukleDurum(Bundle savedState) {
        if (savedState == null) return;
        bekleyenSayfa = savedState.getInt(STATE_BEKLEYEN_SAYFA, 0);
        bekleyenWidgetId = savedState.getInt(STATE_BEKLEYEN_ID, -1);
        String providerStr = savedState.getString(STATE_BEKLEYEN_PROVIDER);
        if (providerStr != null && providerStr.length() > 0 && manager != null) {
            try {
                ComponentName cn = ComponentName.unflattenFromString(providerStr);
                if (cn != null) {
                    List<AppWidgetProviderInfo> providers = manager.getInstalledProviders();
                    if (providers != null) {
                        for (AppWidgetProviderInfo info : providers) {
                            if (info != null && cn.equals(info.provider)) {
                                bekleyenProviderInfo = info;
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LauncherLog.d("WidgetYoneticisi", "Widget saglayici durumu yuklenemedi: " + e.getMessage());
            }
        }
    }

    public void startListening() {
        try {
            if (host != null) host.startListening();
        } catch (Throwable t) {
            LauncherLog.w("WidgetYoneticisi", "startListening hatası", t);
        }
    }

    public void stopListening() {
        try {
            if (host != null) host.stopListening();
        } catch (Throwable t) {
            LauncherLog.w("WidgetYoneticisi", "stopListening hatası", t);
        }
    }

    public void temizle() {
        try {
            if (host != null) {
                host.stopListening();
            }
        } catch (Throwable t) {
            LauncherLog.w("WidgetYoneticisi", "temizle hatası", t);
        }
    }

    public void widgetSeciminiBaslat(Activity activity, int sayfa) {
        widgetSeciminiBaslat(activity, sayfa, null);
    }

    public void widgetSeciminiBaslat(final Activity activity, final int sayfa, final WidgetIslemDinleyici dinleyici) {
        if (activity == null || host == null || manager == null) return;
        this.bekleyenSayfa = sayfa;
        this.bekleyenDinleyici = dinleyici;

        List<AppWidgetProviderInfo> providers = null;
        try {
            providers = manager.getInstalledProviders();
        } catch (Throwable t) {
            ArayuzYardimcisi.toast(activity, "Ekran araçları listelenemedi: " + t.getMessage());
            return;
        }

        if (providers == null || providers.isEmpty()) {
            ArayuzYardimcisi.toast(activity, "Cihazınızda kullanılabilir ekran aracı bulunamadı.");
            return;
        }

        final PackageManager pm = activity.getPackageManager();
        final List<EkranAraciOgesi> liste = new ArrayList<EkranAraciOgesi>();

        for (AppWidgetProviderInfo info : providers) {
            if (info == null || info.provider == null) continue;
            EkranAraciOgesi oge = new EkranAraciOgesi();
            oge.info = info;

            String appName = info.provider.getPackageName();
            Drawable appIcon = null;
            try {
                ApplicationInfo ai = pm.getApplicationInfo(info.provider.getPackageName(), 0);
                appName = pm.getApplicationLabel(ai).toString();
                appIcon = pm.getApplicationIcon(ai);
            } catch (Throwable t) {
                LauncherLog.d("WidgetYoneticisi", "Uygulama simgesi alinamadi: " + t.getMessage());
            }
            if (appIcon == null) {
                try {
                    appIcon = pm.getDefaultActivityIcon();
                } catch (Throwable t) {
                    LauncherLog.d("WidgetYoneticisi", "Varsayilan simge alinamadi: " + t.getMessage());
                }
            }

            oge.paketAdi = info.provider.getPackageName();
            oge.uygulamaAdi = appName;
            oge.simge = appIcon;

            String label = null;
            if (Build.VERSION.SDK_INT >= 21) {
                try {
                    label = info.loadLabel(pm);
                } catch (Throwable t) {
                    LauncherLog.d("WidgetYoneticisi", "Widget etiketi yuklenemedi: " + t.getMessage());
                }
            }
            if (label == null || label.trim().isEmpty()) {
                label = info.label;
            }
            if (label == null || label.trim().isEmpty()) {
                label = appName;
            }
            oge.aracAdi = label;

            int widthDp = ArayuzYardimcisi.pxToDp(activity, info.minWidth);
            int heightDp = ArayuzYardimcisi.pxToDp(activity, info.minHeight);
            int cellsW = Math.max(1, (widthDp + 30) / 70);
            int cellsH = Math.max(1, (heightDp + 30) / 70);
            oge.boyutMetni = cellsW + "x" + cellsH;

            liste.add(oge);
        }

        final List<WidgetGrubu> tumGruplar = gruplaVeSirala(liste);
        final List<WidgetGrubu> gorunenGruplar = new ArrayList<WidgetGrubu>(tumGruplar);
        final List<EkranAraciOgesi> gorunenWidgetlar = new ArrayList<EkranAraciOgesi>();
        final WidgetGrubu[] seciliGrup = new WidgetGrubu[1];

        int pad16 = ArayuzYardimcisi.dpToPx(activity, 16);
        int pad8 = ArayuzYardimcisi.dpToPx(activity, 8);
        LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(activity.getResources().getColor(R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        final TextView yaziBaslik = new TextView(activity);
        yaziBaslik.setText("Ekran Aracı Seçin (" + tumGruplar.size() + " uygulama)");
        yaziBaslik.setTextSize(17);
        yaziBaslik.setTypeface(null, Typeface.BOLD);
        yaziBaslik.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
        yaziBaslik.setPadding(0, 0, 0, pad8);
        kok.addView(yaziBaslik);

        final EditText girdiAra = new EditText(activity);
        girdiAra.setHint("Uygulama veya widget ara...");
        girdiAra.setHintTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
        girdiAra.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
        girdiAra.setTextSize(14);
        girdiAra.setSingleLine(true);
        girdiAra.setBackgroundResource(R.drawable.arama_arkaplan);
        int minH = activity.getResources().getDimensionPixelSize(R.dimen.buton_min_yukseklik);
        girdiAra.setMinimumHeight(minH);
        girdiAra.setPadding(pad16, pad8, pad16, pad8);
        LinearLayout.LayoutParams lpAra = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAra.bottomMargin = pad8;
        girdiAra.setLayoutParams(lpAra);
        kok.addView(girdiAra);

        final ListView listeGorunumu = new ListView(activity);
        listeGorunumu.setDivider(new android.graphics.drawable.ColorDrawable(
                activity.getResources().getColor(R.color.renk_ayirici)));
        listeGorunumu.setDividerHeight(1);
        int listeYukseklik = Math.min(
                ArayuzYardimcisi.dpToPx(activity, 360),
                (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.52f));
        LinearLayout.LayoutParams lpListe = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, listeYukseklik);
        lpListe.bottomMargin = pad8;
        listeGorunumu.setLayoutParams(lpListe);
        kok.addView(listeGorunumu);

        AkisSatiriLayout altBar = new AkisSatiriLayout(activity);
        final Button btnGeri = ArayuzYardimcisi.dugmeOlustur(activity, "← Uygulamalar", R.color.renk_vurgu, false);
        btnGeri.setVisibility(View.GONE);
        altBar.addView(btnGeri);
        Button btnIptal = ArayuzYardimcisi.dugmeOlustur(activity, activity.getString(R.string.iptal), R.color.renk_yazi_ikincil, false);
        altBar.addView(btnIptal);
        kok.addView(altBar);

        final BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return seciliGrup[0] == null ? gorunenGruplar.size() : gorunenWidgetlar.size();
            }

            @Override
            public Object getItem(int position) {
                return seciliGrup[0] == null ? gorunenGruplar.get(position) : gorunenWidgetlar.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout layout;
                ImageView simgeView;
                TextView baslikView;
                TextView altBaslikView;
                TextView okView;

                if (convertView == null) {
                    layout = new LinearLayout(activity);
                    layout.setOrientation(LinearLayout.HORIZONTAL);
                    layout.setGravity(Gravity.CENTER_VERTICAL);
                    int p12 = ArayuzYardimcisi.dpToPx(activity, 12);
                    int p8 = ArayuzYardimcisi.dpToPx(activity, 8);
                    layout.setPadding(p8, p8, p8, p8);

                    simgeView = new ImageView(activity);
                    int s40 = ArayuzYardimcisi.dpToPx(activity, 40);
                    LinearLayout.LayoutParams lpSimge = new LinearLayout.LayoutParams(s40, s40);
                    lpSimge.rightMargin = p12;
                    simgeView.setLayoutParams(lpSimge);
                    simgeView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    layout.addView(simgeView);

                    LinearLayout metinKutusu = new LinearLayout(activity);
                    metinKutusu.setOrientation(LinearLayout.VERTICAL);
                    metinKutusu.setLayoutParams(new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                    baslikView = new TextView(activity);
                    baslikView.setTextSize(15);
                    baslikView.setTypeface(null, Typeface.BOLD);
                    baslikView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
                    metinKutusu.addView(baslikView);

                    altBaslikView = new TextView(activity);
                    altBaslikView.setTextSize(12);
                    metinKutusu.addView(altBaslikView);
                    layout.addView(metinKutusu);

                    okView = new TextView(activity);
                    okView.setText("›");
                    okView.setTextSize(20);
                    okView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
                    okView.setPadding(p8, 0, 0, 0);
                    layout.addView(okView);

                    layout.setTag(new View[]{simgeView, baslikView, altBaslikView, okView});
                } else {
                    layout = (LinearLayout) convertView;
                    View[] tag = (View[]) layout.getTag();
                    simgeView = (ImageView) tag[0];
                    baslikView = (TextView) tag[1];
                    altBaslikView = (TextView) tag[2];
                    okView = (TextView) tag[3];
                }

                if (seciliGrup[0] == null) {
                    WidgetGrubu grup = gorunenGruplar.get(position);
                    simgeView.setImageDrawable(grup.simge);
                    baslikView.setText(grup.uygulamaAdi);
                    altBaslikView.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ikincil));
                    altBaslikView.setText(grup.widgetlar.size() + " ekran aracı");
                    okView.setVisibility(View.VISIBLE);
                } else {
                    EkranAraciOgesi item = gorunenWidgetlar.get(position);
                    simgeView.setImageDrawable(item.simge);
                    baslikView.setText(item.aracAdi);
                    altBaslikView.setTextColor(activity.getResources().getColor(R.color.renk_vurgu));
                    altBaslikView.setText("Boyut: " + item.boyutMetni);
                    okView.setVisibility(View.GONE);
                }
                return layout;
            }
        };
        listeGorunumu.setAdapter(adapter);

        final Runnable listeyiYenile = new Runnable() {
            @Override
            public void run() {
                String sorgu = girdiAra.getText() != null ? girdiAra.getText().toString() : "";
                if (seciliGrup[0] == null) {
                    gorunenGruplar.clear();
                    gorunenGruplar.addAll(filtreleGruplar(tumGruplar, sorgu));
                    yaziBaslik.setText("Ekran Aracı Seçin (" + gorunenGruplar.size() + " uygulama)");
                    btnGeri.setVisibility(View.GONE);
                } else {
                    gorunenWidgetlar.clear();
                    gorunenWidgetlar.addAll(filtreleWidgetlar(seciliGrup[0].widgetlar, sorgu));
                    yaziBaslik.setText(seciliGrup[0].uygulamaAdi + " (" + gorunenWidgetlar.size() + ")");
                    btnGeri.setVisibility(View.VISIBLE);
                }
                adapter.notifyDataSetChanged();
            }
        };

        girdiAra.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                listeyiYenile.run();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        final AlertDialog diyalog = new AlertDialog.Builder(activity)
                .setView(kok)
                .create();

        btnGeri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seciliGrup[0] = null;
                girdiAra.setText("");
                listeyiYenile.run();
            }
        });

        btnIptal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diyalog.dismiss();
            }
        });

        diyalog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP && seciliGrup[0] != null) {
                    seciliGrup[0] = null;
                    girdiAra.setText("");
                    listeyiYenile.run();
                    return true;
                }
                return false;
            }
        });

        listeGorunumu.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (seciliGrup[0] == null) {
                    seciliGrup[0] = gorunenGruplar.get(position);
                    girdiAra.setText("");
                    listeyiYenile.run();
                } else {
                    EkranAraciOgesi secilen = gorunenWidgetlar.get(position);
                    diyalog.dismiss();
                    ekranAraciSecildi(activity, secilen.info, sayfa, dinleyici);
                }
            }
        });

        diyalog.show();
    }

    private void ekranAraciSecildi(final Activity activity, final AppWidgetProviderInfo info, final int sayfa, final WidgetIslemDinleyici dinleyici) {
        if (activity == null || info == null || host == null || manager == null) return;
        this.bekleyenSayfa = sayfa;
        this.bekleyenDinleyici = dinleyici;
        this.bekleyenProviderInfo = info;

        int widgetId = -1;
        try {
            widgetId = host.allocateAppWidgetId();
        } catch (Throwable t) {
            ArayuzYardimcisi.toast(activity, "Ekran aracı kimliği alınamadı: " + t.getMessage());
            return;
        }
        this.bekleyenWidgetId = widgetId;

        boolean baglandi = false;
        if (Build.VERSION.SDK_INT >= 16) {
            try {
                baglandi = manager.bindAppWidgetIdIfAllowed(widgetId, info.provider);
            } catch (Throwable t) {
                LauncherLog.w("WidgetYoneticisi", "bindAppWidgetIdIfAllowed hatası", t);
                baglandi = false;
            }
        }

        if (baglandi) {
            yapilandirmayiTamamla(activity, widgetId, info, dinleyici);
        } else {
            if (Build.VERSION.SDK_INT >= 16) {
                Intent bindIntent = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);
                bindIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
                bindIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider);
                try {
                    activity.startActivityForResult(bindIntent, REQUEST_BIND_WIDGET);
                } catch (Throwable t) {
                    yapilandirmayiTamamla(activity, widgetId, info, dinleyici);
                }
            } else {
                yapilandirmayiTamamla(activity, widgetId, info, dinleyici);
            }
        }
    }

    private void yapilandirmayiTamamla(final Activity activity, final int widgetId, final AppWidgetProviderInfo info, final WidgetIslemDinleyici dinleyici) {
        if (info != null && info.configure != null) {
            Intent niyet = new Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE);
            niyet.setComponent(info.configure);
            niyet.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
            try {
                activity.startActivityForResult(niyet, REQUEST_CREATE_WIDGET);
            } catch (Throwable t) {
                // Yapılandırma başlatılamazsa doğrudan ekle
                widgetKaydet(context, bekleyenSayfa, widgetId);
                if (dinleyici != null) dinleyici.onWidgetlerGuncellendi();
                ArayuzYardimcisi.toast(activity, "Ekran aracı masaüstüne eklendi.");
                sifirla();
            }
        } else {
            widgetKaydet(context, bekleyenSayfa, widgetId);
            if (dinleyici != null) dinleyici.onWidgetlerGuncellendi();
            ArayuzYardimcisi.toast(activity, "Ekran aracı masaüstüne eklendi.");
            sifirla();
        }
    }

    private void sifirla() {
        bekleyenWidgetId = -1;
        bekleyenProviderInfo = null;
        bekleyenDinleyici = null;
    }

    public void onActivityResult(final Activity activity, int requestCode, int resultCode, Intent data, final WidgetIslemDinleyici dinleyici) {
        final WidgetIslemDinleyici etkiliDinleyici = (dinleyici != null) ? dinleyici : bekleyenDinleyici;

        if (requestCode == REQUEST_BIND_WIDGET) {
            if (resultCode == Activity.RESULT_OK) {
                if (bekleyenWidgetId != -1 && bekleyenProviderInfo != null) {
                    yapilandirmayiTamamla(activity, bekleyenWidgetId, bekleyenProviderInfo, etkiliDinleyici);
                }
            } else {
                if (bekleyenWidgetId != -1 && host != null) {
                    try { host.deleteAppWidgetId(bekleyenWidgetId); } catch (Throwable t) { LauncherLog.d("WidgetYoneticisi", "Widget silinemedi"); }
                }
                sifirla();
            }
        } else if (requestCode == REQUEST_CREATE_WIDGET) {
            int widgetId = (data != null) ? data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, bekleyenWidgetId) : bekleyenWidgetId;
            if (resultCode == Activity.RESULT_OK) {
                widgetKaydet(context, bekleyenSayfa, widgetId);
                if (etkiliDinleyici != null) etkiliDinleyici.onWidgetlerGuncellendi();
                ArayuzYardimcisi.toast(activity, "Ekran aracı masaüstüne eklendi.");
            } else {
                if (widgetId != -1 && host != null) {
                    try { host.deleteAppWidgetId(widgetId); } catch (Throwable t) { LauncherLog.d("WidgetYoneticisi", "Widget silinemedi"); }
                }
            }
            sifirla();
        }
    }

    public List<WidgetKaydi> getSayfaWidgetleri(int sayfa) {
        List<WidgetKaydi> tumu = tumWidgetleriYukle(context);
        List<WidgetKaydi> sayfaListesi = new ArrayList<WidgetKaydi>();
        for (WidgetKaydi w : tumu) {
            if (w.sayfa == sayfa) {
                sayfaListesi.add(w);
            }
        }
        return sayfaListesi;
    }

    public View widgetGorunumuOlustur(
            final Activity activity,
            final int widgetId,
            final MasaustuKaydi kayit,
            final int sayfa,
            final CellLayout cl,
            final SuruklemeKontrolcusu suruklemeKontrolcusu,
            final WidgetIslemDinleyici dinleyici) {
        if (manager == null || host == null || activity == null) return null;
        try {
            final AppWidgetProviderInfo info = manager.getAppWidgetInfo(widgetId);
            if (info == null) {
                if (kayit != null) {
                    MasaustuModelDeposu.ogeKaldir(activity, kayit.id, SuruklemeVerisi.KAYNAK_MASAUSTU, sayfa, "widget:" + widgetId);
                }
                return null;
            }

            final AppWidgetHostView hostView = host.createView(activity, widgetId, info);
            hostView.setAppWidget(widgetId, info);

            View.OnLongClickListener uzunBasma = new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) {
                        return true;
                    }
                    widgetIslemMenusuGoster(activity, widgetId, info, kayit, sayfa, hostView, cl, suruklemeKontrolcusu, dinleyici);
                    return true;
                }
            };

            if (hostView instanceof TamEkranWidgetHostView) {
                TamEkranWidgetHostView teView = (TamEkranWidgetHostView) hostView;
                teView.setUzunBasmaDinleyicisi(uzunBasma);
                teView.setSuruklemeBaslatGorevi(new Runnable() {
                    @Override
                    public void run() {
                        if (ArayuzYardimcisi.kilitliMiVeUyar(activity)) return;
                        if (activity instanceof AnaEkranActivity && kayit != null) {
                            String etiket = (info.label != null && info.label.trim().length() > 0) ? info.label : "Ekran Aracı";
                            UygulamaBilgisi wApp = new UygulamaBilgisi(etiket, "widget:" + widgetId, null, (Drawable) null);
                            SuruklemeVerisi veri = new SuruklemeVerisi(
                                    wApp, SuruklemeVerisi.KAYNAK_MASAUSTU, sayfa, kayit.cellX, kayit.cellY, kayit.spanX, kayit.spanY)
                                    .withItemId(kayit.id);
                            ((AnaEkranActivity) activity).suruklemeBaslat(hostView, veri);
                        }
                    }
                });
            } else {
                hostView.setOnLongClickListener(uzunBasma);
            }

            return hostView;
        } catch (Throwable t) {
            LauncherLog.w("WidgetYoneticisi", "widgetGorunumuOlustur hatası", t);
            return null;
        }
    }

    private void widgetIslemMenusuGoster(
            final Activity activity,
            final int widgetId,
            final AppWidgetProviderInfo info,
            final MasaustuKaydi kayit,
            final int sayfa,
            final AppWidgetHostView hostView,
            final CellLayout cl,
            final SuruklemeKontrolcusu suruklemeKontrolcusu,
            final WidgetIslemDinleyici dinleyici) {
        int pad16 = ArayuzYardimcisi.dpToPx(activity, 16);
        int pad8 = ArayuzYardimcisi.dpToPx(activity, 8);
        LinearLayout kok = new LinearLayout(activity);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(activity.getResources().getColor(R.color.renk_panel));
        kok.setPadding(pad16, pad16, pad16, pad16);

        TextView baslik = new TextView(activity);
        String etiket = (info != null && info.label != null && info.label.trim().length() > 0) ? info.label : "Ekran Aracı";
        baslik.setText(etiket);
        baslik.setTextSize(16);
        baslik.setTypeface(null, Typeface.BOLD);
        baslik.setTextColor(activity.getResources().getColor(R.color.renk_yazi_ana));
        baslik.setPadding(0, 0, 0, pad8);
        kok.addView(baslik);

        AkisSatiriLayout aksiyonBar = new AkisSatiriLayout(activity);

        boolean boyutlanabilir = info == null || info.resizeMode != AppWidgetProviderInfo.RESIZE_NONE;
        Button btnBoyut = null;
        if (boyutlanabilir && cl != null && cl.getParent() instanceof ViewGroup) {
            btnBoyut = ArayuzYardimcisi.dugmeOlustur(activity, "⤢ Boyutlandır", R.color.renk_vurgu, false);
            aksiyonBar.addView(btnBoyut);
        }

        Button btnKaldir = ArayuzYardimcisi.dugmeOlustur(activity, "🗑️ Kaldır", R.color.renk_yazi_ana, false);
        btnKaldir.setTextColor(0xFFE57373);
        aksiyonBar.addView(btnKaldir);

        Button btnIptal = ArayuzYardimcisi.dugmeOlustur(activity, activity.getString(R.string.iptal), R.color.renk_yazi_ikincil, false);
        aksiyonBar.addView(btnIptal);
        kok.addView(aksiyonBar);

        final AlertDialog diyalog = new AlertDialog.Builder(activity).setView(kok).create();

        if (btnBoyut != null) {
            btnBoyut.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    diyalog.dismiss();
                    if (cl != null && cl.getParent() instanceof ViewGroup && kayit != null) {
                        ViewGroup ust = (ViewGroup) cl.getParent();
                        WidgetBoyutlandirmaCercevesi cerceve = new WidgetBoyutlandirmaCercevesi(
                                activity, cl, hostView, kayit.cellX, kayit.cellY, kayit.spanX, kayit.spanY,
                                new WidgetBoyutlandirmaCercevesi.BoyutlandirmaDinleyicisi() {
                                    @Override
                                    public void onBoyutlandirmaTamamlandi(final int cx, final int cy, final int sx, final int sy) {
                                        MasaustuModelDeposu.modelMutasyonuCalistir(activity, new MasaustuModelDeposu.ModelMutasyonu() {
                                            @Override
                                            public boolean uygula(MasaustuModelDeposu.ModelDurumu durum) {
                                                MasaustuKaydi k = durum.idIleBul(kayit.id);
                                                if (k == null) return false;
                                                k.cellX = cx;
                                                k.cellY = cy;
                                                k.spanX = sx;
                                                k.spanY = sy;
                                                return true;
                                            }
                                        });
                                        if (dinleyici != null) dinleyici.onWidgetlerGuncellendi();
                                    }
                                });
                        ust.addView(cerceve, new ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                }
            });
        }

        btnKaldir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diyalog.dismiss();
                if (kayit != null) {
                    MasaustuModelDeposu.ogeKaldir(activity, kayit.id, SuruklemeVerisi.KAYNAK_MASAUSTU, sayfa, "widget:" + widgetId);
                } else {
                    widgetSil(context, widgetId);
                }
                if (host != null) {
                    try { host.deleteAppWidgetId(widgetId); } catch (Throwable t) { LauncherLog.d("WidgetYoneticisi", "Widget host silinemedi"); }
                }
                if (dinleyici != null) dinleyici.onWidgetlerGuncellendi();
                ArayuzYardimcisi.toast(activity, "Ekran aracı kaldırıldı.");
            }
        });

        btnIptal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diyalog.dismiss();
            }
        });

        diyalog.show();
    }

    public static List<WidgetKaydi> tumWidgetleriYukle(Context context) {
        List<WidgetKaydi> liste = new ArrayList<WidgetKaydi>();
        SharedPreferences sp = AyarBankasi.getAyarlar(context);
        String hamJson = sp.getString(PREF_WIDGETLAR_JSON, "[]");

        try {
            JSONArray arr = new JSONArray(hamJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                liste.add(new WidgetKaydi(obj.getInt("sayfa"), obj.getInt("widgetId")));
            }
        } catch (Throwable t) {
            LauncherLog.w("WidgetYoneticisi", "tumWidgetleriYukle JSON okuma hatası", t);
        }
        return liste;
    }

    public static void widgetleriKaydet(Context context, List<WidgetKaydi> liste) {
        try {
            JSONArray arr = new JSONArray();
            for (WidgetKaydi w : liste) {
                JSONObject obj = new JSONObject();
                obj.put("sayfa", w.sayfa);
                obj.put("widgetId", w.widgetId);
                arr.put(obj);
            }
            SharedPreferences sp = AyarBankasi.getAyarlar(context);
            AyarBankasi.editorKaydet(sp.edit().putString(PREF_WIDGETLAR_JSON, arr.toString()));
        } catch (Throwable t) {
            LauncherLog.e("WidgetYoneticisi", "widgetleriKaydet JSON yazma hatası", t);
        }
    }

    /**
     * Eski PREF_WIDGETLAR_JSON kayıtlarını tek seferde MasaustuModelDeposu (widget:<id>) içine taşır.
     */
    public void migreEt(Context ctx) {
        if (ctx == null) return;
        List<WidgetKaydi> eski = tumWidgetleriYukle(ctx);
        if (eski.isEmpty()) return;
        for (WidgetKaydi wk : eski) {
            String kimlik = "widget:" + wk.widgetId;
            int[] span = varsayilanSpanAl(ctx, wk.widgetId);
            MasaustuModelDeposu.ModelDurumu durum = MasaustuModelDeposu.yukle(ctx);
            boolean varMi = false;
            for (MasaustuKaydi k : durum.ogeler) {
                if (kimlik.equals(k.bilesenKimligi)) {
                    varMi = true;
                    break;
                }
            }
            if (!varMi) {
                widgetModelineEkle(ctx, wk.sayfa, wk.widgetId, span[0], span[1]);
            }
        }
        AyarBankasi.getAyarlar(ctx).edit().remove(PREF_WIDGETLAR_JSON).apply();
    }

    private int[] varsayilanSpanAl(Context ctx, int widgetId) {
        int spanX = 2;
        int spanY = 1;
        if (manager != null) {
            try {
                AppWidgetProviderInfo info = manager.getAppWidgetInfo(widgetId);
                if (info != null) {
                    int wDp = ArayuzYardimcisi.pxToDp(ctx, info.minWidth);
                    int hDp = ArayuzYardimcisi.pxToDp(ctx, info.minHeight);
                    spanX = Math.max(1, Math.min(AyarBankasi.getMasaustuSutun(ctx), (wDp + 30) / 70));
                    spanY = Math.max(1, Math.min(AyarBankasi.getMasaustuSatir(ctx), (hDp + 30) / 70));
                }
            } catch (Throwable t) {
                LauncherLog.d("WidgetYoneticisi", "Widget span alinamadi: " + t.getMessage());
            }
        }
        return new int[]{spanX, spanY};
    }

    private static void widgetModelineEkle(Context ctx, final int sayfa, final int widgetId, final int spanX, final int spanY) {
        final String kimlik = "widget:" + widgetId;
        MasaustuModelDeposu.modelMutasyonuCalistir(ctx, new MasaustuModelDeposu.ModelMutasyonu() {
            @Override
            public boolean uygula(MasaustuModelDeposu.ModelDurumu durum) {
                int hedefSayfa = Math.max(0, Math.min(Math.max(0, durum.toplamSayfa - 1), sayfa));
                int sx = Math.max(1, Math.min(durum.sutun, spanX));
                int sy = Math.max(1, Math.min(durum.satir, spanY));
                int[] bos = bosAlanBul(durum.sayfaOgeleri(hedefSayfa), durum.sutun, durum.satir, sx, sy);
                int cx = bos != null ? bos[0] : 0;
                int cy = bos != null ? bos[1] : 0;
                durum.ogeler.add(new MasaustuKaydi(
                        "w_" + widgetId, MasaustuKaydi.TUR_WIDGET, kimlik, "Widget",
                        MasaustuKaydi.CONTAINER_MASAUSTU, hedefSayfa, cx, cy, sx, sy));
                MasaustuModelDeposu.butunlukDogrulaVeOnar(durum);
                return true;
            }
        });
    }

    private static int[] bosAlanBul(List<MasaustuKaydi> mevcutlar, int sutun, int satir, int sx, int sy) {
        for (int r = 0; r <= satir - sy; r++) {
            for (int c = 0; c <= sutun - sx; c++) {
                boolean cakisma = false;
                for (MasaustuKaydi k : mevcutlar) {
                    if (MasaustuYoneticisi.hucrelerCakisiyorMu(c, r, sx, sy, k.cellX, k.cellY, k.spanX, k.spanY)) {
                        cakisma = true;
                        break;
                    }
                }
                if (!cakisma) return new int[]{c, r};
            }
        }
        return null;
    }

    public void widgetKaydet(Context ctx, int sayfa, int widgetId) {
        if (ctx == null) return;
        int[] span = varsayilanSpanAl(ctx, widgetId);
        widgetModelineEkle(ctx, sayfa, widgetId, span[0], span[1]);
    }

    public static void widgetSil(Context context, int widgetId) {
        List<WidgetKaydi> tumu = tumWidgetleriYukle(context);
        for (int i = 0; i < tumu.size(); i++) {
            if (tumu.get(i).widgetId == widgetId) {
                tumu.remove(i);
                break;
            }
        }
        widgetleriKaydet(context, tumu);
    }
}

