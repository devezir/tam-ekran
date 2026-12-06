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
    private boolean suruklemeTetiklendi = false;
    private float downX;
    private float downY;
    private final int touchSlop;
    private OnLongClickListener uzunBasmaDinleyicisi;
    private Runnable suruklemeBaslatGorevi;

    private final Runnable uzunBasmaGorevi = new Runnable() {
        @Override
        public void run() {
            uzunBasildi = true;
            suruklemeTetiklendi = false;
            SurukleBirakYardimcisi.titresim(getContext(), 25);
        }
    };

    public TamEkranWidgetHostView(Context context) {
        super(context);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setUzunBasmaDinleyicisi(OnLongClickListener dinleyici) {
        this.uzunBasmaDinleyicisi = dinleyici;
    }

    public void setSuruklemeBaslatGorevi(Runnable gorev) {
        this.suruklemeBaslatGorevi = gorev;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (uzunBasildi && ev.getAction() != MotionEvent.ACTION_DOWN) {
            return true;
        }
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                uzunBasildi = false;
                suruklemeTetiklendi = false;
                downX = ev.getX();
                downY = ev.getY();
                removeCallbacks(uzunBasmaGorevi);
                postDelayed(uzunBasmaGorevi, ViewConfiguration.getLongPressTimeout());
                break;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(ev.getX() - downX) > touchSlop || Math.abs(ev.getY() - downY) > touchSlop) {
                    removeCallbacks(uzunBasmaGorevi);
                    if (uzunBasildi && !suruklemeTetiklendi && suruklemeBaslatGorevi != null) {
                        suruklemeTetiklendi = true;
                        uzunBasildi = false;
                        suruklemeBaslatGorevi.run();
                        return true;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                removeCallbacks(uzunBasmaGorevi);
                if (uzunBasildi && !suruklemeTetiklendi && ev.getAction() == MotionEvent.ACTION_UP) {
                    uzunBasildi = false;
                    if (uzunBasmaDinleyicisi != null) {
                        uzunBasmaDinleyicisi.onLongClick(this);
                    }
                    return true;
                }
                uzunBasildi = false;
                break;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (uzunBasildi || suruklemeTetiklendi) {
            if (ev.getAction() == MotionEvent.ACTION_MOVE && !suruklemeTetiklendi && suruklemeBaslatGorevi != null) {
                if (Math.abs(ev.getX() - downX) > touchSlop || Math.abs(ev.getY() - downY) > touchSlop) {
                    suruklemeTetiklendi = true;
                    uzunBasildi = false;
                    suruklemeBaslatGorevi.run();
                    return true;
                }
            } else if (ev.getAction() == MotionEvent.ACTION_UP && uzunBasildi && !suruklemeTetiklendi) {
                uzunBasildi = false;
                if (uzunBasmaDinleyicisi != null) {
                    uzunBasmaDinleyicisi.onLongClick(this);
                }
                return true;
            } else if (ev.getAction() == MotionEvent.ACTION_CANCEL) {
                uzunBasildi = false;
                suruklemeTetiklendi = false;
            }
            return true;
        }
        return super.onTouchEvent(ev);
    }

    @Override
    public void cancelLongPress() {
        super.cancelLongPress();
        uzunBasildi = false;
        removeCallbacks(uzunBasmaGorevi);
    }
}
