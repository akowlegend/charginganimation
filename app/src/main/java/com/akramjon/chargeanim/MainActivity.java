package com.akramjon.chargeanim;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 96, 48, 48); l.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView tv = new TextView(this);
        tv.setText("Charge Animation\n\nQuyidagi 3 qadamni bajaring, keyin zaryadkani ulab ko'ring."); tv.setTextSize(18);
        l.addView(tv);
        l.addView(btn("1. Boshqa ilovalar ustida ko'rsatish (ruxsat)", () ->
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())))));
        l.addView(btn("2. Batareya cheklovini o'chirish", () ->
            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())))));
        l.addView(btn("3. Ishga tushirish", () -> {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            startForegroundService(new Intent(this, ChargeService.class));
            Toast.makeText(this, "Xizmat ishga tushdi", Toast.LENGTH_SHORT).show();
        }));
        l.addView(btn("Sinab ko'rish (30 soniya)", () ->
            startForegroundService(new Intent(this, ChargeService.class).putExtra("test", true))));
        setContentView(l);
    }
    Button btn(String s, Runnable r) { Button x = new Button(this); x.setText(s); x.setOnClickListener(v -> r.run()); return x; }
}
