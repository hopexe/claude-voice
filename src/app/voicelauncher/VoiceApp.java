package app.voicelauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import java.util.Arrays;

/** An app whose voice mode can be opened, with its chosen shortcut and icon name. */
final class VoiceApp {
    // The Claude keys are the ones from 1.1, so an existing setup carries over.
    static final VoiceApp CLAUDE = new VoiceApp("Claude", "com.anthropic.claude", "id", "ad", Shortcut.class,
            "Opus", "Sonnet", "Haiku", "Fable");
    static final VoiceApp CHATGPT = new VoiceApp("ChatGPT", "com.openai.chatgpt", "chatgpt_id", "chatgpt_name", ShortcutChatGpt.class,
            "Astra", "Sol", "Terra", "Luna");
    static final VoiceApp[] ALL = { CLAUDE, CHATGPT };

    final String name, pkg, idKey, labelKey;
    /** Names to choose from, the default first. The manifest has one activity-alias for each, called name + icon name. */
    final String[] iconNames;
    private final Class<?> shortcutActivity;

    private VoiceApp(String name, String pkg, String idKey, String labelKey, Class<?> shortcutActivity, String... iconNames) {
        this.name = name; this.pkg = pkg; this.idKey = idKey; this.labelKey = labelKey;
        this.shortcutActivity = shortcutActivity; this.iconNames = iconNames;
    }

    boolean isInstalled(Context c) {
        try { c.getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }
    String shortcutId(Context c) { return K.p(c).getString(idKey, null); }
    String shortcutLabel(Context c) { return K.p(c).getString(labelKey, ""); }

    String iconName(Context c) {
        String s = K.p(c).getString(name + "_icon", iconNames[0]);
        return Arrays.asList(iconNames).contains(s) ? s : iconNames[0];
    }
    void setIconName(Context c, String s) {
        K.p(c).edit().putString(name + "_icon", s).commit();
        showIcon(c);
    }

    void save(Context c, K.Item o) {
        K.p(c).edit().putString(idKey, o.id).putString(labelKey, o.name).commit();
        showIcon(c);
    }

    /** Shows only the icon with the chosen name. The new one is turned on first, so there is always one to tap. */
    private void showIcon(Context c) {
        String chosen = iconName(c);
        enable(c, c.getPackageName() + "." + name + chosen, true);
        enable(c, shortcutActivity.getName(), true);
        for (String s : iconNames) if (!s.equals(chosen)) enable(c, c.getPackageName() + "." + name + s, false);
    }
    private static void enable(Context c, String component, boolean on) {
        c.getPackageManager().setComponentEnabledSetting(new ComponentName(c, component),
                on ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
    }
}
