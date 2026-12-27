package cn.local.quickskip;

import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PickActivity extends Page {
    private final Map<String,String> labels = new HashMap<>();
    private final List<String> all = new ArrayList<>(), visible = new ArrayList<>();
    private Set<String> selected;
    private TextView count, empty;
    private EditText search;
    private final Apps adapter = new Apps();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        selected = Targets.selected(this);
        LinearLayout column = group(true);
        column.setPadding(dp(20), dp(16), dp(20), 0);
        column.setFocusableInTouchMode(true);
        LinearLayout top = group(false);
        top.addView(label("选择应用", 23, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(button("完成", GREEN, WHITE, v -> finish()));
        add(column, top, 0);
        add(column, count = label("", 14, MUTE, false), 8);
        updateCount();
        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("搜索应用名或包名");
        search.setHintTextColor(MUTE);
        search.setTextColor(INK);
        search.setTextSize(16);
        search.setBackground(shape(WHITE, 14));
        search.setPadding(dp(16), dp(13), dp(16), dp(13));
        add(column, search, 14);
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setAdapter(adapter);
        add(column, empty = label("正在读取可启动的应用…", 15, MUTE, false), 20);
        list.setEmptyView(empty);
        column.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setOnItemClickListener((parent, v, index, id) -> {
            String p = visible.get(index);
            if (!selected.add(p)) selected.remove(p);
            Targets.prefs(this).edit().putStringSet("apps", selected).apply();
            updateCount();
            adapter.notifyDataSetChanged();
        });
        search.addTextChangedListener(new TextWatcher() {
            public void onTextChanged(CharSequence s, int start, int before, int count) { filter(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable e) {}
        });
        show(column);
        new Thread(this::loadApps).start();
    }

    private void updateCount() { count.setText("已选 " + selected.size() + " 个应用，勾选后自动保存"); }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Map<String,String> found = new HashMap<>();
        for (ActivityInfo a : Targets.launchers(this)) {
            found.put(a.packageName, a.applicationInfo.loadLabel(pm).toString());
        }
        Collator collator = Collator.getInstance(Locale.CHINA);
        runOnUiThread(() -> {
            if (isDestroyed()) return;
            labels.putAll(found);
            all.addAll(found.keySet());
            for (String p : selected) {
                if (!labels.containsKey(p)) {
                    all.add(p);
                    labels.put(p, "已卸载或不可见");
                }
            }
            all.sort((a, b) -> {
                int order = Boolean.compare(selected.contains(b), selected.contains(a));
                return order != 0 ? order : collator.compare(labels.get(a), labels.get(b));
            });
            empty.setText("找不到匹配的应用");
            filter();
        });
    }

    private void filter() {
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        visible.clear();
        for (String p : all) {
            if (p.toLowerCase(Locale.ROOT).contains(q)
                    || labels.get(p).toLowerCase(Locale.ROOT).contains(q)) visible.add(p);
        }
        adapter.notifyDataSetChanged();
    }

    private final class Apps extends BaseAdapter {
        @Override public int getCount() { return visible.size(); }
        @Override public String getItem(int i) { return visible.get(i); }
        @Override public long getItemId(int i) { return i; }
        @Override public View getView(int i, View recycled, ViewGroup parent) {
            LinearLayout row = (LinearLayout) recycled;
            if (row == null) {
                row = group(false);
                row.setPadding(0, dp(12), 0, dp(12));
                row.addView(new ImageView(PickActivity.this), dp(40), dp(40));
                LinearLayout words = group(true);
                words.setPadding(dp(14), 0, dp(8), 0);
                add(words, label("", 16, INK, true), 0);
                add(words, label("", 12, MUTE, false), 2);
                row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
                CheckBox check = new CheckBox(PickActivity.this);
                check.setClickable(false);
                check.setFocusable(false);
                row.addView(check);
            }
            String p = getItem(i);
            ImageView icon = (ImageView) row.getChildAt(0);
            try { icon.setImageDrawable(getPackageManager().getApplicationIcon(p)); }
            catch (PackageManager.NameNotFoundException e) { icon.setImageDrawable(null); }
            LinearLayout words = (LinearLayout) row.getChildAt(1);
            ((TextView) words.getChildAt(0)).setText(labels.get(p));
            ((TextView) words.getChildAt(1)).setText(p);
            ((CheckBox) row.getChildAt(2)).setChecked(selected.contains(p));
            return row;
        }
    }
}
