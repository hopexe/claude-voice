package app.voicelauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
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
        // Claude is always listed; any other app only if it is installed or already set up.
        List<VoiceApp> chosen = new ArrayList<VoiceApp>(), missing = new ArrayList<VoiceApp>();
        for (VoiceApp a : VoiceApp.ALL) {
            if (a.shortcutId(this) != null) chosen.add(a);
            else if (a == VoiceApp.CLAUDE || a.isInstalled(this)) missing.add(a);
        }
        for (VoiceApp a : chosen) text(getString(R.string.selected, a.name, a.shortcutLabel(this)), 18, 0xFF1B6E3C);

        if (K.isHomeApp(this)) {
            if (missing.isEmpty()) backStep();
            text(getString(R.string.step_choose), 20, 0xFF222222);
            for (VoiceApp a : missing) shortcuts(a);
            for (VoiceApp a : chosen) shortcuts(a);
            if (chosen.isEmpty()) homeButton(R.string.cancel_home);
            else if (!missing.isEmpty()) backStep();
        } else if (!chosen.isEmpty()) {
            text(getString(R.string.step_done), 20, 0xFF222222);
            for (final VoiceApp a : chosen) button(getString(R.string.start_voice, a.name), new View.OnClickListener() { public void onClick(View v) {
                try { message = null; K.start(Setup.this, a); } catch (Exception e) { message = e.toString(); draw(); }
            }});
            for (final VoiceApp a : chosen) button(getString(R.string.icon_name, a.name, a.iconName(this)), new View.OnClickListener() { public void onClick(View v) { chooseName(a); }});
            text(getString(R.string.icon_name_help), 15, 0xFF666666);
            for (VoiceApp a : missing) text(getString(R.string.can_add, a.name), 16, 0xFF444444);
            if (missing.isEmpty()) text(getString(R.string.choose_again), 15, 0xFF666666);
            homeButton(missing.isEmpty() ? R.string.set_up_again : R.string.open_home_settings);
        } else {
            text(getString(R.string.step_home), 20, 0xFF222222);
            text(getString(R.string.step_home_help), 16, 0xFF444444);
            homeButton(R.string.open_home_settings);
        }
    }

    private void chooseName(final VoiceApp a) {
        new AlertDialog.Builder(this).setTitle(getString(R.string.choose_name, a.name))
                .setSingleChoiceItems(a.iconNames, Arrays.asList(a.iconNames).indexOf(a.iconName(this)), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        d.dismiss();
                        a.setIconName(Setup.this, a.iconNames[i]);
                        draw();
                    }
                }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private void backStep() {
        text(getString(R.string.step_back), 20, 0xFF222222);
        homeButton(R.string.change_home_back);
    }

    private void shortcuts(final VoiceApp a) {
        text(a.name, 18, 0xFF222222);
        try {
            List<K.Item> l = K.list(this, a);
            if (l.isEmpty()) text(getString(R.string.none_found, a.name), 16, 0xFFB3261E);
            for (final K.Item o : l) button(o.name, new View.OnClickListener() { public void onClick(View v) {
                try { K.pin(Setup.this, a, o); message = null; } catch (Exception e) { message = e.toString(); }
                draw();
            }});
        } catch (Exception e) { text(getString(R.string.list_failed, e.toString()), 16, 0xFFB3261E); }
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
