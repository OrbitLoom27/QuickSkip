package cn.local.quickskip;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Targets {
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("local", Context.MODE_PRIVATE);
    }

    static Set<String> selected(Context c) {
        return new HashSet<>(prefs(c).getStringSet("apps", Collections.emptySet()));
    }

    static List<ActivityInfo> launchers(Context c) {
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ActivityInfo> result = new ArrayList<>();
        for (ResolveInfo info : c.getPackageManager().queryIntentActivities(main, 0)) {
            ActivityInfo a = info.activityInfo;
            String p = a.packageName;
            if (p.equals(c.getPackageName()) || p.equals("android") || p.equals("com.android.settings")
                    || p.equals("com.android.systemui") || p.endsWith(".packageinstaller")
                    || p.endsWith(".permissioncontroller") || !a.exported) continue;
            result.add(a);
        }
        return result;
    }
}
