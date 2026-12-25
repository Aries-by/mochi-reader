package com.uc.office.reader;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private static final String REPO_URL = "https://github.com/Aries-by/mochi-reader";
    private static final String REPO_DISPLAY = "github.com/Aries-by/mochi-reader";
    private static final String VERSION_LABEL = "4.1.0";
    private LinearLayout recentBody;
    private TextView recentHeaderAction;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        IosUi.configure(this);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setContentView(build());
    }

    @Override
    protected void onResume() {
        super.onResume();
        IosUi.configure(this);
        refreshRecent();
    }

    private View build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(IosUi.GROUPED_BG);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        root.addView(sv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(IosUi.dp(this, 18), IosUi.dp(this, 6), IosUi.dp(this, 18), IosUi.dp(this, 34));
        sv.addView(col, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(IosUi.dp(this, 4), IosUi.dp(this, 4), IosUi.dp(this, 4), IosUi.dp(this, 8));
        col.addView(hero);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        View mark = documentMark(52);
        brandRow.addView(mark);

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(IosUi.dp(this, 12), 0, 0, 0);
        brandText.addView(IosUi.text(this, "阅读器", 30, IosUi.LABEL, 700));
        TextView sub = IosUi.text(this, "Word · Excel · PPT · PDF · TXT", 12.5f, IosUi.LABEL2, 400);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = IosUi.dp(this, 2);
        brandText.addView(sub, slp);
        brandRow.addView(brandText);
        hero.addView(brandRow);

        LinearLayout gridCard = new LinearLayout(this);
        gridCard.setOrientation(LinearLayout.VERTICAL);
        gridCard.setPadding(IosUi.dp(this, 14), IosUi.dp(this, 14), IosUi.dp(this, 14), IosUi.dp(this, 14));
        gridCard.setBackground(IosUi.rounded(IosUi.CARD, 22, this));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = IosUi.dp(this, 10);
        col.addView(gridCard, glp);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        gridCard.addView(grid);
        int cell = (getResources().getDisplayMetrics().widthPixels - IosUi.dp(this, 18) * 2
                - IosUi.dp(this, 14) * 2) / 3;
        addShortcut(grid, "文档", "W", IosUi.BLUE, cell, new Runnable() {
            @Override
            public void run() {
                openPicker("word", "application/msword");
            }
        }, true);
        addShortcut(grid, "表格", "X", IosUi.GREEN, cell, new Runnable() {
            @Override
            public void run() {
                openPicker("excel", "application/vnd.ms-excel");
            }
        }, true);
        addShortcut(grid, "演示", "P", IosUi.ORANGE, cell, new Runnable() {
            @Override
            public void run() {
                openPicker("ppt", "application/vnd.ms-powerpoint");
            }
        }, true);
        addShortcut(grid, "PDF", "PDF", IosUi.RED, cell, new Runnable() {
            @Override
            public void run() {
                openPicker("pdf", "application/pdf");
            }
        }, true);
        addShortcut(grid, "文本", "T", IosUi.TEAL, cell, new Runnable() {
            @Override
            public void run() {
                openPicker("text", "text/plain");
            }
        }, true);
        addShortcut(grid, "全部", "·", IosUi.GRAY, cell, new Runnable() {
            @Override
            public void run() {
                openPicker(null, "*/*");
            }
        }, false);

        LinearLayout recentHdr = new LinearLayout(this);
        recentHdr.setOrientation(LinearLayout.HORIZONTAL);
        recentHdr.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rhlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rhlp.topMargin = IosUi.dp(this, 18);
        rhlp.bottomMargin = IosUi.dp(this, 8);
        rhlp.leftMargin = IosUi.dp(this, 4);
        rhlp.rightMargin = IosUi.dp(this, 4);
        col.addView(recentHdr, rhlp);

        TextView recentTitle = IosUi.text(this, "最近打开", 18, IosUi.LABEL, 700);
        recentHdr.addView(recentTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        recentHeaderAction = IosUi.text(this, "", 12.5f, IosUi.TINT, 600);
        recentHeaderAction.setPadding(IosUi.dp(this, 8), IosUi.dp(this, 4), IosUi.dp(this, 8), IosUi.dp(this, 4));
        IosUi.bindPress(recentHeaderAction);
        recentHdr.addView(recentHeaderAction);

        recentBody = new LinearLayout(this);
        recentBody.setOrientation(LinearLayout.VERTICAL);
        col.addView(recentBody, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout aboutHdr = new LinearLayout(this);
        aboutHdr.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ahlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahlp.topMargin = IosUi.dp(this, 18);
        ahlp.bottomMargin = IosUi.dp(this, 8);
        ahlp.leftMargin = IosUi.dp(this, 4);
        ahlp.rightMargin = IosUi.dp(this, 4);
        col.addView(aboutHdr, ahlp);
        aboutHdr.addView(IosUi.text(this, "关于", 18, IosUi.LABEL, 700));

        LinearLayout aboutCard = buildAboutCard();
        col.addView(aboutCard, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView foot = IosUi.text(this, "本地处理 · 无账号 · 无广告", 11, IosUi.LABEL3, 400);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = IosUi.dp(this, 14);
        col.addView(foot, flp);

        return root;
    }

    private LinearLayout buildAboutCard() {
        LinearLayout card = RecentViews.groupCard(this);

        LinearLayout repoRow = new LinearLayout(this);
        repoRow.setOrientation(LinearLayout.HORIZONTAL);
        repoRow.setGravity(Gravity.CENTER_VERTICAL);
        repoRow.setPadding(IosUi.dp(this, 14), IosUi.dp(this, 12), IosUi.dp(this, 12), IosUi.dp(this, 12));
        IosUi.bindPress(repoRow);
        repoRow.setContentDescription("开源项目 " + REPO_DISPLAY);
        repoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL));
                    i.addCategory(Intent.CATEGORY_BROWSABLE);
                    startActivity(i);
                } catch (Throwable t) {
                    Toast.makeText(MainActivity.this, REPO_DISPLAY, Toast.LENGTH_LONG).show();
                }
            }
        });
        FrameLayout chip = new FrameLayout(this);
        chip.setBackground(IosUi.rounded(0xFF24292F, 8, this));
        TextView chipT = IosUi.text(this, "GitHub", 10.5f, 0xFFFFFFFF, 700);
        chipT.setGravity(Gravity.CENTER);
        chip.addView(chipT, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        repoRow.addView(chip, new LinearLayout.LayoutParams(IosUi.dp(this, 32), IosUi.dp(this, 32)));

        LinearLayout repoCol = new LinearLayout(this);
        repoCol.setOrientation(LinearLayout.VERTICAL);
        repoCol.setPadding(IosUi.dp(this, 12), 0, IosUi.dp(this, 8), 0);
        repoCol.addView(IosUi.text(this, "开源项目", 16, IosUi.LABEL, 400));
        TextView addr = IosUi.text(this, REPO_DISPLAY, 12.5f, IosUi.TINT, 400);
        addr.setPadding(0, IosUi.dp(this, 2), 0, 0);
        repoCol.addView(addr);
        repoRow.addView(repoCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        repoRow.addView(new IconView(this).setGlyph(IconView.CHEVRON).setTint(IosUi.GRAY3),
                new LinearLayout.LayoutParams(IosUi.dp(this, 16), IosUi.dp(this, 16)));
        card.addView(repoRow);

        card.addView(RecentViews.divider(this));

        LinearLayout verRow = new LinearLayout(this);
        verRow.setOrientation(LinearLayout.HORIZONTAL);
        verRow.setGravity(Gravity.CENTER_VERTICAL);
        verRow.setPadding(IosUi.dp(this, 14), IosUi.dp(this, 12), IosUi.dp(this, 14), IosUi.dp(this, 12));
        verRow.addView(IosUi.text(this, "版本", 16, IosUi.LABEL, 400),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        verRow.addView(IosUi.text(this, VERSION_LABEL + " · 本地处理 · 无账号 · 无广告", 12.5f, IosUi.LABEL2, 400));
        card.addView(verRow);
        return card;
    }

    private View documentMark(int dp) {
        FrameLayout box = new FrameLayout(this);
        box.setBackground(IosUi.rounded(IosUi.BLUE, 13, this));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(IosUi.dp(this, dp), IosUi.dp(this, dp));
        box.setLayoutParams(lp);
        LinearLayout paper = new LinearLayout(this);
        paper.setOrientation(LinearLayout.VERTICAL);
        paper.setBackground(IosUi.rounded(0xFFFFFFFF, 3, this));
        paper.setPadding(IosUi.dp(this, 4), IosUi.dp(this, 4), IosUi.dp(this, 4), IosUi.dp(this, 4));
        View l1 = new View(this);
        l1.setBackgroundColor(0xFFD7E3FB);
        View l2 = new View(this);
        l2.setBackgroundColor(0xFFD7E3FB);
        View l3 = new View(this);
        l3.setBackgroundColor(0xFFD7E3FB);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, IosUi.dp(this, 3));
        llp.topMargin = IosUi.dp(this, 3);
        paper.addView(l1, llp);
        paper.addView(l2, llp);
        paper.addView(l3, llp);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(IosUi.dp(this, dp * 0.54f), IosUi.dp(this, dp * 0.66f), Gravity.CENTER);
        box.addView(paper, plp);
        return box;
    }

    private void addShortcut(GridLayout grid, String label, String badge, int color, int cell,
                             final Runnable onClick, boolean divider) {
        LinearLayout cellBox = new LinearLayout(this);
        cellBox.setOrientation(LinearLayout.VERTICAL);
        cellBox.setGravity(Gravity.CENTER_HORIZONTAL);
        cellBox.setPadding(IosUi.dp(this, 4), IosUi.dp(this, 10), IosUi.dp(this, 4), IosUi.dp(this, 10));
        IosUi.bindPress(cellBox);
        cellBox.setContentDescription("打开" + label + "文件");
        cellBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClick.run();
            }
        });
        FrameLayout iconBox = new FrameLayout(this);
        iconBox.setBackground(IosUi.rounded(IosUi.tint(color, IosUi.isDark() ? 0x33 : 0x1A), 13, this));
        TextView badgeT = IosUi.text(this, badge, badge.length() > 2 ? 12 : 17, color, 700);
        badgeT.setGravity(Gravity.CENTER);
        iconBox.addView(badgeT, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int box = Math.min(IosUi.dp(this, 48), Math.max(IosUi.dp(this, 38), cell - IosUi.dp(this, 18)));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(box, box);
        ilp.bottomMargin = IosUi.dp(this, 6);
        cellBox.addView(iconBox, ilp);
        cellBox.addView(IosUi.text(this, label, 13, IosUi.LABEL, 500));
        GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
        glp.width = cell;
        glp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        grid.addView(cellBox, glp);
    }

    private void openPicker(String category, String mime) {
        Intent i = new Intent(this, ReaderEntryActivity.class);
        i.setAction(Intent.ACTION_VIEW);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setDataAndType(null, mime);
        if (category != null) {
            i.putExtra(ReaderEntryActivity.EXTRA_CATEGORY, category);
        }
        try {
            startActivity(i);
            overridePendingTransition(0, 0);
        } catch (Throwable t) {
            Toast.makeText(this, "无法打开文件选择器：" + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void refreshRecent() {
        if (recentBody == null) return;
        recentBody.removeAllViews();
        final List<RecentStore.Entry> list = RecentStore.load(this);
        if (list.isEmpty()) {
            LinearLayout emptyCard = RecentViews.groupCard(this);
            emptyCard.setPadding(IosUi.dp(this, 18), IosUi.dp(this, 20), IosUi.dp(this, 18), IosUi.dp(this, 20));
            TextView e = IosUi.text(this, "还没有打开过文件\n点击上方图标选择 Word / Excel / PPT / PDF / TXT", 13.5f, IosUi.LABEL2, 400);
            e.setGravity(Gravity.CENTER);
            e.setLineSpacing(IosUi.dp(this, 3), 1f);
            emptyCard.addView(e);
            recentBody.addView(emptyCard);
            recentHeaderAction.setText("");
            recentHeaderAction.setOnClickListener(null);
            return;
        }
        LinearLayout card = RecentViews.groupCard(this);
        int limit = Math.min(5, list.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) card.addView(RecentViews.divider(this));
            card.addView(RecentViews.recentRow(this, list.get(i), new Runnable() {
                @Override
                public void run() {
                    refreshRecent();
                }
            }));
        }
        recentBody.addView(card);
        if (list.size() > limit) {
            recentHeaderAction.setText("查看全部 共 " + list.size() + " 条");
            recentHeaderAction.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, RecentActivity.class));
                    overridePendingTransition(0, 0);
                }
            });
        } else {
            recentHeaderAction.setText("");
            recentHeaderAction.setOnClickListener(null);
            recentHeaderAction.setClickable(false);
            recentHeaderAction.setFocusable(false);
            recentHeaderAction.setVisibility(View.VISIBLE);
            recentHeaderAction.setOnTouchListener(null);
            recentHeaderAction.setAlpha(1f);
            recentHeaderAction.setPadding(0, 0, 0, 0);
        }
    }
}
