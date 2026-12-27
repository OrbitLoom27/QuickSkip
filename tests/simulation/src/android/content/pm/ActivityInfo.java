package android.content.pm;

public final class ActivityInfo {
    public String packageName, name, targetActivity;
    public ActivityInfo(String pkg, String activity) { packageName = pkg; name = activity; }
}
