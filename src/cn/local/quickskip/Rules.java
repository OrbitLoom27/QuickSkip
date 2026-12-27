package cn.local.quickskip;

import java.util.Locale;
import java.util.regex.Pattern;

final class Rules {
    private static final String SKIP = "(?:跳过(?:广告)?|跳過(?:廣告)?|skip(?:ads?)?)";
    private static final String TIME = "(?:10|[1-9])(?:s|秒)?";
    private static final String COUNT = "(?:" + TIME + "|\\(" + TIME + "\\))";
    private static final Pattern TIMED = Pattern.compile(
            SKIP + "[|·-]?" + COUNT + "|" + COUNT + "[|·-]?" + SKIP);
    private static final Pattern SPACE = Pattern.compile("[\\s\\p{Z}]+");
    private static final Pattern UNSAFE = Pattern.compile(
            "login|signin|signup|register|verify|payment|paywall|checkout|purchase|password|consent|tutorial|onboard|permission|install|reward|guide|privacy|(?:^|[_.])(?:auth|pay|security)(?:[_.]|activity|$)");
    private static final Pattern AD_ID = Pattern.compile(
            "splash|(?:^|_)(?:skip_?ad|ad_?(?:btn_)?skip)(?:_|$)");

    static String clean(CharSequence value) {
        if (value == null) return "";
        if (value.length() > 64) return "?";
        return SPACE.matcher(value).replaceAll("").toLowerCase(Locale.ROOT)
                .replace('（', '(').replace('）', ')').replace('｜', '|');
    }

    static int label(String raw) {
        String s = clean(raw);
        if (s.equals("跳过") || s.equals("跳過") || s.equals("skip")) return 1;
        if (s.equals("跳过广告") || s.equals("跳過廣告") || s.equals("skipad")
                || s.equals("skipads") || TIMED.matcher(s).matches()) return 2;
        return 0;
    }

    static boolean splash(String screen) {
        String name = screen.substring(screen.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return name.contains("splash") || name.contains("launchad") || name.contains("startupad");
    }

    static boolean accept(String text, String desc, String id, String screen, boolean corner) {
        if (!corner) return false;
        int a = label(text), b = label(desc);
        if (a + b == 0 || (a == 0 && !clean(text).isEmpty()) || (b == 0 && !clean(desc).isEmpty())) return false;
        String resource = id.substring(id.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (UNSAFE.matcher(resource).find() || UNSAFE.matcher(screen.toLowerCase(Locale.ROOT)).find()) return false;
        return Math.max(a, b) == 2 || splash(screen) || AD_ID.matcher(resource).find();
    }

    static boolean corner(int x, int y, int width, int height, int sw, int sh, float density) {
        if (width <= 0 || height <= 0 || x < 0 || y < 0 || x + width > sw || y + height > sh
                || width > Math.min(168 * density, sw * .46f) || height > 72 * density) return false;
        float cx = x + width / 2f, cy = y + height / 2f;
        return (cx <= sw * .28f || cx >= sw * .72f)
                && (cy <= sh * .23f || cy >= sh * .77f);
    }
}
