package cn.local.quickskip;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class DemoActivity extends Page {
    private Button skip;
    private TextView state, hint;
    private int seconds = 5;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (--seconds == 0) finishTest(false);
            else {
                skip.setText("跳过 " + seconds + "s");
                skip.postDelayed(this, 1000);
            }
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout page = new FrameLayout(this);
        LinearLayout body = group(true);
        body.setPadding(dp(26), 0, dp(26), 0);
        add(body, label("模拟开屏", 16, GREEN, true), 0);
        add(body, state = label("等待自动跳过", 26, INK, true), 10);
        add(body, hint = label("请勿手动点击右上角。此页仅测试本机的按钮识别。", 16, MUTE, false), 10);
        add(body, button("返回首页", PALE, GREEN, v -> finish()), 26);
        page.addView(body, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        skip = button("跳过 5s", INK, WHITE, v -> finishTest(true));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        params.topMargin = params.rightMargin = dp(16);
        page.addView(skip, params);
        show(page);
        skip.postDelayed(tick, 1000);
    }

    private void finishTest(boolean clicked) {
        skip.removeCallbacks(tick);
        skip.setVisibility(Button.GONE);
        state.setText(clicked ? "已跳过模拟开屏" : "未检测到点击");
        hint.setText(clicked ? "若你没有手动点击，说明自动跳过在本页生效。其他应用的按钮可能不同。"
                : "请确认轻跳的无障碍服务已开启，再返回重试。");
    }

    @Override protected void onDestroy() {
        skip.removeCallbacks(tick);
        super.onDestroy();
    }
}
