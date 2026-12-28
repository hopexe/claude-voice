package app.voicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public class Setup extends Activity {
    private LinearLayout root;
    private String message;

    @Override protected void onCreate(Bundle b) { super.onCreate(b); message = getIntent().getStringExtra("error"); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); message = i.getStringExtra("error"); }
    @Override protected void onResume() { super.onResume(); draw(); }

    private void draw() {
        int d = (int) (20 * getResources().getDisplayMetrics().density);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(d, d, d, d * 3);
        ScrollView s = new ScrollView(this);
        // From Android 15 content is drawn behind the system bars: keep it clear of them and use dark status bar icons.
        s.setFitsSystemWindows(true);
        if (Build.VERSION.SDK_INT >= 35) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        s.addView(root);
        setContentView(s);

        if (message != null) text(getString(R.string.error, message), 16, 0xFFB3261E);
        boolean isHome = K.isHomeApp(this);
        boolean selected = K.id(this) != null;
        if (selected) text(getString(R.string.selected, K.p(this).getString(K.NAME, "")), 18, 0xFF1B6E3C);

        if (isHome) {
            text(getString(selected ? R.string.step_back : R.string.step_choose), 20, 0xFF222222);
            if (selected) homeButton(R.string.change_home_back);
            try {
                List<K.Item> l = K.list(this);
                if (l.isEmpty()) text(getString(R.string.none_found), 16, 0xFFB3261E);
                for (final K.Item o : l) button(o.name, new View.OnClickListener() { public void onClick(View v) {
                    try { K.pin(Setup.this, o); message = null; } catch (Exception e) { message = e.toString(); }
                    draw();
                }});
            } catch (Exception e) { text(getString(R.string.list_failed, e.toString()), 16, 0xFFB3261E); }
            if (!selected) homeButton(R.string.cancel_home);
        } else if (selected) {
            text(getString(R.string.step_done), 20, 0xFF222222);
            button(getString(R.string.start_voice), new View.OnClickListener() { public void onClick(View v) {
                try { message = null; K.start(Setup.this); } catch (Exception e) { message = e.toString(); draw(); }
            }});
            text(getString(R.string.choose_again), 15, 0xFF666666);
            homeButton(R.string.set_up_again);
        } else {
            text(getString(R.string.step_home), 20, 0xFF222222);
            text(getString(R.string.step_home_help), 16, 0xFF444444);
            homeButton(R.string.open_home_settings);
        }
    }

    private void homeButton(int label) {
        button(getString(label), new View.OnClickListener() { public void onClick(View v) {
            try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
            catch (Exception e) {
                try { startActivity(new Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS")); }
                catch (Exception e2) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            }
        }});
    }
    private void text(String t, int sp, int color) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(sp); v.setTextColor(color); v.setPadding(0, 20, 0, 20);
        root.addView(v);
    }
    private void button(String t, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false); b.setTextSize(17); b.setOnClickListener(l);
        root.addView(b);
    }
}
