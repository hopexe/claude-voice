package app.voicelauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.LauncherApps;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Process;
import android.os.UserHandle;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shortcut API (Android 7.1+). The build jar is API 23, so this public API is called through reflection. */
final class K {
    static final String CLAUDE = "com.anthropic.claude";
    static final String NAME = "ad"; // Preference key kept from 1.1 so an existing setup carries over.
    static final class Item { String id, name; }

    static LauncherApps la(Context c) { return (LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE); }
    static SharedPreferences p(Context c) { return c.getSharedPreferences("a", 0); }
    static String id(Context c) { return p(c).getString("id", null); }

    static boolean isHomeApp(Context c) {
        try { return (Boolean) LauncherApps.class.getMethod("hasShortcutHostPermission").invoke(la(c)); }
        catch (Exception e) { return false; }
    }

    static List<Item> list(Context c) throws Exception {
        try {
            Class<?> q = Class.forName("android.content.pm.LauncherApps$ShortcutQuery");
            Object s = q.getConstructor().newInstance();
            q.getMethod("setPackage", String.class).invoke(s, CLAUDE);
            q.getMethod("setQueryFlags", int.class).invoke(s, 1 | 2 | 8); // dynamic | pinned | manifest
            List<?> l = (List<?>) LauncherApps.class.getMethod("getShortcuts", q, UserHandle.class)
                    .invoke(la(c), s, Process.myUserHandle());
            List<Item> r = new ArrayList<Item>();
            if (l != null) for (Object o : l) {
                if (!(Boolean) o.getClass().getMethod("isEnabled").invoke(o)) continue;
                Item x = new Item();
                x.id = (String) o.getClass().getMethod("getId").invoke(o);
                Object label = o.getClass().getMethod("getShortLabel").invoke(o);
                if (label == null) label = o.getClass().getMethod("getLongLabel").invoke(o);
                x.name = label == null ? x.id : label.toString();
                r.add(x);
            }
            return r;
        } catch (InvocationTargetException e) { throw cause(e); }
    }

    static void pin(Context c, Item o) throws Exception {
        try {
            LauncherApps.class.getMethod("pinShortcuts", String.class, List.class, UserHandle.class)
                    .invoke(la(c), CLAUDE, Collections.singletonList(o.id), Process.myUserHandle());
        } catch (InvocationTargetException e) { throw cause(e); }
        p(c).edit().putString("id", o.id).putString(NAME, o.name).commit();
    }

    static void start(Context c) throws Exception {
        String id = id(c);
        if (id == null) throw new Exception(c.getString(R.string.not_chosen));
        try {
            LauncherApps.class.getMethod("startShortcut", String.class, String.class, Rect.class, Bundle.class, UserHandle.class)
                    .invoke(la(c), CLAUDE, id, null, null, Process.myUserHandle());
        } catch (InvocationTargetException e) { throw cause(e); }
    }

    private static Exception cause(InvocationTargetException e) {
        Throwable t = e.getCause();
        return t instanceof Exception ? (Exception) t : e;
    }
}
