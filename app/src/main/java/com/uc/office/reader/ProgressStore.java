package com.uc.office.reader;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Per-document reading progress (PDF page, TXT scroll offset and font size).
 * Keyed by display name and file size so the same document keeps its place
 * even when it is copied into the app's private working directory again.
 */
public final class ProgressStore {
    private static final String PREFS = "reader_progress";

    private ProgressStore() {
    }

    private static String key(String name, long length) {
        return (name == null ? "" : name) + "|" + length;
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int getPdfPage(Context ctx, String name, long length, int def) {
        return prefs(ctx).getInt("pdf_page:" + key(name, length), def);
    }

    public static void setPdfPage(Context ctx, String name, long length, int page) {
        prefs(ctx).edit().putInt("pdf_page:" + key(name, length), Math.max(0, page)).apply();
    }

    public static int getTxtScroll(Context ctx, String name, long length) {
        return prefs(ctx).getInt("txt_scroll:" + key(name, length), 0);
    }

    public static void setTxtScroll(Context ctx, String name, long length, int y) {
        prefs(ctx).edit().putInt("txt_scroll:" + key(name, length), Math.max(0, y)).apply();
    }

    public static int getTxtFont(Context ctx, String name, long length, int def) {
        return prefs(ctx).getInt("txt_font:" + key(name, length), def);
    }

    public static void setTxtFont(Context ctx, String name, long length, int index) {
        prefs(ctx).edit().putInt("txt_font:" + key(name, length), Math.max(0, index)).apply();
    }
}
