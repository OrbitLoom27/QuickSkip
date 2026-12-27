package android.view.accessibility;

import android.graphics.Rect;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

// Lightweight logical tree. No IPC, Android cache, actual lifecycle or pooling.
public final class AccessibilityNodeInfo {
    public static final int ACTION_CLICK = 16;
    public static final class AccessibilityAction {
        public static final AccessibilityAction ACTION_CLICK = new AccessibilityAction();
    }
    public static final List<AccessibilityNodeInfo> attempts = new ArrayList<>();
    private final int window;
    private final String pkg;
    private final List<AccessibilityNodeInfo> children = new ArrayList<>();
    private final Rect bounds = new Rect();
    private AccessibilityNodeInfo parent;
    public String text, desc, id, className = "android.widget.TextView";
    public boolean attached = true, visible = true, enabled = true, clickable, indexed = true, textIndexed = true;
    public boolean missingClick, supportsLayout, occluded;
    public int layoutRequests;
    public List<String> getAvailableExtraData() {
        return supportsLayout ? Collections.singletonList("android.view.accessibility.extra.DATA_REQUEST_LAYOUT_BASED_ACTIONS_KEY")
                : Collections.emptyList();
    }
    public boolean refreshWithExtraData(String key, android.os.Bundle args) {
        if (android.os.Build.VERSION.SDK_INT < 37 || !getAvailableExtraData().contains(key))
            throw new AssertionError("unsupported layout query");
        layoutRequests++;
        missingClick = false;
        if (occluded) clickable = false;
        return attached;
    }
    public AccessibilityNodeInfo(String pkg, int window, String text, boolean clickable) {
        this.window = window; this.pkg = pkg; this.text = text; this.clickable = clickable;
        box(755, 130, 1030, 244);
    }
    public AccessibilityNodeInfo box(int x, int y, int r, int b) {
        bounds.set(x, y, r, b); return this;
    }
    public AccessibilityNodeInfo add(AccessibilityNodeInfo child) {
        children.add(child); child.parent = this; return this;
    }
    public void detach() {
        attached = false;
        for (AccessibilityNodeInfo child : children) child.detach();
    }
    public boolean refresh() { return attached; }
    public void recycle() {}
    public boolean isClickable() { return clickable; }
    public boolean isEnabled() { return enabled; }
    public boolean isVisibleToUser() { return attached && visible; }
    public boolean isEditable() { return false; }
    public boolean isPassword() { return false; }
    public boolean isCheckable() { return false; }
    public boolean isScrollable() { return false; }
    public int getWindowId() { return window; }
    public CharSequence getPackageName() { return pkg; }
    public CharSequence getClassName() { return className; }
    public CharSequence getText() { return text; }
    public CharSequence getContentDescription() { return desc; }
    public String getViewIdResourceName() { return id; }
    public AccessibilityNodeInfo getParent() { return parent; }
    public int getChildCount() { return children.size(); }
    public AccessibilityNodeInfo getChild(int i) { return children.get(i); }
    public void getBoundsInScreen(Rect out) { out.set(bounds.left, bounds.top, bounds.right, bounds.bottom); }
    public List<AccessibilityAction> getActionList() {
        return clickable && !missingClick ? Collections.singletonList(AccessibilityAction.ACTION_CLICK) : Collections.emptyList();
    }
    public boolean performAction(int action) {
        if (action != ACTION_CLICK) throw new AssertionError("Unexpected action " + action);
        attempts.add(this);
        return attached && visible && enabled && clickable;
    }
    public List<AccessibilityNodeInfo> findAccessibilityNodeInfosByText(String token) {
        return find(token.toLowerCase(Locale.ROOT), false);
    }
    public List<AccessibilityNodeInfo> findAccessibilityNodeInfosByViewId(String token) {
        return find(token, true);
    }
    private List<AccessibilityNodeInfo> find(String token, boolean byId) {
        List<AccessibilityNodeInfo> matches = new ArrayList<>();
        if (!attached) return matches;
        if (byId ? indexed && token.equals(id) : textIndexed && (contains(text, token) || contains(desc, token))) matches.add(this);
        for (AccessibilityNodeInfo child : children) matches.addAll(child.find(token, byId));
        return matches;
    }
    private static boolean contains(String label, String token) {
        return label != null && label.toLowerCase(Locale.ROOT).contains(token);
    }
}
