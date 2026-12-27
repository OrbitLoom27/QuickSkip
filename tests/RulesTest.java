package cn.local.quickskip;

public final class RulesTest {
    private static int checked;
    private static final String MAIN = "example.app.MainActivity";
    private static final String SPLASH = "example.app.SplashActivity";
    private static final String SKIP = "example.app:id/skip_button";
    private static final String AD = "example.app:id/tt_splash_skip_btn";

    private static void labels(int expected, String... examples) {
        for (String text : examples) {
            int actual = Rules.label(text);
            if (actual != expected) {
                throw new AssertionError("label(" + text + ") expected " + expected + ", got " + actual);
            }
            checked++;
        }
    }

    private static void check(boolean expected, String text, String desc, String id,
                              String screen, boolean corner) {
        boolean actual = Rules.accept(text, desc, id, screen, corner);
        if (actual != expected) {
            throw new AssertionError("accept(" + text + ", " + desc + ", " + id + ", "
                    + screen + ", " + corner + ") expected " + expected + ", got " + actual);
        }
        checked++;
    }

    private static void region(boolean expected, int x, int y, int w, int h) {
        boolean actual = Rules.corner(x, y, w, h, 1080, 2400, 3f);
        if (actual != expected) throw new AssertionError("region at " + x + ", " + y);
        checked++;
    }

    private static void known(boolean expected, String pkg, String screen, String id,
                              String text, String desc, boolean topRight) {
        if (Rules.knownButton(pkg, screen, id, text, desc, topRight) != expected) {
            throw new AssertionError("Unexpected ID rule result " + pkg + "/" + id);
        }
        checked++;
    }

    public static void main(String[] args) {
        labels(1, "跳过", "Skip");
        labels(2, "跳过, 1", "跳 过，4 秒", "3，跳过广告");
        labels(0, "跳过, 登录", "跳过，11秒", "跳过空白", "跳过片头", "跳过, 1, 立即安装");
        check(false, "跳过 3", "", "demo:id/setting_skip_video_switch", MAIN, true);
        check(false, "跳过 3", "", "demo:id/skip_intro", MAIN, true);
        labels(2, "跳过广告", "跳过 5s", "3 秒 | 跳过", "Skip ad",
                "5s 跳过广告", "跳过(4)");
        for (int seconds = 1; seconds <= 10; seconds++) {
            labels(2, "跳过 " + seconds + "s");
        }
        labels(0, "", " ", "广告", "关闭", "5s", "跳过 11s", "跳过 30s", "跳过教程",
                "跳过登录", "跳过验证", "跳过此步骤", "跳过广告并安装", "支付后跳过广告",
                "Skip intro", "Skip payment", "Skip ad and install");

        check(true, "跳过广告", "", "", MAIN, true);
        check(false, "", "Skip in 5s", SKIP, MAIN, true);
        check(false, "跳过", "", "demo:id/ad_skipper", MAIN, true);
        check(false, "跳过广告", "", "demo:id/skip_pay", MAIN, true);
        check(false, "跳过", "", "", "demo.login.SplashActivity", true);
        check(false, "跳过 3s", "", "", "demo.auth.MainActivity", true);
        check(true, "跳过", "", SKIP, SPLASH, true);
        check(true, "Skip", "", AD, MAIN, true);
        check(true, "", "跳过", "example.app:id/skip_ad", MAIN, true);
        check(true, "跳过", "跳过广告", SKIP, MAIN, true);
        check(true, "跳过 5s", "跳过", SKIP, MAIN, true);

        check(false, "跳过", "", SKIP, MAIN, true);
        check(false, "", "Skip", "", MAIN, true);
        check(false, "跳过", "跳过", SKIP, MAIN, true);
        check(false, "", "", AD, SPLASH, true);
        check(false, "跳过教程", "", AD, SPLASH, true);
        check(false, "跳过广告", "", AD, SPLASH, false);
        check(false, "", "3 秒 | 跳过", SKIP, MAIN, false);
        check(false, "Skip", "", AD, SPLASH, false);
        check(false, "跳过广告", "立即安装", AD, SPLASH, true);
        check(false, "确认支付", "跳过 3s", AD, SPLASH, true);
        check(false, "跳过", "支付", AD, SPLASH, true);
        check(false, "安装", "跳过", AD, SPLASH, true);
        check(false, "跳过广告", "", "demo:id/btn_install", SPLASH, true);
        check(false, "跳过广告", "", SKIP, "demo.LoginActivity", true);
        check(false, "跳过 3 秒", "", SKIP, "demo.PaymentActivity", true);
        check(false, "跳过 4 秒", "", SKIP, "demo.RewardVideoActivity", true);
        check(false, "跳过", "", "org.splash.example:id/button", MAIN, true);
        check(true, "跳過廣告", null, "", MAIN, true);
        labels(2, "跳过（4秒）", "跳过｜5s", "SKIP AD", "Skip Ads", "2s | Skip", "跳过\u00a0 3 S");
        labels(0, "跳过 0s", "跳过 1 分钟", "5秒", "广告 5s", "以后再说", "跳过 5s 下载", null);
        region(true, 720, 145, 300, 126);
        region(true, 20, 2050, 270, 130);
        region(false, 360, 1110, 300, 120);
        region(false, 360, 60, 300, 120);
        region(false, 40, 900, 300, 120);
        region(false, 0, 0, 1080, 2400);
        region(false, 0, 0, 0, 0);
        region(false, 10, 20, 220, 300);
        region(false, -20, 0, 100, 100);
        region(false, 860, 100, 240, 120);

        String luna = "com.byted.pangle:id/tt_splash_skip_btn";
        String mint = "com.boohee.one:id/anythink_myoffer_splash_skip";
        known(true, Rules.LUNA, Rules.LUNA_AD, luna, null, null, true);
        known(true, Rules.LUNA, Rules.LUNA_CONTAINER, luna, "", null, true);
        known(false, Rules.QQ, Rules.LUNA_CONTAINER, luna, null, null, true);
        known(false, Rules.LUNA, Rules.LUNA_CONTAINER, luna, "开通SVIP免广告", null, true);
        known(false, Rules.QQ, Rules.QQ_START, luna, null, null, true);
        known(true, Rules.LUNA, Rules.LUNA_MAIN, luna, "3s", null, true);
        known(false, Rules.BOOHEE, Rules.LUNA_AD, luna, null, null, true);
        known(false, Rules.LUNA, Rules.LUNA_AD, luna, "", "立即下载", true);
        known(false, Rules.LUNA, Rules.LUNA_AD, luna, "", null, false);
        known(false, Rules.LUNA, MAIN, luna, "", null, true);
        known(true, Rules.BOOHEE, Rules.BOOHEE_SPLASH, mint, "5s | 跳过", "", true);
        known(true, Rules.BOOHEE, Rules.BOOHEE_SPLASH, mint, "3秒", "", true);
        known(false, Rules.BOOHEE, Rules.BOOHEE_SPLASH, mint, "确认支付", "", true);
        known(false, Rules.BOOHEE, Rules.BOOHEE_SPLASH, mint, null, null, false);
        known(false, Rules.BOOHEE, Rules.BOOHEE_SPLASH, "com.boohee.one:id/tv_ignore", "", "", true);
        known(false, Rules.BOOHEE, Rules.BOOHEE_SPLASH, "com.boohee.one:id/img_close_push", "", "", true);
        labels(2, "5s | 跳过", "跳过丨3秒");
        labels(0, "| 跳过", "跳过安装");
        region(true, 912, 144, 120, 120);
        region(true, 843, 75, 207, 108);
        region(true, 809, 104, 271, 154);
        region(true, 842, 148, 205, 66);
        System.out.println("RulesTest: " + checked + " checks passed");
    }
}
