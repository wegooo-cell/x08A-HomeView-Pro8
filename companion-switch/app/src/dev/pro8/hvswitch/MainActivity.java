package dev.pro8.hvswitch;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.TextView;

/** Requests overlay access and starts the floating switch. */
public final class MainActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView text = new TextView(this);
        text.setTextSize(20);
        text.setGravity(Gravity.CENTER);
        setContentView(text);
        if (!Settings.canDrawOverlays(this)) {
            text.setText("请允许 HV Switch 显示在其他应用上层");
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(new Intent(this, SwitchService.class));
        else startService(new Intent(this, SwitchService.class));
        text.setText("HV Switch 已启动\n点屏幕右侧的 ⇄ 圆球切换桌面");
        finish();
    }

    @Override protected void onResume() {
        super.onResume();
        if (Settings.canDrawOverlays(this)) {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(new Intent(this, SwitchService.class));
            else startService(new Intent(this, SwitchService.class));
            finish();
        }
    }
}
