package com.uc.office.reader;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Full "recently opened" history with simple pagination (15 rows per page),
 * keeping the home screen clean even when hundreds of documents are recorded.
 */
public class RecentActivity extends Activity {
    private static final int PAGE_SIZE = 15;
    private int page = 1;
    private List<RecentStore.Entry> all;
    private LinearLayout listBox;
    private TextView subtitle;
    private TextView pager;
    private TextView pagerPrev;
    private TextView pagerNext;
    private FrameLayout emptyBox;
    private LinearLayout scrollHost;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        IosUi.configure(this);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setContentView(build());
        load();
    }

    private View build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(IosUi.GROUPED_BG);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(IosUi.dp(this, 20), IosUi.dp(this, 12), IosUi.dp(this, 20), IosUi.dp(this, 8));
        root.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, IosUi.dp(this, 44));
        blp.topMargin = IosUi.dp(this, 6);
        col.addView(bar, blp);

        LinearLayout navChip = new LinearLayout(this);
        navChip.setGravity(Gravity.CENTER);
        navChip.setBackground(IosUi.rounded(IosUi.CARD, 16, this));
        IosUi.bindPress(navChip);
        IconView back = new IconView(this).setGlyph(IconView.BACK).setTint(IosUi.TINT);
        navChip.addView(back, new LinearLayout.LayoutParams(IosUi.dp(this, 20), IosUi.dp(this, 20)));
        navChip.setContentDescription("返回");
        navChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                overridePendingTransition(0, 0);
            }
        });
        bar.addView(navChip, new LinearLayout.LayoutParams(IosUi.dp(this, 34), IosUi.dp(this, 34)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(IosUi.dp(this, 14), 0, 0, 0);
        titleBox.addView(IosUi.text(this, "最近打开", 28, IosUi.LABEL, 700));
        bar.addView(titleBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView clear = IosUi.text(this, "清空", 14, IosUi.RED, 600);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(IosUi.dp(this, 14), IosUi.dp(this, 8), IosUi.dp(this, 14), IosUi.dp(this, 8));
        clear.setBackground(IosUi.rounded(IosUi.CARD, 16, this));
        IosUi.bindPress(clear);
        clear.setContentDescription("清空最近打开");
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (all == null || all.isEmpty()) return;
                RecentStore.clear(RecentActivity.this);
                page = 1;
                load();
                Toast.makeText(RecentActivity.this, "最近打开已清空", Toast.LENGTH_SHORT).show();
            }
        });
        bar.addView(clear);

        subtitle = IosUi.text(this, "", 12.5f, IosUi.LABEL2, 400);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.leftMargin = IosUi.dp(this, 2);
        stlp.topMargin = IosUi.dp(this, 4);
        col.addView(subtitle, stlp);

        scrollHost = new LinearLayout(this);
        scrollHost.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        shlp.topMargin = IosUi.dp(this, 10);
        col.addView(scrollHost, shlp);

        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        int padV = IosUi.dp(this, 30);
        listBox.setPadding(0, IosUi.dp(this, 4), 0, padV);
        scrollView.addView(listBox, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scrollHost.addView(scrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        emptyBox = new FrameLayout(this);
        TextView et = IosUi.text(this, "还没有打开过文件", 16, IosUi.LABEL2, 400);
        et.setGravity(Gravity.CENTER);
        emptyBox.addView(et, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        elp.topMargin = IosUi.dp(this, 10);
        scrollHost.addView(emptyBox, elp);

        LinearLayout pagerBar = new LinearLayout(this);
        pagerBar.setOrientation(LinearLayout.HORIZONTAL);
        pagerBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, IosUi.dp(this, 38));
        plp.bottomMargin = IosUi.dp(this, 4);
        col.addView(pagerBar, plp);

        pagerPrev = pagerButton("‹");
        pagerPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (page > 1) {
                    page--;
                    renderPage();
                }
            }
        });
        pagerBar.addView(pagerPrev);

        pager = IosUi.text(this, "", 15, IosUi.LABEL, 600);
        pager.setGravity(Gravity.CENTER);
        pager.setPadding(IosUi.dp(this, 14), 0, IosUi.dp(this, 14), 0);
        pagerBar.addView(pager);

        pagerNext = pagerButton("›");
        pagerNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (all != null && page < maxPage()) {
                    page++;
                    renderPage();
                }
            }
        });
        pagerBar.addView(pagerNext);

        return root;
    }

    private TextView pagerButton(String s) {
        TextView b = IosUi.text(this, s, 18, IosUi.TINT, 600);
        b.setGravity(Gravity.CENTER);
        b.setBackground(IosUi.rounded(IosUi.CARD, 13, this));
        IosUi.bindPress(b);
        b.setContentDescription("‹".equals(s) ? "上一页" : "下一页");
        b.setLayoutParams(new LinearLayout.LayoutParams(IosUi.dp(this, 36), IosUi.dp(this, 36)));
        return b;
    }

    private int maxPage() {
        if (all == null || all.isEmpty()) return 1;
        return Math.max(1, (all.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private void load() {
        all = RecentStore.load(this);
        if (page > maxPage()) page = maxPage();
        if (page < 1) page = 1;
        renderPage();
    }

    private void renderPage() {
        listBox.removeAllViews();
        int total = all == null ? 0 : all.size();
        boolean empty = total == 0;
        scrollView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyBox.setVisibility(empty ? View.VISIBLE : View.GONE);
        pager.setVisibility(empty ? View.GONE : View.VISIBLE);
        pagerPrev.setVisibility(empty ? View.GONE : View.VISIBLE);
        pagerNext.setVisibility(empty ? View.GONE : View.VISIBLE);
        subtitle.setText(empty ? "暂无记录" : "共 " + total + " 条 · 长按可移除单条记录");
        if (empty) return;

        LinearLayout card = RecentViews.groupCard(this);
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(total, start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            final RecentStore.Entry e = all.get(i);
            if (i > start) card.addView(RecentViews.divider(this));
            card.addView(RecentViews.recentRow(this, e, new Runnable() {
                @Override
                public void run() {
                    load();
                }
            }));
        }
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listBox.addView(card, clp);

        int mp = maxPage();
        pager.setText("第 " + page + " / " + mp + " 页 · 共 " + total + " 条");
        boolean hasPrev = page > 1;
        boolean hasNext = page < mp;
        pagerPrev.setAlpha(hasPrev ? 1f : 0.28f);
        pagerNext.setAlpha(hasNext ? 1f : 0.28f);
        scrollView.post(new Runnable() {
            @Override
            public void run() {
                scrollView.scrollTo(0, 0);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(0, 0);
    }
}
