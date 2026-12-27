package cn.local.quickskip;

import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import java.util.*;

final class Targets {
    private static final SharedPreferences prefs = new SharedPreferences();
    static SharedPreferences prefs(SkipService s) { return prefs; }
    static Set<String> selected(SkipService s) {
        return new HashSet<>(Arrays.asList(Harness.TEST, Harness.LUNA, Harness.BOOHEE, Harness.CX, Harness.QQ));
    }
    static List<ActivityInfo> launchers(SkipService s) {
        return Arrays.asList(new ActivityInfo(Harness.TEST, Harness.MAIN),
                new ActivityInfo(Harness.BOOHEE, Harness.B_MAIN),
                new ActivityInfo(Harness.LUNA, Harness.L_MAIN),
                new ActivityInfo(Harness.QQ, Harness.Q_START),
                new ActivityInfo(Harness.CX, Harness.CX_SPLASH),
                new ActivityInfo(Harness.UNKNOWN, Harness.UNKNOWN + ".MainActivity"));
    }
}

final class DemoActivity {}
