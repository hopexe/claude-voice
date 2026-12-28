package app.voicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Its only job: start the pinned Claude shortcut. */
public class Launch extends Activity {
    private boolean yapildi;
    @Override protected void onCreate(Bundle b) { super.onCreate(b); yapildi = b != null; }
    // Started only once the window is visible, so Android does not block it as a background launch.
    @Override protected void onResume() {
        super.onResume();
        if (yapildi) { finish(); return; }
        yapildi = true;
        try { K.baslat(this); }
        catch (Exception e) {
            startActivity(new Intent(this, Setup.class).putExtra("hata", e.getClass().getSimpleName() + ": " + e.getMessage()));
        }
        finish();
    }
}
