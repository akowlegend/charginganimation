package com.akramjon.chargeanim;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.view.WindowManager;
public class ChargeActivity extends Activity {
    ChargeView v;
    Handler h = new Handler(Looper.getMainLooper());
    Runnable closer = this::finish;
    BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_POWER_DISCONNECTED.equals(i.getAction())) finish();
            else if (Intent.ACTION_BATTERY_CHANGED.equals(i.getAction())) setLevel(i);
        }
    };
    void setLevel(Intent b) {
        int l = b.getIntExtra("level", 0), s = b.getIntExtra("scale", 100);
        v.setLevel(l * 100 / Math.max(s, 1));
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setShowWhenLocked(true); setTurnScreenOn(true);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
            0x00000002 | 0x00000004 | 0x00000200 | 0x00000400 | 0x00000100 | 0x00001000);
        v = new ChargeView(this);
        setContentView(v);
        IntentFilter f = new IntentFilter(Intent.ACTION_POWER_DISCONNECTED);
        f.addAction(Intent.ACTION_BATTERY_CHANGED);
        Intent sticky = registerReceiver(rx, f);
        if (sticky != null) setLevel(sticky);
        schedule(getIntent());
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); schedule(i); }
    void schedule(Intent i) {
        long rem = i.getLongExtra("until", 0) - SystemClock.elapsedRealtime();
        if (rem <= 0) { finish(); return; }
        h.removeCallbacks(closer); h.postDelayed(closer, rem);
    }
    @Override protected void onDestroy() { h.removeCallbacks(closer); unregisterReceiver(rx); super.onDestroy(); }
}
