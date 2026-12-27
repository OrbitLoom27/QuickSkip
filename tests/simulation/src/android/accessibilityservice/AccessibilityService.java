package android.accessibilityservice;

import android.content.res.Resources;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public abstract class AccessibilityService {
    private AccessibilityServiceInfo info = new AccessibilityServiceInfo();
    private final Resources resources = new Resources();
    public AccessibilityNodeInfo foreground;
    public int invalidations;
    public boolean clearCachedSubtree(AccessibilityNodeInfo node) {
        if (android.os.Build.VERSION.SDK_INT < 33 || node != foreground) throw new AssertionError("wrong cache target");
        invalidations++;
        return true;
    }
    public Resources getResources() { return resources; }
    public String getPackageName() { return "cn.local.quickskip"; }
    public AccessibilityServiceInfo getServiceInfo() { return info; }
    public void setServiceInfo(AccessibilityServiceInfo value) { info = value; }
    public AccessibilityNodeInfo getRootInActiveWindow() { return foreground; }
    protected void onServiceConnected() {}
    public abstract void onAccessibilityEvent(AccessibilityEvent e);
    public abstract void onInterrupt();
    public void onDestroy() {}
}
