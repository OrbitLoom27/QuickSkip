package cn.local.quickskip;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Page {
    private static final String HIDE_RECENTS = "hide_recents";
    private TextView state, hint, count, check;
    private Button settings;
    private Switch hideRecents;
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
        add(selection, check = label("", 14, GREEN, false), 10);
        add(column, selection, 16);

        LinearLayout recents = group(true);
        recents.setBackground(shape(WHITE, 20));
        recents.setPadding(dp(20), dp(8), dp(20), dp(16));
        hideRecents = new Switch(this);
        hideRecents.setText("在最近任务中隐藏轻跳");
        hideRecents.setTextColor(INK);
        hideRecents.setTextSize(17);
        hideRecents.setTypeface(Typeface.DEFAULT_BOLD);
        hideRecents.setSwitchPadding(dp(12));
        hideRecents.setMinimumHeight(dp(48));
        add(recents, hideRecents, 0);
        add(recents, label("只隐藏多任务卡片，不影响自动跳过。可从桌面图标重新打开轻跳。", 14, MUTE, false), 0);
        add(column, recents, 16);

        add(column, label("点击范围", 16, INK, true), 26);
        add(column, label("只在所选应用的启动页出现后 5 秒内，尝试点击一次角落里可识别的“跳过”按钮。图片广告或自绘按钮可能无法识别。", 14, MUTE, false), 6);
        add(column, label("隐私与安全", 16, INK, true), 20);
        add(column, label("无障碍服务能够读取界面并代你点击。轻跳仅在本机处理，不联网、不截图、不保存页面内容。为防误点，请勿选择支付等敏感应用。", 14, MUTE, false), 6);
        show(scroll);
    }

    private boolean setRecentsHidden(boolean hidden) {
        try {
            ActivityManager manager = getSystemService(ActivityManager.class);
            if (manager == null) return false;
            int current = getTaskId();
            for (ActivityManager.AppTask task : manager.getAppTasks()) {
                ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                if (info == null) continue;
                int id = Build.VERSION.SDK_INT >= 29 ? info.taskId : info.id;
                if (id != current) continue;
                task.setExcludeFromRecents(hidden);
                return true;
            }
        } catch (RuntimeException ignored) {
            // The task can disappear or the system can reject the change.
        }
        return false;
    }

    private void syncRecents() {
        SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        boolean hidden = prefs.getBoolean(HIDE_RECENTS, false);
        hideRecents.setOnCheckedChangeListener(null);
        hideRecents.setChecked(hidden);
        if (hidden && !setRecentsHidden(true)) {
            Toast.makeText(this, "本次未能隐藏任务卡片，请从桌面重新打开轻跳", Toast.LENGTH_LONG).show();
        }
        hideRecents.setOnCheckedChangeListener((button, value) -> {
            if (setRecentsHidden(value)) {
                prefs.edit().putBoolean(HIDE_RECENTS, value).apply();
            } else {
                button.setChecked(!value);
                Toast.makeText(this, "未能更改任务卡片，请从桌面重新打开轻跳后再试", Toast.LENGTH_LONG).show();
            }
        });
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
        state.setText(!on ? "服务未开启" : !SkipService.connected ? "服务未连接"
                : n == 0 ? "等待选择应用" : "自动跳过已开启");
        hint.setText(!on ? "在系统无障碍设置中找到“轻跳”，开启服务后返回这里。" :
                !SkipService.connected ? "系统开关已打开，服务尚未连接。若一直如此，请在设置中关闭轻跳后重新开启。" :
                n == 0 ? "可以先点右上角的“模拟开屏”试一试，再选择要生效的应用。" :
                "从桌面正常打开所选应用即可。想暂停时，可在系统设置中关闭轻跳。");
        settings.setText(on ? "管理无障碍服务" : "前往无障碍设置");
        count.setText(n == 0 ? "尚未选择" : "已选择 " + n + " 个应用");
        String last = SkipService.recentCheck();
        check.setVisibility(on && !last.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        check.setText("最近检测　" + last);
    }

    @Override protected void onResume() {
        super.onResume();
        syncRecents();
        refresh();
        state.postDelayed(refreshLater, 750);
    }

    @Override protected void onPause() {
        state.removeCallbacks(refreshLater);
        super.onPause();
    }
}
