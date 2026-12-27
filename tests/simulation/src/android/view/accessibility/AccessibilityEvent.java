package android.view.accessibility;

public final class AccessibilityEvent {
    public static final int TYPE_WINDOW_STATE_CHANGED = 32, TYPE_VIEW_CLICKED = 1,
            TYPE_VIEW_SCROLLED = 4096, TYPE_WINDOW_CONTENT_CHANGED = 2048;
    private final String pkg, name;
    private final int window, type;
    private final AccessibilityNodeInfo source;
    public AccessibilityEvent(int type, String pkg, String name, int window, AccessibilityNodeInfo source) {
        this.type = type; this.pkg = pkg; this.name = name; this.window = window; this.source = source;
    }
    public int getEventType() { return type; }
    public int getWindowId() { return window; }
    public CharSequence getPackageName() { return pkg; }
    public CharSequence getClassName() { return name; }
    public AccessibilityNodeInfo getSource() { return source; }
}
