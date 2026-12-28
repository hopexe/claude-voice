package app.voicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** For the "Launch Shortcut" list in apps such as MacroDroid. */
public class Shortcut extends Activity {
    Class<?> target() { return Launch.class; }
    VoiceApp app() { return VoiceApp.CLAUDE; }
    int icon() { return R.drawable.icon; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent i = new Intent(Intent.ACTION_MAIN).setClass(this, target()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent r = new Intent();
        r.putExtra(Intent.EXTRA_SHORTCUT_INTENT, i);
        r.putExtra(Intent.EXTRA_SHORTCUT_NAME, app().iconName(this));
        r.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext(this, icon()));
        setResult(RESULT_OK, r);
        finish();
    }
}
