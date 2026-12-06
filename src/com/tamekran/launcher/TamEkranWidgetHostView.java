package com.tamekran.launcher;

import android.appwidget.AppWidgetHostView;
import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

/**
 * AOSP Launcher3 / Nova standardında uzun basmayı yakalayan AppWidgetHostView alt sınıfı.
 * Kısa dokunuş ve kaydırmalar widget'ın kendisine iletilir; uzun basma ise başlatıcıya
 * yakalanarak boş ekran menüsünün açılmasını önler.
 */
public class TamEkranWidgetHostView extends AppWidgetHostView {

    private boolean uzunBasildi = false;
    private float downX;
    private float downY;
    private final int touchSlop;
    private OnLongClickListener uzunBasmaDinleyicisi;

    private final Runnable uzunBasmaGorevi = new Runnable() {
        @Override
        public void run() {
            uzunBasildi = true;
            if (uzunBasmaDinleyicisi != null) {
                uzunBasmaDinleyicisi.onLongClick(TamEkranWidgetHostView.this);
            } else {
                performLongClick();
            }
        }
    };

    public TamEkranWidgetHostView(Context context) {
        super(context);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setUzunBasmaDinleyicisi(OnLongClickListener dinleyici) {
        this.uzunBasmaDinleyicisi = dinleyici;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (uzunBasildi && ev.getAction() != MotionEvent.ACTION_DOWN) {
            return true;
        }
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                uzunBasildi = false;
                downX = ev.getX();
                downY = ev.getY();
                removeCallbacks(uzunBasmaGorevi);
                postDelayed(uzunBasmaGorevi, ViewConfiguration.getLongPressTimeout());
                break;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(ev.getX() - downX) > touchSlop || Math.abs(ev.getY() - downY) > touchSlop) {
                    removeCallbacks(uzunBasmaGorevi);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                removeCallbacks(uzunBasmaGorevi);
                uzunBasildi = false;
                break;
        }
        return false;
    }

    @Override
    public void cancelLongPress() {
        super.cancelLongPress();
        uzunBasildi = false;
        removeCallbacks(uzunBasmaGorevi);
    }
}
