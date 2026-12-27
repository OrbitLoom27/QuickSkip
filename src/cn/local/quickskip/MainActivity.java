package cn.local.quickskip;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Page {
    private TextView state, hint, count;
    private Button settings;
    private final Runnable refreshLater = this::refresh;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = group(true);
        column.setPadding(dp(22), dp(24), dp(22), dp(24));
        scroll.addView(column);

        LinearLayout brand = group(false);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.logo);
        brand.addView(icon, dp(40), dp(40));
        TextView title = label("轻跳", 25, INK, true);
        title.setPadding(dp(12), 0, 0, 0);
        brand.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        brand.addView(button("模拟开屏", PALE, GREEN, v -> {
            if (enabled()) startActivity(new Intent(this, DemoActivity.class));
            else Toast.makeText(this, "请先在无障碍设置中开启轻跳", Toast.LENGTH_SHORT).show();
        }));
        add(column, brand, 0);

        LinearLayout card = group(true);
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        card.setBackground(shape(INK, 24));
        add(card, label("开屏广告助手", 14, MINT, true), 0);
        add(card, state = label("", 27, WHITE, true), 6);
        add(card, hint = label("", 15, 0xffd1e2e7, false), 8);
        add(card, settings = button("", MINT, INK, v -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "请在系统设置中搜索“无障碍”", Toast.LENGTH_LONG).show();
            }
        }), 20);
        add(column, card, 24);

        LinearLayout selection = group(true);
        selection.setBackground(shape(WHITE, 20));
        selection.setPadding(dp(20), dp(18), dp(20), dp(18));
        LinearLayout row = group(false);
        LinearLayout text = group(true);
        add(text, label("生效应用", 18, INK, true), 0);
        add(text, count = label("", 14, MUTE, false), 3);
        row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(button("选择应用", GREEN, WHITE, v -> startActivity(new Intent(this, PickActivity.class))));
        add(selection, row, 0);
        add(column, selection, 16);

        add(column, label("点击范围", 16, INK, true), 26);
        add(column, label("只在所选应用的启动页出现后 5 秒内，尝试点击一次角落里可识别的“跳过”按钮。图片广告或自绘按钮可能无法识别。", 14, MUTE, false), 6);
        add(column, label("隐私与安全", 16, INK, true), 20);
        add(column, label("无障碍服务能够读取界面并代你点击。轻跳仅在本机处理，不联网、不截图、不保存页面内容。为防误点，请勿选择支付等敏感应用。", 14, MUTE, false), 6);
        show(scroll);
    }

    private boolean enabled() {
        for (AccessibilityServiceInfo info : getSystemService(AccessibilityManager.class)
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (getPackageName().equals(info.getResolveInfo().serviceInfo.packageName)) return true;
        }
        return false;
    }

    private void refresh() {
        int n = Targets.selected(this).size();
        boolean on = enabled();
        state.setText(!on ? "服务未开启" : n == 0 ? "等待选择应用" : "自动跳过已开启");
        hint.setText(!on ? "在系统无障碍设置中找到“轻跳”，开启服务后返回这里。" :
                n == 0 ? "可以先点右上角的“模拟开屏”试一试，再选择要生效的应用。" :
                "从桌面正常打开所选应用即可。想暂停时，可在系统设置中关闭轻跳。");
        settings.setText(on ? "管理无障碍服务" : "前往无障碍设置");
        count.setText(n == 0 ? "尚未选择" : "已选择 " + n + " 个应用");
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        state.postDelayed(refreshLater, 750);
    }

    @Override protected void onPause() {
        state.removeCallbacks(refreshLater);
        super.onPause();
    }
}
