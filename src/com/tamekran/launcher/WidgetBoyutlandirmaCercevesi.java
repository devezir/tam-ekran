package com.tamekran.launcher;

import android.appwidget.AppWidgetHostView;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/**
 * Tam Ekran - Widget Yeniden Boyutlandırma Çerçevesi (AppWidgetResizeFrame).
 * Seçilen widget etrafında 4 kenar tutamacı çizer; sürüklenince ızgara hücrelerine
 * oturtur ve boş alana dokunulunca yeni (cellX, cellY, spanX, spanY) değerini kaydeder.
 */
public class WidgetBoyutlandirmaCercevesi extends View {

    public interface BoyutlandirmaDinleyicisi {
        void onBoyutlandirmaTamamlandi(int cellX, int cellY, int spanX, int spanY);
    }

    private final CellLayout cellLayout;
    private final View widgetView;
    private final BoyutlandirmaDinleyicisi dinleyici;

    private int cellX, cellY, spanX, spanY;
    private int aktifKenar = 0; // 0: yok, 1: sol, 2: sağ, 3: üst, 4: alt
    private final Paint cerceveBoyasi;
    private final Paint tutamacBoyasi;
    private final int tutamacYaricap;

    public WidgetBoyutlandirmaCercevesi(
            Context context,
            CellLayout cellLayout,
            View widgetView,
            int cellX, int cellY, int spanX, int spanY,
            BoyutlandirmaDinleyicisi dinleyici) {
        super(context);
        this.cellLayout = cellLayout;
        this.widgetView = widgetView;
        this.cellX = cellX;
        this.cellY = cellY;
        this.spanX = Math.max(1, spanX);
        this.spanY = Math.max(1, spanY);
        this.dinleyici = dinleyici;

        this.tutamacYaricap = ArayuzYardimcisi.dpToPx(context, 8);
        this.cerceveBoyasi = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.cerceveBoyasi.setStyle(Paint.Style.STROKE);
        this.cerceveBoyasi.setStrokeWidth(ArayuzYardimcisi.dpToPx(context, 2.5f));
        this.cerceveBoyasi.setColor(0xFF00E5FF);

        this.tutamacBoyasi = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.tutamacBoyasi.setStyle(Paint.Style.FILL);
        this.tutamacBoyasi.setColor(0xFF00E5FF);
    }

    private float[] cerceveKoordinatlari() {
        int padL = cellLayout.getPaddingLeft();
        int padT = cellLayout.getPaddingTop();
        int usableW = cellLayout.getWidth() - padL - cellLayout.getPaddingRight();
        int usableH = cellLayout.getHeight() - padT - cellLayout.getPaddingBottom();
        int cellW = usableW / Math.max(1, cellLayout.getSutunSayisi());
        int cellH = usableH / Math.max(1, cellLayout.getSatirSayisi());
        float l = padL + cellX * cellW;
        float t = padT + cellY * cellH;
        float r = l + spanX * cellW;
        float b = t + spanY * cellH;
        return new float[]{l, t, r, b, cellW, cellH};
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float[] k = cerceveKoordinatlari();
        float l = k[0], t = k[1], r = k[2], b = k[3];
        canvas.drawRect(l, t, r, b, cerceveBoyasi);
        float midX = (l + r) / 2.0f;
        float midY = (t + b) / 2.0f;
        canvas.drawCircle(l, midY, tutamacYaricap, tutamacBoyasi);
        canvas.drawCircle(r, midY, tutamacYaricap, tutamacBoyasi);
        canvas.drawCircle(midX, t, tutamacYaricap, tutamacBoyasi);
        canvas.drawCircle(midX, b, tutamacYaricap, tutamacBoyasi);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        float[] k = cerceveKoordinatlari();
        float l = k[0], t = k[1], r = k[2], b = k[3];
        float cellW = Math.max(1f, k[4]);
        float cellH = Math.max(1f, k[5]);
        float esik = tutamacYaricap * 2.5f;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                float midX = (l + r) / 2.0f;
                float midY = (t + b) / 2.0f;
                if (Math.hypot(x - l, y - midY) <= esik) aktifKenar = 1;
                else if (Math.hypot(x - r, y - midY) <= esik) aktifKenar = 2;
                else if (Math.hypot(x - midX, y - t) <= esik) aktifKenar = 3;
                else if (Math.hypot(x - midX, y - b) <= esik) aktifKenar = 4;
                else {
                    kapatVeKaydet();
                    return true;
                }
                return true;

            case MotionEvent.ACTION_MOVE:
                if (aktifKenar == 0) return true;
                int[] hedef = cellLayout.pixelToCell(x, y);
                int hx = hedef[0];
                int hy = hedef[1];
                int nx = cellX, ny = cellY, nsx = spanX, nsy = spanY;

                if (aktifKenar == 1) { // Sol
                    int sag = cellX + spanX;
                    nx = Math.max(0, Math.min(sag - 1, hx));
                    nsx = sag - nx;
                } else if (aktifKenar == 2) { // Sağ
                    nsx = Math.max(1, Math.min(cellLayout.getSutunSayisi() - cellX, hx - cellX + 1));
                } else if (aktifKenar == 3) { // Üst
                    int alt = cellY + spanY;
                    ny = Math.max(0, Math.min(alt - 1, hy));
                    nsy = alt - ny;
                } else if (aktifKenar == 4) { // Alt
                    nsy = Math.max(1, Math.min(cellLayout.getSatirSayisi() - cellY, hy - cellY + 1));
                }

                if ((nx != cellX || ny != cellY || nsx != spanX || nsy != spanY)
                        && cellLayout.alanBosMu(nx, ny, nsx, nsy, widgetView)) {
                    cellX = nx;
                    cellY = ny;
                    spanX = nsx;
                    spanY = nsy;
                    if (widgetView.getLayoutParams() instanceof CellLayout.LayoutParams) {
                        CellLayout.LayoutParams lp = (CellLayout.LayoutParams) widgetView.getLayoutParams();
                        lp.cellX = cellX;
                        lp.cellY = cellY;
                        lp.spanX = spanX;
                        lp.spanY = spanY;
                        widgetView.requestLayout();
                    }
                    if (Build.VERSION.SDK_INT >= 16 && widgetView instanceof AppWidgetHostView) {
                        int wDp = ArayuzYardimcisi.pxToDp(getContext(), (int) (spanX * cellW));
                        int hDp = ArayuzYardimcisi.pxToDp(getContext(), (int) (spanY * cellH));
                        ((AppWidgetHostView) widgetView).updateAppWidgetSize(null, wDp, hDp, wDp, hDp);
                    }
                    invalidate();
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                aktifKenar = 0;
                return true;
        }
        return true;
    }

    public void kapatVeKaydet() {
        if (getParent() instanceof ViewGroup) {
            ((ViewGroup) getParent()).removeView(this);
        }
        if (dinleyici != null) {
            dinleyici.onBoyutlandirmaTamamlandi(cellX, cellY, spanX, spanY);
        }
    }
}
