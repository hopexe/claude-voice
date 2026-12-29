package app.voicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Starts the pinned Claude shortcut. */
public class Launch extends Activity {
    private boolean done;
    VoiceApp app() { return VoiceApp.CLAUDE; }
    @Override protected void onCreate(Bundle b) { super.onCreate(b); done = b != null; }
    // Started only once the window is visible, so Android does not block it as a background launch.
    @Override protected void onResume() {
        super.onResume();
        if (done) { finish(); return; }
        done = true;
        if (app().shortcutId(this) == null) { startActivity(new Intent(this, Setup.class)); finish(); return; }
        try { K.start(this, app()); }
        catch (Exception e) {
            startActivity(new Intent(this, Setup.class).putExtra("error", e.getClass().getSimpleName() + ": " + e.getMessage()));
        }
        finish();
    }
}
