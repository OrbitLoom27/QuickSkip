package cn.local.quickskip;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

abstract class Page extends Activity {
    static final int INK = 0xff0f2d39, MUTE = 0xff516670, GREEN = 0xff006b5c,
            MINT = 0xff95efd2, PALE = 0xffdff4ec, WHITE = 0xffffffff;
    int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    void show(View content) {
        FrameLayout safe = new FrameLayout(this);
        safe.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        safe.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(safe);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    LinearLayout group(boolean vertical) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        if (!vertical) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void add(LinearLayout parent, View child, int space) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(space);
        parent.addView(child, p);
    }

    TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setLineSpacing(dp(2), 1f);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    Button button(String text, int bg, int color, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(color);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26006561), shape(bg, 14), null));
        b.setPadding(dp(14), dp(9), dp(14), dp(9));
        b.setMinimumHeight(dp(48));
        b.setOnClickListener(click);
        return b;
    }
}
