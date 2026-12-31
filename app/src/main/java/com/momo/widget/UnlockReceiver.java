package com.momo.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.os.Build;

public class UnlockReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_USER_PRESENT.equals(intent.getAction())
                && Settings.canDrawOverlays(context)) {
            Intent service = new Intent(context, MorphOverlayService.class);
            if (Build.VERSION.SDK_INT >= 26)
                context.startForegroundService(service);
            else
                context.startService(service);
        }
    }
}
