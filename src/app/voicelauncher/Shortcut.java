package app.voicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** For the "Launch Shortcut" list in apps such as MacroDroid. */
public class Shortcut extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent i = new Intent(Intent.ACTION_MAIN).setClass(this, Launch.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent r = new Intent();
        r.putExtra(Intent.EXTRA_SHORTCUT_INTENT, i);
        r.putExtra(Intent.EXTRA_SHORTCUT_NAME, "Opus");
        r.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext(this, R.drawable.ikon));
        setResult(RESULT_OK, r);
        finish();
    }
}
