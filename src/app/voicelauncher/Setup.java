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
    private LinearLayout k;
    private String mesaj;

    @Override protected void onCreate(Bundle b) { super.onCreate(b); mesaj = getIntent().getStringExtra("hata"); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); mesaj = i.getStringExtra("hata"); }
    @Override protected void onResume() { super.onResume(); ciz(); }

    private void ciz() {
        int d = (int) (20 * getResources().getDisplayMetrics().density);
        k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(d, d, d, d * 3);
        ScrollView s = new ScrollView(this);
        // From Android 15 content is drawn behind the system bars: keep it clear of them and use dark status bar icons.
        s.setFitsSystemWindows(true);
        if (Build.VERSION.SDK_INT >= 35) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        s.addView(k);
        setContentView(s);

        if (mesaj != null) yazi("Error: " + mesaj, 16, 0xFFB3261E);
        boolean ana = K.anaEkranMi(this);
        boolean secili = K.id(this) != null;
        if (secili) yazi("Selected: " + K.p(this).getString("ad", ""), 18, 0xFF1B6E3C);

        if (ana) {
            yazi(secili ? "3. Now switch back to your own home app" : "2. Choose the shortcut that starts voice mode", 20, 0xFF222222);
            if (secili) anaEkranDugmesi("Change home app back");
            try {
                List<K.Oge> l = K.listele(this);
                if (l.isEmpty()) yazi("No Claude shortcuts found. Open Claude once, then come back here.", 16, 0xFFB3261E);
                for (final K.Oge o : l) dugme(o.ad, new View.OnClickListener() { public void onClick(View v) {
                    try { K.sabitle(Setup.this, o); mesaj = null; } catch (Exception e) { mesaj = e.toString(); }
                    ciz();
                }});
            } catch (Exception e) { yazi("Couldn't load the list: " + e, 16, 0xFFB3261E); }
            if (!secili) anaEkranDugmesi("Cancel and change home app back");
        } else if (secili) {
            yazi("4. Setup is done, try it", 20, 0xFF222222);
            dugme("Start voice mode", new View.OnClickListener() { public void onClick(View v) {
                try { mesaj = null; K.baslat(Setup.this); } catch (Exception e) { mesaj = e.toString(); ciz(); }
            }});
            yazi("If it doesn't open, choose the shortcut again:", 15, 0xFF666666);
            anaEkranDugmesi("Set up again");
        } else {
            yazi("1. Temporarily set your home app to \"Claude Voice\"", 20, 0xFF222222);
            yazi("After choosing it, press the home button or use the home gesture and this screen will open again. Once you've chosen the shortcut, you'll switch back to your own home app.", 16, 0xFF444444);
            anaEkranDugmesi("Open home app settings");
        }
    }

    private void anaEkranDugmesi(String ad) {
        dugme(ad, new View.OnClickListener() { public void onClick(View v) {
            try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
            catch (Exception e) {
                try { startActivity(new Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS")); }
                catch (Exception e2) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            }
        }});
    }
    private void yazi(String t, int sp, int renk) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(sp); v.setTextColor(renk); v.setPadding(0, 20, 0, 20);
        k.addView(v);
    }
    private void dugme(String t, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false); b.setTextSize(17); b.setOnClickListener(l);
        k.addView(b);
    }
}
