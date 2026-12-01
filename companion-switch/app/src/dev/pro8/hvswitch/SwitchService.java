package dev.pro8.hvswitch;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Two floating launcher buttons: HomeView icon and Mi Home mark. */
public final class SwitchService extends Service {
    private static final String CHANNEL = "hvswitch";
    private static final String HOMEVIEW_PKG = "io.github.wegooo_cell.homeview";
    private static final String HOMEVIEW_ACT = "dev.pro8.homeview.direct.HomeActivity";
    private static final String VENDOR_PKG = "com.xiaomi.micolauncher";
    private static final String VENDOR_ACT = "com.xiaomi.micolauncher.Launcher";
    private static final String MI_PKG = "com.xiaomi.smarthome";
    private static final int MI_DARK = 0xE6323234;

    private WindowManager manager;
    private View panel;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel(
                CHANNEL, "HV Switch", NotificationManager.IMPORTANCE_MIN));
        Notification n = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_menu_directions)
                .setContentTitle("HV Switch")
                .setContentText("HomeView / 原生桌面")
                .setOngoing(true)
                .build();
        startForeground(1, n);
        if (panel == null) addPanel();
        return START_STICKY;
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + .5f);
    }

    private Drawable appIcon(String pkg, String fallbackPkg) {
        PackageManager pm = getPackageManager();
        try { return pm.getApplicationIcon(pkg); } catch (Exception ignored) { }
        try { return pm.getApplicationIcon(fallbackPkg); } catch (Exception ignored) { }
        return null;
    }

    private View roundButton(Drawable drawable, int bgColor, float iconDp, String fallbackText,
                             final String pkg, final String act) {
        FrameLayout frame = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        frame.setBackground(bg);
        if (drawable != null) {
            ImageView image = new ImageView(this);
            image.setImageDrawable(drawable);
            FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp));
            ip.gravity = Gravity.CENTER;
            frame.addView(image, ip);
        } else {
            TextView text = new TextView(this);
            text.setText(fallbackText);
            text.setTextSize(15);
            text.setGravity(Gravity.CENTER);
            text.setTextColor(0xFFFFFFFF);
            frame.addView(text, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        frame.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { open(pkg, act); }
        });
        return frame;
    }

    private void addPanel() {
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        Drawable house;
        try { house = getResources().getDrawable(R.drawable.house_outline); } catch (RuntimeException e) { house = null; }
        View home = roundButton(house, MI_DARK, 30f, "HV", HOMEVIEW_PKG, HOMEVIEW_ACT);
        Drawable mi;
        try { mi = getResources().getDrawable(R.drawable.mi_mark); } catch (RuntimeException e) { mi = null; }
        View vendor = roundButton(mi, MI_DARK, 30f, "MI", VENDOR_PKG, VENDOR_ACT);

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(dp(54), dp(54));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(dp(54), dp(54));
        lp2.topMargin = dp(8);
        box.addView(home, lp1);
        box.addView(vendor, lp2);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        lp.x = dp(8);
        try {
            manager.addView(box, lp);
            panel = box;
        } catch (RuntimeException ignored) {
            // Overlay permission missing.
        }
    }

    private void open(String pkg, String act) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(pkg, act));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try { startActivity(intent); } catch (RuntimeException ignored) { }
    }

    @Override public void onDestroy() {
        if (panel != null && manager != null) {
            try { manager.removeView(panel); } catch (RuntimeException ignored) { }
        }
        panel = null;
        super.onDestroy();
    }
}
