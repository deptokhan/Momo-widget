package com.momo.widget;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){ super.onCreate(b);
  LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,36,28,28);
  TextView title=new TextView(this); title.setText("Momo Widget\n\nClockDigits • Morph + Wave\n\nপ্রথমে Overlay permission দিন। এরপর Home Screen-এ Momo Clock widget যোগ করুন।"); title.setTextSize(18); root.addView(title);
  Button permission=new Button(this); permission.setText("Enable overlay permission"); permission.setOnClickListener(v->{Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())); startActivity(i);}); root.addView(permission);
  Button preview=new Button(this); preview.setText("Test unlock animation"); preview.setOnClickListener(v->startService(new Intent(this,MorphOverlayService.class))); root.addView(preview);
  setContentView(root);
 }
}
