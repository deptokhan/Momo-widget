package com.momo.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;
import android.view.animation.PathInterpolator;

public class MorphOverlayService extends Service {
    private WindowManager wm; private TextView clock;
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (clock != null) return START_NOT_STICKY;
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        clock = new TextView(this); clock.setText("12:34");
        clock.setTextColor(0xffffffff); clock.setTextSize(64); clock.setIncludeFontPadding(false);
        Typeface face = getResources().getFont(R.font.clockdigits); clock.setTypeface(face);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = getResources().getDisplayMetrics().widthPixels / 2 - 120; p.y = 180;
        try { wm.addView(clock, p); } catch (Exception e) { stopSelf(); return START_NOT_STICKY; }
        // Starter morph: production pass will calibrate target coordinates against the actual launcher widget.
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator sx = ObjectAnimator.ofFloat(clock, "scaleX", 1f, .72f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(clock, "scaleY", 1f, .72f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(clock, "alpha", 1f, 0f);
        sx.setDuration(620); sy.setDuration(620); alpha.setStartDelay(520); alpha.setDuration(180);
        set.playTogether(sx, sy, alpha); set.setInterpolator(new PathInterpolator(.22f, .8f, .25f, 1f));
        set.addListener(new android.animation.AnimatorListenerAdapter(){ @Override public void onAnimationEnd(android.animation.Animator a){ stopSelf(); }});
        set.start(); return START_NOT_STICKY;
    }
    @Override public void onDestroy(){ if(wm!=null && clock!=null) try{wm.removeView(clock);}catch(Exception ignored){} clock=null; super.onDestroy(); }
    @Override public IBinder onBind(Intent intent){ return null; }
}
