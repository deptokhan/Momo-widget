package com.momo.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextClock;
import android.provider.Settings;
import android.view.animation.PathInterpolator;

public class MorphOverlayService extends Service {
    private WindowManager wm;
    private TextClock clock;
    private static final String CHANNEL = "momo_clock_animation";

    private void showNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL, "Momo Clock Animation",
                NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
        Notification n = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL)
                .setContentTitle("Momo Clock")
                .setContentText("Clock animation running")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .build()
            : new Notification.Builder(this)
                .setContentTitle("Momo Clock")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .build();
        startForeground(101, n);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (clock != null) return START_NOT_STICKY;

        showNotification();

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        clock = new TextClock(this);
        clock.setFormat12Hour("hh:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(0xffffffff);
        clock.setTextSize(64);
        clock.setIncludeFontPadding(false);
        Typeface face = getResources().getFont(R.font.clockdigits);
        clock.setTypeface(face);
        clock.setGravity(Gravity.CENTER);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);

        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = 180;

        try {
            wm.addView(clock, p);
        } catch (Exception e) {
            stopSelf();
            return START_NOT_STICKY;
        }

        AnimatorSet set = new AnimatorSet();
        ObjectAnimator sx = ObjectAnimator.ofFloat(clock, "scaleX", 1.15f, 0.78f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(clock, "scaleY", 1.15f, 0.78f);
        ObjectAnimator move = ObjectAnimator.ofFloat(clock, "translationY", 0f, -100f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(clock, "alpha", 1f, 0f);

        sx.setDuration(850);
        sy.setDuration(850);
        move.setDuration(850);
        alpha.setStartDelay(650);
        alpha.setDuration(200);

        set.playTogether(sx, sy, move, alpha);
        set.setInterpolator(new PathInterpolator(.22f, .8f, .25f, 1f));
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                stopSelf();
            }
        });
        set.start();

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (wm != null && clock != null) {
            try { wm.removeView(clock); } catch (Exception ignored) {}
        }
        clock = null;
        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
