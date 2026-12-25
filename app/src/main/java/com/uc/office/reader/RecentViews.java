package com.uc.office.reader;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Shared iOS-style views for the recent list on the home screen and the paged list. */
public final class RecentViews {
    private RecentViews() {
    }

    public static LinearLayout groupCard(Activity a) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(IosUi.rounded(IosUi.CARD, 22, a));
        card.setClipToOutline(true);
        return card;
    }

    public static View divider(Activity a) {
        View v = new View(a);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, IosUi.dp(a, 0.5f)));
        lp.leftMargin = IosUi.dp(a, 58);
        lp.rightMargin = IosUi.dp(a, 16);
        v.setLayoutParams(lp);
        v.setBackgroundColor(IosUi.SEPARATOR);
        return v;
    }

    public static FrameLayout iconChip(Activity a, String badgeText, int color) {
        FrameLayout chip = new FrameLayout(a);
        chip.setBackground(IosUi.rounded(color, 8, a));
        TextView b = IosUi.text(a, badgeText, badgeText.length() > 2 ? 10.5f : 14, 0xFFFFFFFF, 700);
        b.setGravity(Gravity.CENTER);
        chip.addView(b, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return chip;
    }

    public static int colorForCat(String cat, String name, String mime) {
        String c = RecentStore.normalizeCat(cat, name, mime);
        if ("word".equals(c)) return IosUi.BLUE;
        if ("excel".equals(c)) return IosUi.GREEN;
        if ("ppt".equals(c)) return IosUi.ORANGE;
        if ("pdf".equals(c)) return IosUi.RED;
        if ("text".equals(c)) return IosUi.TEAL;
        return IosUi.GRAY;
    }

    public static View recentRow(final Activity a, final RecentStore.Entry e,
                                 final Runnable afterDelete) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(IosUi.dp(a, 14), IosUi.dp(a, 10), IosUi.dp(a, 12), IosUi.dp(a, 10));
        row.setMinimumHeight(IosUi.dp(a, 56));
        IosUi.bindPress(row);

        String label = RecentStore.typeLabel(e.cat, e.name, e.mime);
        String badge = RecentStore.badgeForCat(e.cat, e.name, e.mime);
        int color = colorForCat(e.cat, e.name, e.mime);
        row.addView(iconChip(a, badge, color), new LinearLayout.LayoutParams(IosUi.dp(a, 30), IosUi.dp(a, 30)));

        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(IosUi.dp(a, 14), 0, IosUi.dp(a, 8), 0);
        TextView t = IosUi.text(a, e.name, 16, IosUi.LABEL, 400);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        col.addView(t);
        TextView sub = IosUi.text(a, RecentStore.subtitle(e), 12.5f, IosUi.LABEL2, 400);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = IosUi.dp(a, 2);
        col.addView(sub, slp);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        IconView chev = new IconView(a).setGlyph(IconView.CHEVRON).setTint(IosUi.GRAY3);
        row.addView(chev, new LinearLayout.LayoutParams(IosUi.dp(a, 16), IosUi.dp(a, 16)));
        row.setContentDescription(e.name + "，" + label);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(a, e);
            }
        });
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                RecentStore.remove(a, e.uri);
                Toast.makeText(a, "已移除：" + e.name, Toast.LENGTH_SHORT).show();
                if (afterDelete != null) {
                    afterDelete.run();
                }
                return true;
            }
        });
        return row;
    }

    public static boolean open(Activity a, RecentStore.Entry e) {
        if (!RecentStore.exists(e)) {
            RecentStore.remove(a, e.uri);
            Toast.makeText(a, "文件已不存在，已从最近打开移除", Toast.LENGTH_LONG).show();
            return false;
        }
        Uri uri = Uri.parse(e.uri);
        Intent i = new Intent(a, ReaderEntryActivity.class);
        i.setAction(Intent.ACTION_VIEW);
        String mime = TextUtils.isEmpty(e.mime) ? "*/*" : e.mime;
        i.setDataAndType(uri, mime);
        i.putExtra(ReaderEntryActivity.EXTRA_CATEGORY, e.cat);
        i.putExtra(ReaderEntryActivity.EXTRA_DISPLAY_NAME, e.name);
        i.putExtra(ReaderEntryActivity.EXTRA_FROM_RECENT, true);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            a.startActivity(i);
            a.overridePendingTransition(0, 0);
            return true;
        } catch (Throwable t) {
            Toast.makeText(a, "无法启动阅读器：" + t.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
