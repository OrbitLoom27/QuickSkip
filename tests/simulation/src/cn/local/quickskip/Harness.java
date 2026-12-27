package cn.local.quickskip;

import android.os.Handler;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import static android.view.accessibility.AccessibilityEvent.*;
import static android.view.accessibility.AccessibilityNodeInfo.attempts;
import java.util.Arrays;
import java.util.function.Consumer;

// The package/Activity names and UI trees are inputs, not observations on a device.
public final class Harness {
    static final String TEST = "cn.local.skipfixture", MAIN = TEST + ".MainActivity",
            LUNA = "com.luna.music", L_MAIN = "com.luna.biz.main.main.MainActivity",
            L_AD = "com.luna.biz.ad.AdActivity",
            L_CONTAINER = "com.luna.biz.ad.view.container.AdActivity",
            BOOHEE = "com.boohee.one", B_MAIN = BOOHEE + ".MainActivity",
            B_SPLASH = "com.boohee.one.app.home.ui.activity.SplashActivity",
            L_ID = "com.byted.pangle:id/tt_splash_skip_btn",
            CX = "com.chaoxing.mobile", CX_SPLASH = CX + ".activity.SplashActivity",
            QQ = "com.tencent.qqmusic", Q_START = QQ + ".activity.AppStarterActivity",
            UNKNOWN = "not.selected";
    private final SkipService service = new SkipService();
    private static int passed, failed;
    private AccessibilityNodeInfo expected;
    private Harness() {
        Handler.reset();
        attempts.clear();
        service.onServiceConnected();
    }
    private static AccessibilityNodeInfo node(String pkg, int window, String text, boolean clickable) {
        return new AccessibilityNodeInfo(pkg, window, text, clickable);
    }
    private static AccessibilityNodeInfo root(String pkg, int window) {
        AccessibilityNodeInfo page = node(pkg, window, null, false).box(0, 0, 1080, 2400);
        page.className = "android.widget.FrameLayout";
        return page;
    }
    private void event(int type, String pkg, String screen, int window, AccessibilityNodeInfo source) {
        if (!Arrays.asList(service.getServiceInfo().packageNames).contains(pkg)) return;
        service.onAccessibilityEvent(new AccessibilityEvent(type, pkg, screen, window, source));
    }
    private void switchRoot(AccessibilityNodeInfo next) {
        if (service.foreground != null && next != service.foreground) service.foreground.detach();
        service.foreground = next;
    }
    private void open(String pkg, String screen, int window, AccessibilityNodeInfo page) {
        switchRoot(page);
        event(TYPE_WINDOW_STATE_CHANGED, pkg, screen, window, page);
    }
    private void ordinary(String text, boolean expect) {
        AccessibilityNodeInfo target = node(TEST, 1, text, true);
        if (expect) expected = target;
        open(TEST, MAIN, 1, root(TEST, 1).add(target));
    }
    private void luna(String text, boolean expect) {
        open(LUNA, L_MAIN, 1, root(LUNA, 1));
        Handler.advance(380);
        AccessibilityNodeInfo target = node(LUNA, 2, text, true);
        target.id = L_ID;
        if (expect) expected = target;
        open(LUNA, L_AD, 2, root(LUNA, 2).add(target));
    }
    private void lunaMain(String id, boolean expect, Consumer<AccessibilityNodeInfo> edit) {
        AccessibilityNodeInfo target = node(LUNA, 1, null, true);
        target.id = id;
        edit.accept(target);
        if (expect) expected = target;
        open(LUNA, L_MAIN, 1, root(LUNA, 1).add(target));
    }
    // Synthetic variants, not recordings from a particular phone.
    private static AccessibilityNodeInfo lunaGroup(boolean nested, String sibling) {
        AccessibilityNodeInfo outer = node(LUNA, 2, null, true).box(756, 130, 1032, 253);
        outer.className = "android.widget.FrameLayout";
        AccessibilityNodeInfo row = outer;
        if (nested) {
            row = node(LUNA, 2, null, false).box(768, 142, 1020, 241);
            row.className = "android.widget.LinearLayout";
            outer.add(row);
        }
        row.add(node(LUNA, 2, "跳过", false).box(774, 145, 896, 238));
        row.add(node(LUNA, 2, sibling, false).box(902, 145, 1014, 238));
        return outer;
    }
    private void lunaPage(AccessibilityNodeInfo button, boolean expect) {
        if (expect) expected = button;
        open(LUNA, L_AD, 2, root(LUNA, 2).add(button));
    }
    private void lunaTransition(int eventType, boolean expect) {
        AccessibilityNodeInfo carousel = node(LUNA, 1, null, false).box(0, 0, 1080, 1250);
        carousel.className = "androidx.viewpager.widget.ViewPager";
        open(LUNA, L_MAIN, 1, root(LUNA, 1).add(carousel));
        Handler.advance(160);
        event(eventType, LUNA, carousel.className, 1, carousel);
        Handler.advance(260);
        lunaPage(node(LUNA, 2, "跳过广告", true), expect);
    }
    private void boohee(String text, boolean expect) {
        AccessibilityNodeInfo area = node(BOOHEE, 1, null, true);
        area.className = "android.widget.FrameLayout";
        area.id = BOOHEE + ":id/anythink_myoffer_splash_skip_area";
        AccessibilityNodeInfo label = node(BOOHEE, 1, text, false).box(774, 148, 1010, 223);
        label.id = BOOHEE + ":id/anythink_myoffer_splash_skip";
        area.add(label);
        if (expect) expected = area;
        open(BOOHEE, B_SPLASH, 1, root(BOOHEE, 1).add(area));
    }
    private AccessibilityNodeInfo cxPage(String pkg) {
        // Model an app display height that excludes the navigation bar, while
        // accessibility coordinates use the historical 1080 x 2408 root.
        service.getResources().getDisplayMetrics().heightPixels = 2276;
        return root(pkg, 1).box(0, 0, 1080, 2408);
    }
    private AccessibilityNodeInfo cxArea(String pkg, String text, boolean expect) {
        AccessibilityNodeInfo area = node(pkg, 1, null, true).box(816, 2228, 1032, 2360);
        area.className = "android.widget.RelativeLayout";
        area.id = CX + ":id/jump_view";
        AccessibilityNodeInfo label = node(pkg, 1, text, false).box(840, 2252, 1008, 2336);
        label.id = CX + ":id/btn_jump";
        area.add(label);
        if (expect) expected = area;
        return area;
    }
    private void cxScroll(String className, boolean expect) {
        AccessibilityNodeInfo page = cxPage(CX);
        AccessibilityNodeInfo scroller = node(CX, 1, null, false).box(0, 0, 1080, 2408);
        scroller.className = className;
        open(CX, CX_SPLASH, 1, page.add(scroller));
        Handler.advance(100);
        event(TYPE_VIEW_SCROLLED, CX, className, 1, scroller);
        // The button arrives after the scroll event, not before it.
        page.add(cxArea(CX, "跳过3s", expect));
    }
    private void split(String sibling, boolean expect) {
        AccessibilityNodeInfo parent = node(BOOHEE, 1, null, true);
        parent.className = "android.widget.FrameLayout";
        parent.add(node(BOOHEE, 1, "跳过", false).box(760, 140, 900, 230))
                .add(node(BOOHEE, 1, sibling, false).box(905, 140, 1020, 230));
        if (expect) expected = parent;
        open(BOOHEE, B_MAIN, 1, root(BOOHEE, 1).add(parent));
    }
    private void delayed(int stopType) {
        AccessibilityNodeInfo page = root(TEST, 1);
        open(TEST, MAIN, 1, page);
        Handler.advance(600);
        event(stopType, TEST, "android.widget.ListView", 1, page);
        AccessibilityNodeInfo button = node(TEST, 1, "跳过 5s", true);
        if (stopType == TYPE_WINDOW_STATE_CHANGED) expected = button;
        page.add(button);
    }
    private static void check(String name, Consumer<Harness> scenario) {
        Harness h = new Harness();
        try {
            scenario.accept(h);
            Handler.advance(8000);
            if ((h.service.getServiceInfo().flags & 2) != 0) throw new AssertionError("layout flag left enabled");
            if (h.expected == null ? !attempts.isEmpty() :
                    attempts.size() != 1 || attempts.get(0) != h.expected)
                throw new AssertionError("expected " + (h.expected == null ? "no click" : "one click on specified node")
                        + ", got " + attempts.size());
            passed++;
            System.out.println("PASS " + name);
        } catch (AssertionError e) {
            failed++;
            System.out.println("FAIL " + name + " " + e.getMessage());
        } finally { h.service.onDestroy(); }
    }
    public static void main(String[] args) {
        check("standard countdown", h -> h.ordinary("跳过 5s", true));
        // Synthetic launcher trees based on public layouts, not device tests.
        check("Generic Taobao separate countdown", h -> {
            h.expected = node(TEST, 1, null, true).box(783, 121, 989, 184);
            h.expected.id = TEST + ":id/close";
            h.expected.add(node(TEST, 1, "跳过广告", false).box(794, 128, 944, 177))
                    .add(node(TEST, 1, "3", false).box(947, 128, 981, 177));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic Amap timer before skip without IDs", h -> {
            h.expected = node(TEST, 1, null, true)
                    .add(node(TEST, 1, "2", false).box(766, 146, 804, 225))
                    .add(node(TEST, 1, "跳过广告", false).box(812, 146, 1020, 225));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic SF Express nested comma description", h -> {
            h.expected = node(TEST, 1, null, true);
            h.expected.id = "AdViewSkipBtn";
            h.expected.desc = "跳过, 1";
            h.expected.add(node(TEST, 1, null, false)
                    .add(node(TEST, 1, "跳过", false).box(780, 148, 900, 225))
                    .add(node(TEST, 1, "1", false).box(915, 148, 985, 225)));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic Bilibili bottom right countdown", h -> {
            h.expected = node(TEST, 1, "跳过 3", true).box(798, 2143, 1044, 2274);
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic NetEase unindexed countdown", h -> {
            h.expected = node(TEST, 1, "跳过 5", true).box(844, 138, 1036, 243);
            h.expected.textIndexed = false;
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic spaced label and fullwidth comma", h -> h.ordinary("跳 过，4 秒", true));
        check("Generic Xianyu nonclickable row on large ad", h -> {
            AccessibilityNodeInfo ad = node(TEST, 1, null, true).box(0, 0, 1080, 2400);
            ad.add(node(TEST, 1, null, false)
                    .add(node(TEST, 1, "跳过", false).box(780, 148, 900, 225))
                    .add(node(TEST, 1, "4", false).box(915, 148, 985, 225)));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(ad));
        });
        check("Generic shared promotion target", h -> {
            AccessibilityNodeInfo row = node(TEST, 1, null, true)
                    .add(node(TEST, 1, "跳过广告", false).box(766, 146, 905, 225))
                    .add(node(TEST, 1, "立即领取", false).box(910, 146, 1020, 225));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(row));
        });
        for (String id : new String[]{"payment_confirm", "setting_skip_video_switch", "tutorial_next"}) {
            check("Generic reject conflicting ID " + id, h -> {
                AccessibilityNodeInfo button = node(TEST, 1, "跳过 3", true);
                button.id = TEST + ":id/" + id;
                h.open(TEST, MAIN, 1, root(TEST, 1).add(button));
            });
        }
        check("Generic podcast silence setting", h -> h.ordinary("跳过空白", false));
        check("Generic bare spaced skip without ad evidence", h -> h.ordinary("跳 过", false));
        check("Generic ad-specific parent of plain skip", h -> {
            h.expected = node(TEST, 1, null, true).add(node(TEST, 1, "跳过", false));
            h.expected.id = TEST + ":id/skip_ad";
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic package name alone is not a VIP action", h -> {
            h.expected = node(TEST, 1, "跳过广告", true);
            h.expected.id = "com.vipshop.example:id/splash_skip";
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic membership ID still blocked", h -> {
            AccessibilityNodeInfo target = node(TEST, 1, "跳过广告", true);
            target.id = TEST + ":id/open_svip";
            h.open(TEST, MAIN, 1, root(TEST, 1).add(target));
        });
        check("Generic bare step number does not turn skip into an ad", h -> {
            AccessibilityNodeInfo row = node(TEST, 1, null, true).add(node(TEST, 1, "跳过", false))
                    .add(node(TEST, 1, "4", false).box(920, 146, 1000, 228));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(row));
        });
        check("Generic spaced ad skip with exact resource id", h -> {
            h.expected = node(TEST, 1, "跳 过", true);
            h.expected.id = TEST + ":id/ad_dcloud_main_skip";
            h.expected.textIndexed = false;
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Generic unrelated counter elsewhere on screen", h -> {
            AccessibilityNodeInfo row = node(TEST, 1, null, true).add(node(TEST, 1, "跳过", false))
                    .add(node(TEST, 1, "4s", false).box(40, 180, 140, 234));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(row));
        });
        check("compact parent", h -> {
            h.expected = node(TEST, 1, null, true).add(node(TEST, 1, "跳过广告", false));
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("English descriptor", h -> {
            h.expected = node(TEST, 1, null, true);
            h.expected.desc = "Skip Ad";
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected));
        });
        check("Luna Main to AdActivity, labeled Pangle button", h -> h.luna("跳过", true));
        check("Luna Main to AdActivity, unlabeled Pangle button", h -> h.luna(null, true));
        check("Luna Main missed then container ad with adjacent membership", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(540);
            if (!SkipService.recentCheck().contains("未读到跳过文字或控件标识"))
                throw new AssertionError("missing initial scan result");
            AccessibilityNodeInfo vip = node(LUNA, 2, "开通SVIP免广告", true).box(383, 194, 798, 275);
            h.expected = node(LUNA, 2, "跳过 4", true).box(822, 195, 1008, 273);
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(vip).add(h.expected));
        });
        check("Luna container replaces main in same window", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(440);
            h.expected = node(LUNA, 1, "跳过", true);
            h.open(LUNA, L_CONTAINER, 1, root(LUNA, 1).add(h.expected));
        });
        check("Luna early carousel to container ad", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(200);
            h.event(TYPE_VIEW_SCROLLED, LUNA, "androidx.viewpager.widget.ViewPager", 1, null);
            h.expected = lunaGroup(true, "4秒");
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(h.expected));
        });
        check("Luna container: exact unindexed id", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            h.expected = node(LUNA, 2, null, true);
            h.expected.id = L_ID;
            h.expected.indexed = false;
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(h.expected));
        });
        check("Luna container: missing button reports ad, not stale main", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(250);
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2));
            Handler.advance(220);
            if (!SkipService.recentCheck().contains("广告页检查"))
                throw new AssertionError("stale status after transition");
        });
        check("Luna container mixed VIP and skip", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(lunaGroup(false, "开通SVIP免广告")));
        });
        check("Luna container must not retry after a click", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(160);
            h.event(TYPE_VIEW_CLICKED, LUNA, "android.widget.Button", 1, null);
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(node(LUNA, 2, "跳过 4", true)));
        });
        check("Luna container keeps original five seconds", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(4950);
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(node(LUNA, 2, "跳过 4", true)));
        });
        check("Luna container alone outside startup ignored", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(16000);
            h.open(LUNA, L_CONTAINER, 2, root(LUNA, 2).add(node(LUNA, 2, "跳过 4", true)));
        });
        check("Luna container lookalike ignored", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            h.open(LUNA, L_CONTAINER + "Reward", 2, root(LUNA, 2).add(node(LUNA, 2, "跳过 4", true)));
        });
        check("Luna container name in other package ignored", h -> {
            h.open(TEST, MAIN, 1, root(TEST, 1));
            h.open(TEST, L_CONTAINER, 2, root(TEST, 2).add(node(TEST, 2, "跳过 4", true)));
        });
        check("Luna unindexed first button before a large feed", h -> {
            AccessibilityNodeInfo feed = root(LUNA, 1);
            for (int i = 0; i < 110; ++i) feed.add(node(LUNA, 1, "内容", false));
            h.expected = node(LUNA, 1, "跳过 4", true);
            h.expected.textIndexed = false;
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1).add(h.expected).add(feed));
            Handler.advance(600);
            if (attempts.size() != 1) throw new AssertionError("button never reached after expansion");
        });
        check("Luna Pangle with contradictory text", h -> h.luna("确认支付", false));
        check("Luna plain skip in top-right of AdActivity", h -> {
            h.expected = node(LUNA, 2, "跳过", true);
            h.open(LUNA, L_AD, 2, root(LUNA, 2).add(h.expected));
        });
        check("Luna plain skip outside AdActivity", h -> {
            h.open(LUNA, L_MAIN, 2, root(LUNA, 2).add(node(LUNA, 2, "跳过", true)));
        });
        check("Boohee split text and description", h -> {
            h.expected = node(BOOHEE, 1, "跳过", true);
            h.expected.desc = "4 秒";
            h.open(BOOHEE, B_SPLASH, 1, root(BOOHEE, 1).add(h.expected));
        });
        check("Boohee conflicting skip description", h -> {
            AccessibilityNodeInfo target = node(BOOHEE, 1, "跳过", true);
            target.desc = "立即下载";
            h.open(BOOHEE, B_SPLASH, 1, root(BOOHEE, 1).add(target));
        });
        check("Luna parent skip label with conflicting child", h -> {
            AccessibilityNodeInfo parent = node(LUNA, 1, null, true);
            parent.desc = "跳过广告";
            parent.add(node(LUNA, 1, "确认支付", false));
            h.open(LUNA, L_AD, 1, root(LUNA, 1).add(parent));
        });
        check("Luna rewarded ad activity is not a startup", h -> {
            AccessibilityNodeInfo target = node(LUNA, 1, "| 跳过", true);
            h.open(LUNA, "com.bytedance.sdk.openadsdk.stub.activity.Stub_Standard_Portrait_Activity",
                    1, root(LUNA, 1).add(target));
        });
        check("Luna splash window appears before activity event", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            h.expected = node(LUNA, 2, null, true).box(912, 144, 1032, 264);
            h.expected.id = L_ID;
            AccessibilityNodeInfo newPage = root(LUNA, 2).add(h.expected);
            h.switchRoot(newPage);
            Handler.advance(360);
            h.event(TYPE_WINDOW_STATE_CHANGED, LUNA, L_AD, 2, newPage);
        });
        check("Luna second window does not reset deadline", h -> {
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1));
            Handler.advance(4960);
            h.open(LUNA, L_AD, 2, root(LUNA, 2).add(node(LUNA, 2, "跳过广告", true)));
        });
        check("Luna AdActivity parent description and child label", h -> {
            h.expected = node(LUNA, 1, null, true);
            h.expected.className = "android.widget.FrameLayout";
            h.expected.desc = "跳过广告";
            h.expected.add(node(LUNA, 1, "跳过广告", false).box(775, 142, 1010, 225));
            h.open(LUNA, L_AD, 1, root(LUNA, 1).add(h.expected));
        });
        check("Luna id only through fallback walk", h -> h.lunaMain(L_ID, true, n -> n.indexed = false));
        check("Luna Pangle M countdown", h ->
                h.lunaMain("com.byted.pangle.m:id/tt_splash_skip_btn", true, n -> n.text = "4秒"));
        check("Luna app package id", h ->
                h.lunaMain("com.luna.music:id/tt_splash_skip_btn", true, n -> n.className = "android.widget.ImageView"));
        check("Luna incorrect id namespace", h ->
                h.lunaMain("unrelated:id/tt_splash_skip_btn", false, n -> {}));
        check("Luna disabled", h -> h.lunaMain(L_ID, false, n -> n.enabled = false));
        check("Luna hidden", h -> h.lunaMain(L_ID, false, n -> n.visible = false));
        check("Luna misleading descriptor", h -> h.lunaMain(L_ID, false, n -> n.desc = "确认支付"));
        check("Luna unlabeled bottom corner", h ->
                h.lunaMain(L_ID, false, n -> n.box(755, 2080, 1030, 2194)));
        check("Luna full-screen target", h -> h.lunaMain(L_ID, false, n -> n.box(0, 0, 1080, 2400)));
        check("Luna empty clickable parent with label and countdown", h ->
                h.lunaPage(lunaGroup(false, "3s"), true));
        check("Luna nested countdown row with clickable grandparent", h ->
                h.lunaPage(lunaGroup(true, "3秒"), true));
        check("Luna countdown with spaced separator", h ->
                h.lunaPage(node(LUNA, 2, "跳过  |  3s", true), true));
        check("Luna nested layout in rewarded ad", h ->
                h.open(LUNA, "com.bytedance.sdk.openadsdk.activity.TTRewardVideoActivity",
                        2, root(LUNA, 2).add(lunaGroup(true, "3s"))));
        check("Luna split label with installation sibling", h ->
                h.lunaPage(lunaGroup(false, "立即安装"), false));
        check("Luna nested label with payment sibling", h ->
                h.lunaPage(lunaGroup(true, "确认支付"), false));
        check("Luna nested label with payment hint on outer button", h -> {
            AccessibilityNodeInfo outer = lunaGroup(true, "3s");
            outer.desc = "确认支付";
            h.lunaPage(outer, false);
        });
        check("Luna nested row has no clickable ancestor", h -> {
            AccessibilityNodeInfo outer = lunaGroup(true, "3s");
            outer.clickable = false;
            h.lunaPage(outer, false);
        });
        check("Luna nested row inside oversized ad surface", h ->
                h.lunaPage(lunaGroup(true, "3s").box(0, 0, 1080, 2400), false));
        check("Luna startup carousel scroll then dedicated ad window", h ->
                h.lunaTransition(TYPE_VIEW_SCROLLED, true));
        check("Luna manual click stops subsequent ad window", h ->
                h.lunaTransition(TYPE_VIEW_CLICKED, false));
        // Screenshot coordinates scaled from 1260 x 2800 to 1080 x 2400.
        // Visual placement is known, the two accessibility trees are hypotheses.
        check("Luna adjacent SVIP and skip controls click only skip", h -> {
            AccessibilityNodeInfo vip = node(LUNA, 2, "开通SVIP免广告", true).box(383, 194, 798, 275);
            h.expected = node(LUNA, 2, "跳过 4", true).box(822, 195, 1008, 273);
            h.open(LUNA, L_AD, 2, root(LUNA, 2).add(vip).add(h.expected));
        });
        check("Luna iQOO screen unindexed text and SVIP", h -> {
            h.service.getResources().getDisplayMetrics().widthPixels = 1260;
            h.service.getResources().getDisplayMetrics().heightPixels = 2680;
            h.service.getResources().getDisplayMetrics().density = 3.5f;
            AccessibilityNodeInfo page = root(LUNA, 2).box(0, 0, 1260, 2800);
            page.add(node(LUNA, 2, "开通SVIP免广告", true).box(447, 226, 931, 321));
            h.expected = node(LUNA, 2, "跳过 4", true).box(959, 228, 1176, 319);
            h.expected.textIndexed = false;
            h.open(LUNA, L_AD, 2, page.add(h.expected));
        });
        check("Luna inline icon marker and zero-width space", h ->
                h.lunaPage(node(LUNA, 2, "跳\u200B过 \uFFFC4", true), true));
        check("Luna extra skip_ad resource with plain label on main", h ->
                h.lunaMain("com.luna.music:id/skip_ad", true, n -> n.text = "跳过"));
        check("Luna small membership container with skip child", h -> {
            AccessibilityNodeInfo outer = lunaGroup(true, "4");
            outer.id = "com.luna.music:id/open_svip";
            h.lunaPage(outer, false);
        });
        check("Luna partial label inside SVIP prompt is not skip", h ->
                h.lunaPage(node(LUNA, 2, "开通SVIP跳过 4", true), false));
        check("Luna skip and SVIP combined in compact nested row", h ->
                h.lunaPage(lunaGroup(true, "开通SVIP免广告"), false));
        check("Luna second pass includes layout views and stops on click", h -> {
            AccessibilityNodeInfo page = root(LUNA, 2);
            h.open(LUNA, L_AD, 2, page);
            Handler.advance(190);
            if ((h.service.getServiceInfo().flags & 2) == 0) throw new AssertionError("no second pass");
            h.event(TYPE_VIEW_CLICKED, LUNA, "android.widget.Button", 2, page);
            page.add(node(LUNA, 2, "跳过 4", true));
        });
        check("Luna carousel followed by a manual tap cancels transition", h -> {
            AccessibilityNodeInfo page = root(LUNA, 1);
            h.open(LUNA, L_MAIN, 1, page);
            Handler.advance(140);
            h.event(TYPE_VIEW_SCROLLED, LUNA, "androidx.viewpager.widget.ViewPager", 1, page);
            h.event(TYPE_VIEW_CLICKED, LUNA, "android.widget.Button", 1, page);
            h.lunaPage(node(LUNA, 2, "跳过 4", true), false);
        });
        check("Luna reports missing accessibility label without retaining content", h -> {
            h.lunaPage(node(LUNA, 2, "开通SVIP免广告", true), false);
            Handler.advance(5500);
            String result = SkipService.recentCheck();
            if (!result.contains("未读到跳过") || result.contains("SVIP")) throw new AssertionError("wrong diagnosis");
        });
        check("Luna SVIP and skip share a single wide click target", h -> {
            AccessibilityNodeInfo band = node(LUNA, 2, null, true).box(383, 194, 1008, 275);
            band.className = "android.widget.LinearLayout";
            band.add(node(LUNA, 2, "开通SVIP免广告", false).box(383, 194, 798, 275));
            band.add(node(LUNA, 2, "跳过 4", false).box(822, 195, 1008, 273));
            h.lunaPage(band, false);
        });
        check("Boohee SplashActivity, MyOffer parent and countdown", h -> h.boohee("3s", true));
        check("Boohee SplashActivity, MyOffer with timed skip", h -> h.boohee("5s | 跳过", true));
        check("Boohee SplashActivity, MyOffer parent and contradictory child", h -> h.boohee("立即安装", false));
        check("Boohee split countdown", h -> h.split("3s", true));
        check("Boohee update dialog is excluded", h -> {
            h.open(BOOHEE, "com.boohee.library.update.UpdateDialogActivity", 1,
                    root(BOOHEE, 1).add(node(BOOHEE, 1, "跳过广告", true)));
        });
        check("Pangle id from unrelated app", h -> {
            AccessibilityNodeInfo target = node(TEST, 1, null, true);
            target.id = L_ID;
            h.open(TEST, MAIN, 1, root(TEST, 1).add(target));
        });
        check("first root not ready", h -> {
            h.open(TEST, MAIN, 1, null);
            Handler.advance(230);
            h.expected = node(TEST, 1, "跳过广告", true);
            h.switchRoot(root(TEST, 1).add(h.expected));
        });
        check("root replaced in same window", h -> {
            h.open(TEST, MAIN, 1, root(TEST, 1));
            Handler.advance(480);
            h.expected = node(TEST, 1, "跳过广告", true);
            h.switchRoot(root(TEST, 1).add(h.expected));
        });
        check("event source only a subtree", h -> {
            AccessibilityNodeInfo local = node(TEST, 1, "首页", false);
            h.expected = node(TEST, 1, "跳过广告", true);
            h.switchRoot(root(TEST, 1).add(local).add(h.expected));
            h.event(TYPE_WINDOW_STATE_CHANGED, TEST, MAIN, 1, local);
        });
        check("button added 1800ms after startup", h -> {
            AccessibilityNodeInfo page = root(TEST, 1);
            h.open(TEST, MAIN, 1, page);
            Handler.advance(1800);
            h.expected = node(TEST, 1, "跳过广告", true);
            page.add(h.expected);
        });
        check("unselected launcher", h -> {
            if (Arrays.asList(h.service.getServiceInfo().packageNames).contains(UNKNOWN))
                throw new AssertionError("unselected package subscribed");
            AccessibilityNodeInfo page = root(UNKNOWN, 9).add(node(UNKNOWN, 9, "跳过广告", true));
            h.switchRoot(page);
            h.service.onAccessibilityEvent(new AccessibilityEvent(TYPE_WINDOW_STATE_CHANGED, UNKNOWN,
                    UNKNOWN + ".MainActivity", 9, page));
        });
        check("different window while scanning", h -> {
            h.open(TEST, MAIN, 1, root(TEST, 1));
            Handler.advance(250);
            h.switchRoot(root(TEST, 2).add(node(TEST, 2, "跳过广告", true)));
        });
        check("different app while scanning", h -> {
            h.open(TEST, MAIN, 1, root(TEST, 1));
            Handler.advance(250);
            h.switchRoot(root(UNKNOWN, 1).add(node(UNKNOWN, 1, "跳过广告", true)));
        });
        check("stop on scroll", h -> h.delayed(TYPE_VIEW_SCROLLED));
        check("stop on click", h -> h.delayed(TYPE_VIEW_CLICKED));
        check("same-window widget event during startup", h -> h.delayed(TYPE_WINDOW_STATE_CHANGED));
        check("split with purchase action", h -> h.split("确认支付", false));
        check("split with install action", h -> h.split("立即安装", false));
        check("payment descriptor", h -> {
            AccessibilityNodeInfo target = node(BOOHEE, 1, "跳过广告", true);
            target.desc = "确认支付";
            h.open(BOOHEE, B_MAIN, 1, root(BOOHEE, 1).add(target));
        });
        check("login false positive", h -> h.ordinary("跳过登录", false));
        check("generic bare skip", h -> h.ordinary("跳过", false));
        check("center button", h -> h.open(TEST, MAIN, 1, root(TEST, 1)
                .add(node(TEST, 1, "跳过广告", true).box(400, 1120, 680, 1260))));
        check("expired startup", h -> {
            AccessibilityNodeInfo page = root(TEST, 1);
            h.open(TEST, MAIN, 1, page);
            Handler.advance(7000);
            page.add(node(TEST, 1, "跳过广告", true));
            h.event(TYPE_WINDOW_STATE_CHANGED, TEST, MAIN, 1, page);
        });
        check("one click across repeated window events", h -> {
            h.ordinary("跳过广告", true);
            Handler.advance(500);
            h.event(TYPE_WINDOW_STATE_CHANGED, TEST, MAIN, 1, h.service.foreground);
            h.event(TYPE_WINDOW_CONTENT_CHANGED, TEST, MAIN, 1, h.service.foreground);
        });
        check("one click for two eligible controls", h -> {
            h.expected = node(TEST, 1, "跳过广告", true);
            h.open(TEST, MAIN, 1, root(TEST, 1).add(h.expected)
                    .add(node(TEST, 1, "跳过 3s", true).box(60, 140, 300, 270)));
        });
        // Public historical layouts 17056504 and 17068758, reconstructed with test nodes.
        check("QQ Music plain skip next to interactive ad marker", h -> {
            AccessibilityNodeInfo badge = node(QQ, 1, "互动广告", false).box(771, 149, 871, 184);
            h.expected = node(QQ, 1, "跳过", true).box(901, 132, 1039, 198);
            h.open(QQ, Q_START, 1, root(QQ, 1).add(root(QQ, 1).add(badge)).add(h.expected));
            Handler.advance(650);
            if (!SkipService.recentCheck().startsWith("QQ音乐 · 已发送点击请求"))
                throw new AssertionError("no app-specific feedback");
        });
        check("QQ Music unindexed skip in clickable parent and promotion badge", h -> {
            AccessibilityNodeInfo page = root(QQ, 1).box(0, 0, 1080, 2340);
            AccessibilityNodeInfo label = node(QQ, 1, "跳过", false).box(938, 117, 1008, 186);
            label.desc = "跳过";
            label.textIndexed = false;
            h.expected = node(QQ, 1, null, true).box(909, 117, 1037, 186).add(label);
            AccessibilityNodeInfo badge = node(QQ, 1, "运营推广", false).box(854, 2239, 1022, 2291);
            badge.textIndexed = false;
            page.add(h.expected).add(node(QQ, 1, "点击查看详情", true).box(355, 1985, 667, 2057)).add(badge);
            h.open(QQ, Q_START, 1, page);
        });
        check("QQ Music no plain skip on instructions", h ->
                h.open(QQ, Q_START, 1, root(QQ, 1).add(node(QQ, 1, "跳过", true))));
        check("QQ Music player is not startup", h ->
                h.open(QQ, QQ + ".business.playernew.view.NewPlayerActivity", 1,
                        root(QQ, 1).add(node(QQ, 1, "互动广告", false)).add(node(QQ, 1, "跳过 3", true))));
        check("QQ Music badge in foreign window ignored", h ->
                h.open(QQ, Q_START, 1, root(QQ, 1).add(node(QQ, 2, "互动广告", false))
                        .add(node(QQ, 1, "跳过", true))));
        check("QQ Music hidden badge ignored", h -> {
            AccessibilityNodeInfo tag = node(QQ, 1, "互动广告", false);
            tag.visible = false;
            h.open(QQ, Q_START, 1, root(QQ, 1).add(tag).add(node(QQ, 1, "跳过", true)));
        });
        check("QQ Music rejects shared membership container", h -> {
            AccessibilityNodeInfo group = node(QQ, 1, null, true)
                    .add(node(QQ, 1, "跳过", false)).add(node(QQ, 1, "开通绿钻", false));
            h.open(QQ, Q_START, 1, root(QQ, 1).add(node(QQ, 1, "互动广告", false)).add(group));
        });
        check("QQ Music badge alone cannot authorize lower corner", h ->
                h.open(QQ, Q_START, 1, root(QQ, 1).add(node(QQ, 1, "互动广告", false))
                        .add(node(QQ, 1, "跳过", true).box(840, 2252, 1008, 2336))));
        check("QQ Music no stale marker after root replacement", h -> {
            h.open(QQ, Q_START, 1, root(QQ, 1).add(node(QQ, 1, "互动广告", false)));
            Handler.advance(260);
            h.switchRoot(root(QQ, 1).add(node(QQ, 1, "跳过", true)));
        });
        check("Chaoxing expands once for a delayed, unindexed control", h -> {
            AccessibilityNodeInfo page = h.cxPage(CX);
            h.open(CX, CX_SPLASH, 1, page);
            Handler.advance(180);
            if ((h.service.getServiceInfo().flags & 2) == 0)
                throw new AssertionError("layout expansion missing");
            int expectedRefresh = android.os.Build.VERSION.SDK_INT >= 33 ? 1 : 0;
            if (h.service.invalidations != expectedRefresh) throw new AssertionError("wrong refresh count");
            h.expected = node(CX, 1, "跳过 4s", true).box(816, 2228, 1032, 2360);
            h.expected.textIndexed = false;
            page.add(h.expected);
            Handler.advance(380);
            if (attempts.size() != 1 || h.service.invalidations != expectedRefresh)
                throw new AssertionError("delayed skip missed");
        });
        check("Chaoxing unindexed right bottom description only", h -> {
            h.expected = node(CX, 1, null, true).box(816, 2228, 1032, 2360);
            h.expected.textIndexed = false;
            h.expected.desc = "跳过广告";
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.expected));
        });
        check("Chaoxing nested lower right label + counter", h -> {
            h.expected = node(CX, 1, null, true).box(816, 2228, 1032, 2360);
            h.expected.id = CX + ":id/jump_view";
            AccessibilityNodeInfo group = node(CX, 1, null, false).box(824, 2240, 1024, 2340);
            group.add(node(CX, 1, "跳过", false).box(832, 2250, 940, 2330));
            group.add(node(CX, 1, "4 秒", false).box(942, 2250, 1016, 2330));
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.expected.add(group)));
        });
        check("Chaoxing merged labels must not click a sibling action", h -> {
            AccessibilityNodeInfo area = h.cxArea(CX, "跳过", false);
            area.add(node(CX, 1, "去支付", false).box(840, 2252, 1008, 2336));
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(area));
        });
        check("Chaoxing nested conflicting target", h -> {
            AccessibilityNodeInfo area = h.cxArea(CX, "跳过", false);
            area.getChild(0).add(node(CX, 1, "登录", false).box(840, 2252, 1008, 2336));
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(area));
        });
        check("Chaoxing standalone counter without id", h -> {
            AccessibilityNodeInfo timer = node(CX, 1, "5s", true).box(816, 2228, 1032, 2360);
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(timer));
        });
        check("Chaoxing no repeated expansion on empty page", h -> {
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX));
            Handler.advance(5700);
            if (h.service.invalidations != (android.os.Build.VERSION.SDK_INT >= 33 ? 1 : 0))
                throw new AssertionError("wrong refresh count");
            if (!SkipService.recentCheck().contains("未读到跳过文字或控件标识"))
                throw new AssertionError("no distinction between missing and blocked");
        });
        check("Chaoxing expansion stops when user clicks", h -> {
            AccessibilityNodeInfo page = h.cxPage(CX);
            h.open(CX, CX_SPLASH, 1, page);
            Handler.advance(180);
            h.event(TYPE_VIEW_CLICKED, CX, "android.widget.Button", 1, null);
            page.add(h.cxArea(CX, "跳过3s", false));
        });
        check("Chaoxing delayed promotion pager exact pair", h -> {
            AccessibilityNodeInfo page = h.cxPage(CX), pager = root(CX, 1);
            pager.id = CX + ":id/vp_promotion";
            h.open(CX, CX_SPLASH, 1, page.add(pager));
            Handler.advance(720);
            h.event(TYPE_VIEW_SCROLLED, CX, "androidx.viewpager.widget.ViewPager", 1, pager);
            page.add(h.cxArea(CX, "跳过3s", true));
        });
        check("Chaoxing promotion pager rejects generic button", h -> {
            AccessibilityNodeInfo page = h.cxPage(CX), pager = root(CX, 1);
            pager.id = CX + ":id/vp_promotion";
            h.open(CX, CX_SPLASH, 1, page.add(pager));
            Handler.advance(720);
            h.event(TYPE_VIEW_SCROLLED, CX, "androidx.viewpager.widget.ViewPager", 1, pager);
            page.add(node(CX, 1, "跳过3s", true).box(816, 2228, 1032, 2360));
        });
        check("Chaoxing unrelated pager always stops after initial animation", h -> {
            AccessibilityNodeInfo page = h.cxPage(CX), pager = root(CX, 1);
            pager.id = CX + ":id/other";
            h.open(CX, CX_SPLASH, 1, page.add(pager));
            Handler.advance(720);
            h.event(TYPE_VIEW_SCROLLED, CX, "androidx.viewpager.widget.ViewPager", 1, pager);
            page.add(h.cxArea(CX, "跳过3s", false));
        });
        check("Chaoxing compact 720x1600 promotion", h -> {
            h.service.getResources().getDisplayMetrics().widthPixels = 720;
            h.service.getResources().getDisplayMetrics().heightPixels = 1504;
            h.service.getResources().getDisplayMetrics().density = 1.5f;
            AccessibilityNodeInfo area = h.cxArea(CX, "跳过3s", true).box(588, 1510, 696, 1576);
            area.getChild(0).box(600, 1522, 684, 1564);
            h.open(CX, CX_SPLASH, 1, root(CX, 1).box(0, 0, 720, 1600).add(area));
        });
        check("API 37 ambiguous actions request layout once when supported", h -> {
            boolean supported = android.os.Build.VERSION.SDK_INT >= 37;
            AccessibilityNodeInfo area = h.cxArea(CX, "跳过3s", supported);
            area.supportsLayout = area.missingClick = true;
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(area));
            Handler.advance(800);
            if (area.layoutRequests != (supported ? 1 : 0)) throw new AssertionError("unexpected query count");
        });
        check("API 37 occluded control is not actionable", h -> {
            AccessibilityNodeInfo target = node(LUNA, 1, "跳过4", true);
            target.missingClick = target.supportsLayout = target.occluded = true;
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1).add(target));
        });
        check("API 37 no action when layout data is unavailable", h -> {
            AccessibilityNodeInfo target = node(LUNA, 1, "跳过4", true);
            target.missingClick = true;
            h.open(LUNA, L_MAIN, 1, root(LUNA, 1).add(target));
        });
        check("Chaoxing snapshot jump_view parent below app bounds", h ->
                h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.cxArea(CX, "跳过3s", true))));
        check("Chaoxing countdown-only btn_jump", h ->
                h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.cxArea(CX, "3s", true))));
        check("Chaoxing conflicting child label", h ->
                h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.cxArea(CX, "确认支付", false))));
        check("Chaoxing empty button in top-left corner", h -> {
            AccessibilityNodeInfo area = h.cxArea(CX, null, false).box(48, 140, 264, 272);
            area.getChild(0).box(72, 164, 240, 248);
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(area));
        });
        check("Chaoxing course page not splash", h ->
                h.open(CX, CX + ".course.CourseActivity", 1, h.cxPage(CX).add(h.cxArea(CX, "跳过3s", false))));
        check("Chaoxing IDs in unrelated selected app", h ->
                h.open(TEST, "other.SplashActivity", 1, h.cxPage(TEST).add(h.cxArea(TEST, "3s", false))));
        check("Chaoxing desktop root lingers for 200ms", h -> {
            h.switchRoot(root("com.android.launcher3", 4));
            AccessibilityNodeInfo page = h.cxPage(CX).add(h.cxArea(CX, "跳过3s", true));
            h.event(TYPE_WINDOW_STATE_CHANGED, CX, CX_SPLASH, 1, null);
            Handler.advance(200);
            h.switchRoot(page);
        });
        check("Chaoxing ViewPager startup scroll", h -> h.cxScroll("android.support.v4.view.ViewPager", true));
        check("Chaoxing ordinary scroll still stops", h -> h.cxScroll("android.widget.ListView", false));
        check("Chaoxing recentCheck reports the request then expires", h -> {
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.cxArea(CX, "跳过3s", true)));
            Handler.advance(900);
            String status = SkipService.recentCheck();
            if (!status.startsWith("学习通") || !status.contains("已发送点击请求") || status.contains("跳过3s"))
                throw new AssertionError("wrong or over-detailed feedback");
            Handler.advance(120000);
            if (!SkipService.recentCheck().isEmpty()) throw new AssertionError("feedback did not expire");
        });
        check("Chaoxing recentCheck no matching control is not success", h -> {
            h.open(CX, CX_SPLASH, 1, h.cxPage(CX).add(h.cxArea(CX, "确认支付", false)));
            Handler.advance(5800);
            String status = SkipService.recentCheck();
            if (!status.startsWith("学习通") || !status.contains("未点击") || status.contains("已发送")
                    || status.contains("确认支付")) throw new AssertionError("wrong feedback for a blocked candidate");
        });
        System.out.println("JVM simulation: " + passed + " passed, " + failed + " failed");
        if (failed != 0) throw new AssertionError("Regression failures: " + failed);
    }
}
