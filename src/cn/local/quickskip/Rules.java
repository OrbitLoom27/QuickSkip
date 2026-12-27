package cn.local.quickskip;

import java.util.Locale;
import java.util.regex.Pattern;

final class Rules {
    static final String LUNA = "com.luna.music";
    static final String LUNA_MAIN = "com.luna.biz.main.main.MainActivity";
    static final String LUNA_AD = "com.luna.biz.ad.AdActivity";
    static final String LUNA_CONTAINER = "com.luna.biz.ad.view.container.AdActivity";
    static final String QQ = "com.tencent.qqmusic";
    static final String QQ_START = "com.tencent.qqmusic.activity.AppStarterActivity";
    static final String BOOHEE = "com.boohee.one";
    static final String BOOHEE_SPLASH = "com.boohee.one.app.home.ui.activity.SplashActivity";
    static final String CHAOXING = "com.chaoxing.mobile";
    static final String LEARN_SPLASH = "com.chaoxing.mobile.activity.SplashActivity";
    static final String LEARN_AREA = "com.chaoxing.mobile:id/jump_view";
    static final String LEARN_LABEL = "com.chaoxing.mobile:id/btn_jump";
    static final String LEARN_PAGER = "com.chaoxing.mobile:id/vp_promotion";
    private static final String[] LUNA_IDS = {
            "com.byted.pangle:id/tt_splash_skip_btn", "com.byted.pangle.m:id/tt_splash_skip_btn",
            "com.luna.music:id/tt_splash_skip_btn"};
    private static final String[] BOOHEE_IDS = {"com.boohee.one:id/anythink_myoffer_splash_skip"};
    private static final String[] LEARN_IDS = {LEARN_AREA, LEARN_LABEL};
    private static final String[] NONE = {};
    private static final String SKIP = "(?:跳过(?:广告)?|跳過(?:廣告)?|skip(?:ads?)?)";
    private static final String TIME = "(?:10|[1-9])(?:s|秒)?";
    private static final String COUNT = "(?:" + TIME + "|\\(" + TIME + "\\))";
    private static final Pattern SECONDS = Pattern.compile(COUNT);
    private static final Pattern TIMED = Pattern.compile(
            SKIP + "[|·,，-]?" + COUNT + "|" + COUNT + "[|·,，-]?" + SKIP);
    private static final Pattern SPACE = Pattern.compile("[\\s\\p{Z}]+");
    private static final Pattern UNSAFE = Pattern.compile(
            "login|signin|signup|register|verify|payment|paywall|checkout|purchase|password|consent|tutorial|onboard|permission|install|reward|guide|privacy|setting|skip_video|skip_intro|skip_silence|(?:^|[_.])(?:auth|pay|security)(?:[_.]|activity|$)");
    private static final Pattern AD_ID = Pattern.compile(
            "splash|^ad_dcloud_main_skip$|(?:^|_)(?:skip_?ad|ad_?(?:btn_)?skip)(?:_|$)");
    private static final Pattern INVISIBLE_MARKS = Pattern.compile("[\\u200b-\\u200f\\u2060\\ufeff\\ufffc]");
    private static final Pattern BLOCKED_ACTION = Pattern.compile(
            "vip|subscribe|member|purchase|buy|download|recharge|upgrade|open_app|landing");
    static final int SKIP_WORD = 1, TIMER = 2, CONFIRMED = SKIP_WORD | TIMER;

    // Every visible part of a compact button must agree. Reject unrelated text
    // rather than matching a substring inside a membership or install prompt.
    static int buttonPart(CharSequence raw, boolean allowNumber) {
        String s = INVISIBLE_MARKS.matcher(clean(raw)).replaceAll("");
        if (s.isEmpty() || s.equals("|") || s.equals("·")) return 0;
        int type = label(s);
        if (type == 2) return CONFIRMED;
        if (type == 1) return SKIP_WORD;
        if (!seconds(s)) return -1;
        // On ordinary launchers a bare number may be a tutorial step.
        return allowNumber || s.contains("秒") || s.contains("s") ? TIMER : 0;
    }

    static boolean buttonIdAllowed(String id) {
        String name = id.substring(id.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        return safeId(name) && !BLOCKED_ACTION.matcher(name).find();
    }

    static boolean adId(String id) {
        String name = id.substring(id.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        return AD_ID.matcher(name).find();
    }

    static String clean(CharSequence value) {
        if (value == null) return "";
        if (value.length() > 64) return "?";
        return SPACE.matcher(value).replaceAll("").toLowerCase(Locale.ROOT)
                .replace('（', '(').replace('）', ')').replace('｜', '|').replace('丨', '|');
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

    static boolean musicEntry(String pkg, String screen) {
        return LUNA.equals(pkg) && (LUNA_MAIN.equals(screen) || musicAd(screen));
    }

    static boolean musicAd(String screen) {
        return LUNA_AD.equals(screen) || LUNA_CONTAINER.equals(screen);
    }

    static boolean qqEntry(String pkg, String screen) {
        return QQ.equals(pkg) && QQ_START.equals(screen);
    }

    static boolean safeScreen(String screen) {
        return !UNSAFE.matcher(screen.toLowerCase(Locale.ROOT)).find();
    }

    static String[] skipIds(String pkg, String screen) {
        if (musicEntry(pkg, screen)) return LUNA_IDS;
        if (BOOHEE.equals(pkg) && BOOHEE_SPLASH.equals(screen)) return BOOHEE_IDS;
        if (learnSplash(pkg, screen)) return LEARN_IDS;
        return NONE;
    }

    static boolean learnSplash(String pkg, String screen) {
        return CHAOXING.equals(pkg) && LEARN_SPLASH.equals(screen);
    }

    static boolean knownId(String pkg, String screen, String id) {
        for (String candidate : skipIds(pkg, screen)) if (candidate.equals(id)) return true;
        return false;
    }

    static boolean seconds(String s) {
        return SECONDS.matcher(clean(s)).matches();
    }

    static boolean safeId(String id) {
        return !UNSAFE.matcher(id.substring(id.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT)).find();
    }

    // A label-free control needs an exact app, screen and resource match.
    static boolean knownButton(String pkg, String screen, String id, String text, String desc, boolean expectedCorner) {
        return expectedCorner && knownId(pkg, screen, id)
                && (clean(text).isEmpty() || seconds(text) || label(text) > 0)
                && (clean(desc).isEmpty() || seconds(desc) || label(desc) > 0);
    }

    static boolean adPageLabel(String pkg, String screen, String id, String text, String desc, boolean topRight) {
        if (!topRight || !safeId(id) || !(LUNA.equals(pkg) && musicAd(screen)
                || BOOHEE.equals(pkg) && BOOHEE_SPLASH.equals(screen))) return false;
        // Some versions put the seconds in the accessibility description.
        return label(text) > 0 && (clean(desc).isEmpty() || seconds(desc) || label(desc) > 0)
                || label(desc) > 0 && (clean(text).isEmpty() || seconds(text));
    }

    static boolean accept(String text, String desc, String id, String screen, boolean corner) {
        return accept(text, desc, id, screen, corner, false);
    }

    static boolean accept(String text, String desc, String id, String screen, boolean corner, boolean adjacentTimer) {
        if (!corner) return false;
        int a = label(text), b = label(desc);
        if (a + b == 0 || (a == 0 && !clean(text).isEmpty()) || (b == 0 && !clean(desc).isEmpty())) return false;
        String resource = id.substring(id.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (!safeId(resource) || !safeScreen(screen)) return false;
        return adjacentTimer || Math.max(a, b) == 2 || splash(screen) || adId(resource);
    }

    static boolean corner(int x, int y, int width, int height, int sw, int sh, float density) {
        if (width <= 0 || height <= 0 || x < 0 || y < 0 || x + width > sw || y + height > sh
                || width > Math.min(168 * density, sw * .46f) || height > 72 * density) return false;
        float cx = x + width / 2f, cy = y + height / 2f;
        return (cx <= sw * .28f || cx >= sw * .72f)
                && (cy <= sh * .23f || cy >= sh * .77f);
    }
}
