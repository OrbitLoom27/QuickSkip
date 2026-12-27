package cn.local.quickskip;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.HashSet;
import java.util.Set;

public final class SkipService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable scan = this::inspect;
    private final Set<String> packages = new HashSet<>(), entries = new HashSet<>();
    private String active, screen, lastPackage;
    private AccessibilityNodeInfo root;
    private int window;
    private long start;

    @Override protected void onServiceConnected() {
        Targets.prefs(this).registerOnSharedPreferenceChangeListener(this);
        configure();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        configure();
    }

    private void configure() {
        stop();
        lastPackage = null;
        packages.clear();
        entries.clear();
        Set<String> selected = Targets.selected(this);
        for (ActivityInfo a : Targets.launchers(this)) {
            if (!selected.contains(a.packageName)) continue;
            packages.add(a.packageName);
            entries.add(a.packageName + "/" + a.name);
            if (a.targetActivity != null) entries.add(a.packageName + "/" + a.targetActivity);
        }
        // Never send an empty package list to Android, as that means all packages.
        packages.add(getPackageName());
        AccessibilityServiceInfo info = getServiceInfo();
        info.packageNames = packages.toArray(new String[0]);
        setServiceInfo(info);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        String pkg = String.valueOf(e.getPackageName());
        if (!packages.contains(pkg)) return;
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (pkg.equals(active)) stop();
            return;
        }
        String name = String.valueOf(e.getClassName());
        boolean demo = pkg.equals(getPackageName()) && name.equals(DemoActivity.class.getName());
        boolean entry = demo || (!pkg.equals(getPackageName())
                && (entries.contains(pkg + "/" + name) || Rules.splash(name)));
        long now = SystemClock.uptimeMillis();
        if (!entry) {
            if (!pkg.equals(active) || e.getWindowId() != window || !name.equals(screen)) stop();
            if (pkg.equals(getPackageName())) lastPackage = null;
            return;
        }
        if (!demo && pkg.equals(lastPackage) && e.getWindowId() == window) return;
        // A splash Activity can replace the launcher Activity. Keep the original deadline.
        if (pkg.equals(lastPackage) && now - start < 10000) {
            if (active == null || now - start >= 5000) return;
        } else {
            start = now;
            lastPackage = pkg;
        }
        stop();
        active = pkg;
        screen = name;
        window = e.getWindowId();
        // Keep only the selected window's handle, never poll whatever app is foreground.
        root = e.getSource();
        if (root == null) root = getRootInActiveWindow();
        if (!sameWindow(root)) { stop(); return; }
        handler.postDelayed(scan, 100);
    }

    private void stop() {
        handler.removeCallbacks(scan);
        if (root != null) { root.recycle(); root = null; }
        active = null;
    }

    private boolean sameWindow(AccessibilityNodeInfo n) {
        return n != null && active != null && n.getWindowId() == window
                && active.equals(String.valueOf(n.getPackageName()));
    }

    private void inspect() {
        long elapsed = SystemClock.uptimeMillis() - start;
        if (active == null || elapsed >= 5000 || !root.refresh() || !sameWindow(root)) { stop(); return; }
        for (String token : new String[]{"跳过", "跳過", "skip"}) {
            java.util.List<AccessibilityNodeInfo> candidates = root.findAccessibilityNodeInfosByText(token);
            try {
                for (AccessibilityNodeInfo node : candidates) {
                    if (tryClick(node)) { stop(); return; }
                }
            } finally {
                for (AccessibilityNodeInfo node : candidates) node.recycle();
            }
        }
        handler.postDelayed(scan, elapsed < 1300 ? 220 : 460);
    }

    private boolean usable(AccessibilityNodeInfo node) {
        if (!sameWindow(node) || !node.isVisibleToUser() || !node.isEnabled()
                || node.isEditable() || node.isPassword() || node.isCheckable() || node.isScrollable()) return false;
        Rect rect = new Rect();
        node.getBoundsInScreen(rect);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return Rules.corner(rect.left, rect.top, rect.width(), rect.height(), dm.widthPixels, dm.heightPixels, dm.density);
    }

    private boolean tryClick(AccessibilityNodeInfo node) {
        if (!node.refresh() || !usable(node)) return false;
        AccessibilityNodeInfo button = node.isClickable() ? node : node.getParent();
        if (button == null) return false;
        try {
            if (button != node && (!button.refresh() || !usable(button) || !button.isClickable()
                    || button.getChildCount() != 1 || !Rules.clean(button.getText()).isEmpty()
                    || !Rules.clean(button.getContentDescription()).isEmpty())) return false;
            String text = Rules.clean(node.getText()), desc = Rules.clean(node.getContentDescription());
            if (!Rules.accept(text, desc, String.valueOf(node.getViewIdResourceName()), screen, true)) return false;
            if (button != node && !Rules.accept(text, desc,
                    String.valueOf(button.getViewIdResourceName()), screen, true)) return false;
            if (!button.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
                    || SystemClock.uptimeMillis() - start >= 5000) return false;
            // One attempt per launch. Never fall back to a tap at screen coordinates.
            button.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            return true;
        } finally {
            if (button != node) button.recycle();
        }
    }

    @Override public void onInterrupt() { stop(); }

    @Override public void onDestroy() {
        stop();
        Targets.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }
}
