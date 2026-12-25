package com.uc.office.reader;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

/**
 * iOS appearance tokens following the Mochi Compose iOS theme (ui.feice.mochi.ios):
 * system grouped background, grouped cards, semantic labels, system blue tint and
 * document icon colors. Both the light and the dark iOS palettes are supported and
 * follow the system dark-mode setting.
 */
public final class IosUi {
    private IosUi() {
    }

    public static int GROUPED_BG = 0xFFF2F2F7;
    public static int CARD = 0xFFFFFFFF;
    public static int LABEL = 0xFF000000;
    public static int LABEL2 = 0x993C3C43;
    public static int LABEL3 = 0x4D3C3C43;
    public static int SEPARATOR = 0x4A3C3C43;
    public static int TINT = 0xFF007AFF;
    public static int GRAY = 0xFF8E8E93;
    public static int GRAY3 = 0xFFC7C7CC;
    public static int GRAY4 = 0xFFD1D1D6;
    public static int GRAY5 = 0xFFE5E5EA;
    public static int GRAY6 = 0xFFF2F2F7;
    public static int FILL = 0x1F767680;
    public static int FILL_STRONG = 0x28787880;
    public static int RED = 0xFFFF3B30;
    public static int ORANGE = 0xFFFF9500;
    public static int GREEN = 0xFF34C759;
    public static int BLUE = 0xFF007AFF;
    public static int INDIGO = 0xFF5856D6;
    public static int TEAL = 0xFF30B0C7;
    public static int CARD_STROKE = 0x14000000;

    private static boolean dark = false;

    /** Applies the iOS light or dark palette from the current system configuration. */
    public static void configure(Context c) {
        boolean night;
        if (c == null) {
            night = false;
        } else {
            int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            night = mode == Configuration.UI_MODE_NIGHT_YES;
        }
        dark = night;
        if (night) {
            GROUPED_BG = 0xFF000000;
            CARD = 0xFF1C1C1E;
            LABEL = 0xFFFFFFFF;
            LABEL2 = 0x99EBEBF5;
            LABEL3 = 0x4DEBEBF5;
            SEPARATOR = 0x5C545458;
            TINT = 0xFF0A84FF;
            GRAY = 0xFF8E8E93;
            GRAY3 = 0xFF48484A;
            GRAY4 = 0xFF3A3A3C;
            GRAY5 = 0xFF2C2C2E;
            GRAY6 = 0xFF2C2C2E;
            FILL = 0x26767680;
            FILL_STRONG = 0x33787880;
            RED = 0xFFFF453A;
            ORANGE = 0xFFFF9F0A;
            GREEN = 0xFF30D158;
            BLUE = 0xFF0A84FF;
            INDIGO = 0xFF5E5CE6;
            TEAL = 0xFF40C8E0;
            CARD_STROKE = 0x26FFFFFF;
        } else {
            GROUPED_BG = 0xFFF2F2F7;
            CARD = 0xFFFFFFFF;
            LABEL = 0xFF000000;
            LABEL2 = 0x993C3C43;
            LABEL3 = 0x4D3C3C43;
            SEPARATOR = 0x4A3C3C43;
            TINT = 0xFF007AFF;
            GRAY = 0xFF8E8E93;
            GRAY3 = 0xFFC7C7CC;
            GRAY4 = 0xFFD1D1D6;
            GRAY5 = 0xFFE5E5EA;
            GRAY6 = 0xFFF2F2F7;
            FILL = 0x1F767680;
            FILL_STRONG = 0x28787880;
            RED = 0xFFFF3B30;
            ORANGE = 0xFFFF9500;
            GREEN = 0xFF34C759;
            BLUE = 0xFF007AFF;
            INDIGO = 0xFF5856D6;
            TEAL = 0xFF30B0C7;
            CARD_STROKE = 0x14000000;
        }
    }

    public static boolean isDark() {
        return dark;
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable rounded(int fill, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable roundedStroke(int fill, float radiusDp, int strokeColor, float strokeDp, Context c) {
        GradientDrawable g = rounded(fill, radiusDp, c);
        g.setStroke(Math.max(1, dp(c, strokeDp)), strokeColor);
        return g;
    }

    public static GradientDrawable circle(int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        return g;
    }

    public static void styleBars(Activity a, int color) {
        Window w = a.getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        w.setStatusBarColor(color);
        w.setNavigationBarColor(color);
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = 0;
            if (!dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            w.getDecorView().setSystemUiVisibility(flags);
        }
    }

    public static TextView text(Context c, String s, float sp, int color, int weight) {
        TextView tv = new TextView(c);
        tv.setText(s);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        Typeface tf;
        if (weight >= 700) {
            tf = Typeface.create("sans-serif", Typeface.BOLD);
        } else if (weight >= 600) {
            tf = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        } else {
            tf = Typeface.create("sans-serif", Typeface.NORMAL);
        }
        tv.setTypeface(tf);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    /** iOS list-row press highlight: dims while pressed. */
    public static void bindPress(final View v) {
        v.setClickable(true);
        v.setFocusable(true);
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    view.setAlpha(0.55f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    view.setAlpha(1f);
                }
                return false;
            }
        });
    }

    public static int tint(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
