package com.akramjon.chargeanim;
import android.app.*;
import android.content.*;
import android.os.*;
public class ChargeService extends Service {
    static final long SHOW_MS = 30000;
    long until = 0;
    BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            String a = i.getAction();
            if (Intent.ACTION_POWER_CONNECTED.equals(a)) {
                until = SystemClock.elapsedRealtime() + SHOW_MS; show();
            } else if (Intent.ACTION_POWER_DISCONNECTED.equals(a)) {
                until = 0;
            } else if (Intent.ACTION_SCREEN_ON.equals(a)) {
                if (until > SystemClock.elapsedRealtime()) show();
            }
        }
    };
    void show() {
        Intent i = new Intent(this, ChargeActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("until", until);
        startActivity(i);
    }
    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel ch = new NotificationChannel("c", "Charge", NotificationManager.IMPORTANCE_MIN);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "c")
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentTitle("Charge Animation ishlayapti").build();
        startForeground(1, n);
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_POWER_CONNECTED);
        f.addAction(Intent.ACTION_POWER_DISCONNECTED);
        f.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(rx, f);
    }
    @Override public int onStartCommand(Intent i, int f, int s) {
        if (i != null && i.getBooleanExtra("test", false)) {
            until = SystemClock.elapsedRealtime() + SHOW_MS; show();
        }
        return START_STICKY;
    }
    @Override public void onDestroy() { unregisterReceiver(rx); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
