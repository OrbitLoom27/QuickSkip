package cn.local.quickskip;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SkipService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable scan = this::inspect;
    private final Set<String> packages = new HashSet<>(), entries = new HashSet<>();
    private final Rect viewport = new Rect();
    private String active, screen, lastPackage;
    private int window, remaining;
    private long start, nextWalk, windowSince;
    private boolean expanded, waitForMusicAd, sawCandidate, blocked, learnPairOnly, layoutRequested, qqAd;
    // API 37 constant, inlined so the same source still compiles against SDK 36.
    private static final String LAYOUT_ACTIONS = "android.view.accessibility.extra.DATA_REQUEST_LAYOUT_BASED_ACTIONS_KEY";
    private int scans, walks;
    static boolean connected;
    private static String result = "";
    private static long resultTime;

    static String recentCheck() {
        return SystemClock.uptimeMillis() - resultTime < 120000 ? result : "";
    }

    // Keep one short-lived result in memory. Never record page text or window names.
    private void report(String pkg, String message) {
        String app;
        if (Rules.LUNA.equals(pkg)) app = "汽水音乐";
        else if (Rules.QQ.equals(pkg)) app = "QQ音乐";
        else if (Rules.BOOHEE.equals(pkg)) app = "薄荷健康";
        else if (Rules.CHAOXING.equals(pkg)) app = "学习通";
        else return;
        result = app + " · " + message;
        resultTime = SystemClock.uptimeMillis();
    }

    @Override protected void onServiceConnected() {
        Targets.prefs(this).registerOnSharedPreferenceChangeListener(this);
        configure();
        connected = true;
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        configure();
    }

    private void configure() {
        stop();
        result = "";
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
            if (e.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) waitForMusicAd = false;
            if (pkg.equals(active) && e.getWindowId() == window) {
                if (e.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED
                        && Rules.learnSplash(active, screen)
                        && String.valueOf(e.getClassName()).endsWith(".ViewPager")) {
                    long age = SystemClock.uptimeMillis() - start;
                    if (age < 400) return;
                    if (age < 1200) {
                        AccessibilityNodeInfo source = e.getSource();
                        try {
                            if (sameWindow(source) && Rules.LEARN_PAGER.equals(source.getViewIdResourceName())) {
                                learnPairOnly = true;
                                return;
                            }
                        } finally { if (source != null) source.recycle(); }
                    }
                }
                boolean carousel = Rules.LUNA.equals(active) && Rules.LUNA_MAIN.equals(screen)
                        && e.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED
                        && SystemClock.uptimeMillis() - start < 800
                        && String.valueOf(e.getClassName()).endsWith(".ViewPager");
                if (detailedScan())
                    report(active, "检测遇到点击或滚动，已停止");
                stop();
                // Never resume on the scrolled page. Only its dedicated splash
                // activity may continue, within the original five seconds.
                waitForMusicAd = carousel;
            }
            return;
        }
        String name = String.valueOf(e.getClassName());
        boolean demo = pkg.equals(getPackageName()) && name.equals(DemoActivity.class.getName());
        boolean entry = demo || (!pkg.equals(getPackageName())
                && (entries.contains(pkg + "/" + name) || Rules.splash(name) || Rules.musicEntry(pkg, name)));
        if (Rules.QQ.equals(pkg)) entry = Rules.qqEntry(pkg, name);
        long now = SystemClock.uptimeMillis();
        if (!entry) {
            if (!pkg.equals(lastPackage)) report(pkg, "收到窗口事件，未识别到启动页");
            if (!pkg.equals(active) || e.getWindowId() != window
                    || !(name.startsWith("android.widget.") || name.startsWith("android.view."))) stop();
            if (pkg.equals(getPackageName())) lastPackage = null;
            return;
        }
        if (!demo && pkg.equals(lastPackage) && e.getWindowId() == window && name.equals(screen)) return;
        // The container is not a launcher. Only follow it during an existing startup.
        if (Rules.LUNA.equals(pkg) && Rules.LUNA_CONTAINER.equals(name)
                && (!pkg.equals(lastPackage) || now - start >= 5000)) return;
        // A splash Activity can replace the launcher Activity. Keep the original deadline.
        if (pkg.equals(lastPackage) && now - start < 10000) {
            boolean followAd = waitForMusicAd && Rules.LUNA.equals(pkg) && Rules.musicAd(name);
            if ((active == null && !followAd) || now - start >= 5000) return;
        } else {
            start = now;
            lastPackage = pkg;
        }
        stop();
        active = pkg;
        screen = name;
        window = e.getWindowId();
        windowSince = now;
        nextWalk = now;
        scans = walks = 0;
        sawCandidate = blocked = learnPairOnly = layoutRequested = false;
        report(pkg, "已识别启动页，未读到界面控件");
        handler.postDelayed(scan, 100);
    }

    private void stop() {
        handler.removeCallbacks(scan);
        includeLayoutViews(false);
        waitForMusicAd = false;
        active = null;
    }

    // Temporary extra layout nodes for a known startup window after a failed scan.
    private void includeLayoutViews(boolean enable) {
        if (expanded == enable) return;
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        int flag = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS;
        info.flags = enable ? info.flags | flag : info.flags & ~flag;
        info.packageNames = packages.toArray(new String[0]);
        setServiceInfo(info);
        expanded = enable;
    }

    private boolean sameWindow(AccessibilityNodeInfo n) {
        return n != null && active != null && n.getWindowId() == window
                && active.equals(String.valueOf(n.getPackageName()));
    }

    private boolean detailedScan() {
        return Rules.LUNA.equals(active) || Rules.learnSplash(active, screen) || Rules.qqEntry(active, screen);
    }

    private void inspect() {
        long elapsed = SystemClock.uptimeMillis() - start;
        if (active == null || elapsed >= 5000) { stop(); return; }
        // The event source may be a subtree. The root can also change during loading.
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root != null) {
            try {
                if (!sameWindow(root)) {
                    if (SystemClock.uptimeMillis() - windowSince < 550) {
                        handler.postDelayed(scan, 140);
                        return;
                    }
                    // Window changes can precede their Activity event. Don't inspect this other
                    // window; allow the matching startup event to continue the same deadline.
                    includeLayoutViews(false);
                    if (!active.equals(String.valueOf(root.getPackageName()))) stop();
                    return;
                }
                if (root.refresh() && sameWindow(root)) {
                    // In-screen node coordinates may include the navigation bar inset.
                    root.getBoundsInScreen(viewport);
                    DisplayMetrics dm = getResources().getDisplayMetrics();
                    if (viewport.width() < dm.widthPixels * .8f || viewport.height() < dm.heightPixels * .75f
                            || viewport.width() > dm.widthPixels * 1.25f || viewport.height() > dm.heightPixels * 1.25f)
                        viewport.set(0, 0, dm.widthPixels, dm.heightPixels);
                    if (search(root)) { stop(); return; }
                    if (detailedScan()) {
                        scans++;
                        String page = Rules.musicAd(screen) ? "广告页" : "启动页";
                        String reason = blocked ? "按钮区域不明确或含其他操作，未点击" :
                                sawCandidate ? "找到疑似按钮，未确认安全点击区域" : "未读到跳过文字或控件标识";
                        report(active, page + "检查 " + scans + " 次，" + reason);
                        if (!expanded) {
                            includeLayoutViews(true);
                            if (expanded && Build.VERSION.SDK_INT >= 33) clearCachedSubtree(root);
                            nextWalk = SystemClock.uptimeMillis();
                        }
                    } else report(active, "未找到符合条件的跳过按钮");
                }
            } finally {
                root.recycle();
            }
        }
        handler.postDelayed(scan, elapsed < 1300 ? 220 : 460);
    }

    private boolean search(AccessibilityNodeInfo root) {
        if (!Rules.safeScreen(screen)) return false;
        // Plain QQ Music "skip" requires a separate, visible ad marker in this same scan.
        qqAd = false;
        long before = SystemClock.uptimeMillis();
        if (Rules.qqEntry(active, screen) && before >= nextWalk) {
            remaining = 64;
            qqAd = walk(root, 0, before + 30, true);
        }
        for (String token : new String[]{"跳过", "跳過", "skip"}) {
            if (clickFirst(root.findAccessibilityNodeInfosByText(token))) return true;
        }
        String[] ids = Rules.skipIds(active, screen);
        for (String id : ids) {
            if (clickFirst(root.findAccessibilityNodeInfosByViewId(id))) return true;
        }
        // Some ad SDKs expose a view ID but don't index it for direct lookup.
        long now = SystemClock.uptimeMillis();
        if (now < nextWalk) return false;
        nextWalk = now + 850;
        boolean targeted = ids.length != 0 || detailedScan();
        remaining = targeted ? 96 : 64;
        walks++;
        return walk(root, 0, now + (targeted ? 60 : 30), false);
    }

    private boolean clickFirst(List<AccessibilityNodeInfo> nodes) {
        try {
            for (AccessibilityNodeInfo node : nodes) if (tryClick(node)) return true;
            return false;
        } finally {
            for (AccessibilityNodeInfo node : nodes) node.recycle();
        }
    }

    private boolean qqMarker(AccessibilityNodeInfo node) {
        if (!node.isVisibleToUser() || node.isEditable() || node.isPassword()) return false;
        String text = Rules.clean(node.getText()), desc = Rules.clean(node.getContentDescription());
        Rect r = new Rect();
        node.getBoundsInScreen(r);
        if (r.width() <= 0 || r.height() <= 0 || r.right > viewport.right || r.bottom > viewport.bottom
                || r.left < viewport.left + viewport.width() * .55f || r.top < viewport.top) return false;
        if (r.bottom <= viewport.top + viewport.height() * .23f)
            return text.equals("互动广告") || desc.equals("互动广告") || text.equals("广告") || desc.equals("广告");
        return r.top >= viewport.top + viewport.height() * .77f && (text.equals("运营推广") || desc.equals("运营推广"));
    }

    private boolean walk(AccessibilityNodeInfo node, int depth, long until, boolean markerOnly) {
        if (depth >= 18 || !sameWindow(node)) return false;
        if (markerOnly && qqMarker(node)) return true;
        boolean candidate = !markerOnly && Rules.knownId(active, screen, node.getViewIdResourceName());
        if (!markerOnly && !candidate && usable(node) && (!detailedScan() || expectedCorner(node))) {
            // An embedded view may not be returned by the platform's text search.
            int text = Rules.buttonPart(node.getText(), false), desc = Rules.buttonPart(node.getContentDescription(), false);
            candidate = text == Rules.SKIP_WORD || text == Rules.CONFIRMED
                    || desc == Rules.SKIP_WORD || desc == Rules.CONFIRMED;
        }
        if (candidate && tryClick(node)) return true;
        // Avoid exhausting the same 96-node budget on a large feed in every pass.
        boolean forward = walks % 2 == 0;
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            if (--remaining < 0 || SystemClock.uptimeMillis() >= until) return false;
            AccessibilityNodeInfo child = node.getChild(forward ? i : count - 1 - i);
            if (child == null) continue;
            try {
                if (walk(child, depth + 1, until, markerOnly)) return true;
            } finally { child.recycle(); }
        }
        return false;
    }

    private boolean usable(AccessibilityNodeInfo node) {
        if (!sameWindow(node) || !node.isVisibleToUser() || !node.isEnabled()
                || node.isEditable() || node.isPassword() || node.isCheckable() || node.isScrollable()) return false;
        Rect rect = new Rect();
        node.getBoundsInScreen(rect);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return Rules.corner(rect.left - viewport.left, rect.top - viewport.top, rect.width(), rect.height(),
                viewport.width(), viewport.height(), dm.density);
    }

    private boolean expectedCorner(AccessibilityNodeInfo node) {
        Rect r = new Rect();
        node.getBoundsInScreen(r);
        float x = (r.left + r.right) / 2f - viewport.left;
        float y = (r.top + r.bottom) / 2f - viewport.top;
        return x >= viewport.width() * .72f && (Rules.learnSplash(active, screen)
                ? y >= viewport.height() * .77f : y <= viewport.height() * .23f);
    }

    private boolean splitCountdown(AccessibilityNodeInfo parent, AccessibilityNodeInfo label) {
        if (parent.getChildCount() != 2 || !(Rules.LUNA.equals(active) || Rules.BOOHEE.equals(active)
                || Rules.learnSplash(active, screen))) return false;
        boolean foundLabel = false, foundTime = false;
        for (int i = 0; i < 2; i++) {
            AccessibilityNodeInfo child = parent.getChild(i);
            if (child == null) return false;
            try {
                if (child.equals(label)) { foundLabel = true; continue; }
                if (!usable(child) || child.isClickable() || child.getChildCount() != 0
                        || !Rules.safeId(String.valueOf(child.getViewIdResourceName()))) return false;
                String desc = Rules.clean(child.getContentDescription());
                foundTime = Rules.seconds(Rules.clean(child.getText())) && (desc.isEmpty() || Rules.seconds(desc));
            } finally { child.recycle(); }
        }
        return foundLabel && foundTime;
    }

    private boolean tryClick(AccessibilityNodeInfo node) {
        sawCandidate = true;
        if (!node.refresh() || !usable(node)) return false;
        boolean dedicated = detailedScan();
        if (dedicated && expectedCorner(node)) return tryCornerButton(node, 0);
        if (!dedicated && !Rules.BOOHEE.equals(active)) return tryCornerButton(node, 0);
        if (learnPairOnly || Rules.QQ.equals(active)) return false;
        // Validate the leaf and its clickable parent together, even when only the
        // parent's accessibility description was returned by the text search.
        if (node.getChildCount() != 0) {
            if (!node.isClickable() || node.getChildCount() != 1) return false;
            AccessibilityNodeInfo child = node.getChild(0);
            if (child == null) return false;
            try {
                return child.getChildCount() == 0 && !child.isClickable() && tryLeaf(child);
            } finally { child.recycle(); }
        }
        return tryLeaf(node);
    }

    private boolean learnPair(AccessibilityNodeInfo button) {
        if (!Rules.LEARN_AREA.equals(button.getViewIdResourceName()) || button.getChildCount() != 1) return false;
        AccessibilityNodeInfo child = button.getChild(0);
        if (child == null) return false;
        try {
            return Rules.LEARN_LABEL.equals(child.getViewIdResourceName()) && usable(child)
                    && expectedCorner(child) && !child.isClickable() && child.getChildCount() == 0;
        } finally { child.recycle(); }
    }

    private boolean tryCornerButton(AccessibilityNodeInfo node, int level) {
        // Ask only once for an ambiguous action, never for every scanned node.
        if (Build.VERSION.SDK_INT >= 37 && !layoutRequested
                && node.isClickable() != node.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
                && node.getAvailableExtraData().contains(LAYOUT_ACTIONS)) {
            layoutRequested = true;
            if (!node.refreshWithExtraData(LAYOUT_ACTIONS, new Bundle())
                    || !usable(node) || (detailedScan() && !expectedCorner(node))) return false;
        }
        if (node.isClickable()) {
            if (learnPairOnly && !learnPair(node)) return false;
            Rect target = new Rect();
            node.getBoundsInScreen(target);
            int evidence = buttonContents(node, 0, target);
            if (evidence < 0) { blocked = true; return false; }
            if (evidence == Rules.CONFIRMED) return click(node);
            if (evidence == Rules.SKIP_WORD) {
                boolean ad = Rules.QQ.equals(active) ? qqAd : Rules.splash(screen)
                        || (Rules.LUNA.equals(active) && Rules.musicAd(screen))
                        || Rules.adId(String.valueOf(node.getViewIdResourceName()));
                if (ad) return click(node);
            }
            return false;
        }
        if (level >= 2) return false;
        AccessibilityNodeInfo parent = node.getParent();
        if (parent == null) return false;
        try {
            return parent.refresh() && usable(parent) && (!detailedScan() || expectedCorner(parent))
                    && tryCornerButton(parent, level + 1);
        } finally { parent.recycle(); }
    }

    // Only the small clickable subtree is eligible. Do not click a row that
    // combines a membership offer and the skip label, even if its ID looks right.
    private int buttonContents(AccessibilityNodeInfo node, int depth, Rect target) {
        if (depth > 2 || node.getChildCount() > 3 || (depth > 0 && node.isClickable())
                || !usable(node)) return -1;
        if (depth > 0) {
            Rect child = new Rect();
            node.getBoundsInScreen(child);
            int x = (child.left + child.right) / 2, y = (child.top + child.bottom) / 2;
            if (x < target.left || x >= target.right || y < target.top || y >= target.bottom) return -1;
        }
        String id = String.valueOf(node.getViewIdResourceName());
        if (!Rules.buttonIdAllowed(id)) return -1;
        boolean allowNumber = detailedScan() || Rules.splash(screen) || Rules.adId(id);
        int parts = Rules.buttonPart(node.getText(), allowNumber)
                | Rules.buttonPart(node.getContentDescription(), allowNumber);
        if (parts < 0) return -1;
        if (depth == 0 && Rules.knownId(active, screen, id)
                && (Rules.LUNA.equals(active) || node.getChildCount() == 0 || learnPair(node)))
            parts |= Rules.CONFIRMED;
        if (parts == Rules.SKIP_WORD && !Rules.QQ.equals(active) && Rules.adId(id)) parts = Rules.CONFIRMED;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child == null) return -1;
            try { parts |= buttonContents(child, depth + 1, target); }
            finally { child.recycle(); }
            if (parts < 0) return -1;
        }
        return parts;
    }

    private boolean tryLeaf(AccessibilityNodeInfo node) {
        if (!usable(node) || node.getChildCount() != 0) return false;
        AccessibilityNodeInfo button = node.isClickable() ? node : node.getParent();
        if (button == null) return false;
        try {
            String id = String.valueOf(node.getViewIdResourceName());
            String text = Rules.clean(node.getText()), desc = Rules.clean(node.getContentDescription());
            boolean right = expectedCorner(node);
            boolean known = Rules.knownButton(active, screen, id, text, desc, right);
            boolean accepted = Rules.accept(text, desc, id, screen, true)
                    || Rules.adPageLabel(active, screen, id, text, desc, right);
            if (button != node) {
                if (!button.refresh() || !usable(button) || !button.isClickable()) return false;
                String parentId = String.valueOf(button.getViewIdResourceName());
                String title = Rules.clean(button.getText()), hint = Rules.clean(button.getContentDescription());
                if (!Rules.safeId(parentId) || !Rules.safeId(id)
                        || (!title.isEmpty() && Rules.label(title) == 0)
                        || (!hint.isEmpty() && Rules.label(hint) == 0)) return false;
                boolean split = splitCountdown(button, node);
                if (button.getChildCount() != 1 && !split) return false;
                if (known && !accepted) {
                    boolean paired = (Rules.BOOHEE.equals(active) && parentId.equals(id + "_area"))
                            || (Rules.learnSplash(active, screen) && Rules.LEARN_LABEL.equals(id)
                            && Rules.LEARN_AREA.equals(parentId));
                    if (!paired || !expectedCorner(button) || split) return false;
                }
                accepted |= Rules.accept(text, desc, parentId, screen, true, split);
            }
            if (!known && !accepted) return false;
            return click(button);
        } finally {
            if (button != node) button.recycle();
        }
    }

    private boolean click(AccessibilityNodeInfo button) {
        if (!button.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
                || SystemClock.uptimeMillis() - start >= 5000) return false;
        boolean sent = button.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        report(active, sent ? "已发送点击请求，请以实际画面为准" : "控件未接受点击请求");
        return true;
    }

    @Override public void onInterrupt() { stop(); }

    @Override public void onDestroy() {
        connected = false;
        result = "";
        stop();
        Targets.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }
}
