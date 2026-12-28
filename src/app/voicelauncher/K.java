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
    static final class Oge { String id, ad; }

    static LauncherApps la(Context c) { return (LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE); }
    static SharedPreferences p(Context c) { return c.getSharedPreferences("a", 0); }
    static String id(Context c) { return p(c).getString("id", null); }

    static boolean anaEkranMi(Context c) {
        try { return (Boolean) LauncherApps.class.getMethod("hasShortcutHostPermission").invoke(la(c)); }
        catch (Exception e) { return false; }
    }

    static List<Oge> listele(Context c) throws Exception {
        try {
            Class<?> q = Class.forName("android.content.pm.LauncherApps$ShortcutQuery");
            Object s = q.getConstructor().newInstance();
            q.getMethod("setPackage", String.class).invoke(s, CLAUDE);
            q.getMethod("setQueryFlags", int.class).invoke(s, 1 | 2 | 8); // dynamic | pinned | manifest
            List<?> l = (List<?>) LauncherApps.class.getMethod("getShortcuts", q, UserHandle.class)
                    .invoke(la(c), s, Process.myUserHandle());
            List<Oge> r = new ArrayList<Oge>();
            if (l != null) for (Object o : l) {
                if (!(Boolean) o.getClass().getMethod("isEnabled").invoke(o)) continue;
                Oge x = new Oge();
                x.id = (String) o.getClass().getMethod("getId").invoke(o);
                Object ad = o.getClass().getMethod("getShortLabel").invoke(o);
                if (ad == null) ad = o.getClass().getMethod("getLongLabel").invoke(o);
                x.ad = ad == null ? x.id : ad.toString();
                r.add(x);
            }
            return r;
        } catch (InvocationTargetException e) { throw ic(e); }
    }

    static void sabitle(Context c, Oge o) throws Exception {
        try {
            LauncherApps.class.getMethod("pinShortcuts", String.class, List.class, UserHandle.class)
                    .invoke(la(c), CLAUDE, Collections.singletonList(o.id), Process.myUserHandle());
        } catch (InvocationTargetException e) { throw ic(e); }
        p(c).edit().putString("id", o.id).putString("ad", o.ad).commit();
    }

    static void baslat(Context c) throws Exception {
        String id = id(c);
        if (id == null) throw new Exception("No shortcut has been chosen yet");
        try {
            LauncherApps.class.getMethod("startShortcut", String.class, String.class, Rect.class, Bundle.class, UserHandle.class)
                    .invoke(la(c), CLAUDE, id, null, null, Process.myUserHandle());
        } catch (InvocationTargetException e) { throw ic(e); }
    }

    private static Exception ic(InvocationTargetException e) {
        Throwable t = e.getCause();
        return t instanceof Exception ? (Exception) t : e;
    }
}
