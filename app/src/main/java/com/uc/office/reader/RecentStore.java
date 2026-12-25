package com.uc.office.reader;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.TextUtils;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Local "recently opened" store shared by the home screen, the full recent list and
 * the external-file entry point. Records are kept in most-recent-first order,
 * de-duplicated by uri and capped at {@link #MAX_ENTRIES}; the full list is paged
 * by {@link RecentActivity}.
 */
public final class RecentStore {
    private static final String PREFS = "local_reader";
    private static final String KEY = "recent";
    private static final String RECORD_SEP = "\u0001";
    public static final int MAX_ENTRIES = 200;

    private RecentStore() {
    }

    public static final class Entry {
        public final String uri;
        public final String name;
        public final String cat;
        public final String mime;
        public final long time;

        Entry(String uri, String name, String cat, String mime, long time) {
            this.uri = uri;
            this.name = name;
            this.cat = cat;
            this.mime = mime;
            this.time = time;
        }
    }

    public static synchronized List<Entry> load(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY, "");
        List<Entry> out = new ArrayList<Entry>();
        if (TextUtils.isEmpty(raw)) {
            return out;
        }
        String[] recs = raw.split(RECORD_SEP);
        for (String r : recs) {
            if (TextUtils.isEmpty(r)) {
                continue;
            }
            String[] p = r.split("\n", -1);
            if (p.length < 4 || TextUtils.isEmpty(p[0])) {
                continue;
            }
            String uri = p[0];
            String name = p[1];
            String cat = p[2];
            String mime = p[3];
            long time = 0;
            if (p.length >= 5) {
                try {
                    time = Long.parseLong(p[4]);
                } catch (Throwable ignored) {
                }
            }
            if (isVideoRecord(name, cat, mime)) {
                continue;
            }
            if (TextUtils.isEmpty(name)) {
                name = nameFromUri(uri);
            }
            cat = normalizeCat(cat, name, mime);
            boolean dup = false;
            for (Entry e : out) {
                if (uri.equals(e.uri)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                out.add(new Entry(uri, name, cat, mime == null ? "" : mime, time));
            }
            if (out.size() >= MAX_ENTRIES) {
                break;
            }
        }
        return out;
    }

    public static synchronized void record(Context ctx, Uri uri, String name, String cat, String mime) {
        if (ctx == null || uri == null) {
            return;
        }
        String uriStr = uri.toString();
        if (TextUtils.isEmpty(uriStr)) {
            return;
        }
        String safeName = safe(name);
        if (TextUtils.isEmpty(safeName)) {
            safeName = nameFromUri(uriStr);
        }
        String safeMime = mime == null ? "" : safe(mime);
        if (isVideoRecord(safeName, cat, safeMime)) {
            return;
        }
        String normalized = normalizeCat(cat, safeName, safeMime);
        List<Entry> list = load(ctx);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (uriStr.equals(list.get(i).uri)) {
                list.remove(i);
            }
        }
        list.add(0, new Entry(uriStr, safeName, normalized, safeMime, System.currentTimeMillis()));
        while (list.size() > MAX_ENTRIES) {
            list.remove(list.size() - 1);
        }
        save(ctx, list);
    }

    public static synchronized void remove(Context ctx, String uriStr) {
        if (ctx == null || TextUtils.isEmpty(uriStr)) {
            return;
        }
        List<Entry> list = load(ctx);
        boolean changed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (uriStr.equals(list.get(i).uri)) {
                list.remove(i);
                changed = true;
            }
        }
        if (changed) {
            save(ctx, list);
        }
    }

    public static synchronized void clear(Context ctx) {
        if (ctx == null) {
            return;
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply();
    }

    private static void save(Context ctx, List<Entry> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            if (i > 0) {
                sb.append(RECORD_SEP);
            }
            sb.append(safe(e.uri)).append('\n')
                    .append(safe(e.name)).append('\n')
                    .append(safe(e.cat)).append('\n')
                    .append(safe(e.mime)).append('\n')
                    .append(e.time);
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, sb.toString()).apply();
    }

    public static boolean exists(Entry e) {
        if (e == null || TextUtils.isEmpty(e.uri)) {
            return false;
        }
        Uri uri = Uri.parse(e.uri);
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            String path = uri.getPath();
            if (TextUtils.isEmpty(path)) {
                return false;
            }
            File f = new File(path);
            return f.exists() && f.isFile() && f.canRead();
        }
        return true;
    }

    public static String normalizeCat(String cat, String name, String mime) {
        String ext = extensionOf(name);
        if ("pdf".equals(ext)) {
            return "pdf";
        }
        if ("txt".equals(ext) || "text".equals(ext) || "log".equals(ext)) {
            return "text";
        }
        if ("xls".equals(ext) || "xlsx".equals(ext) || "xlsm".equals(ext) || "xlt".equals(ext)
                || "xltx".equals(ext) || "xltm".equals(ext) || "csv".equals(ext)) {
            return "excel";
        }
        if ("ppt".equals(ext) || "pptx".equals(ext) || "pptm".equals(ext) || "pot".equals(ext)
                || "potx".equals(ext) || "potm".equals(ext) || "pps".equals(ext)
                || "ppsx".equals(ext) || "ppsm".equals(ext)) {
            return "ppt";
        }
        if ("doc".equals(ext) || "docx".equals(ext) || "docm".equals(ext) || "dot".equals(ext)
                || "dotx".equals(ext) || "dotm".equals(ext) || "rtf".equals(ext)) {
            return "word";
        }
        String c = cat == null ? "" : cat;
        if ("pdf".equals(c) || "text".equals(c) || "excel".equals(c) || "ppt".equals(c) || "word".equals(c)) {
            return c;
        }
        String m = mime == null ? "" : mime.toLowerCase();
        if (m.equals("application/pdf")) {
            return "pdf";
        }
        if (m.startsWith("text/plain") || m.equals("text/txt")) {
            return "text";
        }
        if (m.contains("spreadsheet") || m.contains("ms-excel") || m.contains("msexcel") || m.contains("text/csv")) {
            return "excel";
        }
        if (m.contains("presentation") || m.contains("powerpoint")) {
            return "ppt";
        }
        if (m.contains("word") || m.contains("rtf")) {
            return "word";
        }
        return "office";
    }

    public static String typeLabel(String cat, String name, String mime) {
        String c = normalizeCat(cat, name, mime);
        if ("word".equals(c)) {
            return "Word 文档";
        }
        if ("excel".equals(c)) {
            return "Excel 表格";
        }
        if ("ppt".equals(c)) {
            return "PPT 演示";
        }
        if ("pdf".equals(c)) {
            return "PDF 文档";
        }
        if ("text".equals(c)) {
            return "TXT 文本";
        }
        return "文档";
    }

    public static String badgeForCat(String cat, String name, String mime) {
        String c = normalizeCat(cat, name, mime);
        if ("word".equals(c)) return "W";
        if ("excel".equals(c)) return "X";
        if ("ppt".equals(c)) return "P";
        if ("pdf".equals(c)) return "PDF";
        if ("text".equals(c)) return "T";
        return "·";
    }

    public static String subtitle(Entry e) {
        String label = typeLabel(e.cat, e.name, e.mime);
        String t = formatTime(e.time);
        return TextUtils.isEmpty(t) ? label : label + " · " + t;
    }

    public static String formatTime(long ts) {
        if (ts <= 0) {
            return "";
        }
        Calendar now = Calendar.getInstance();
        Calendar then = Calendar.getInstance();
        then.setTime(new Date(ts));
        boolean sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
                && now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR);
        Calendar y = (Calendar) now.clone();
        y.add(Calendar.DAY_OF_YEAR, -1);
        boolean yesterday = y.get(Calendar.YEAR) == then.get(Calendar.YEAR)
                && y.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR);
        String hm = new SimpleDateFormat("HH:mm", Locale.CHINA).format(new Date(ts));
        if (sameDay) {
            return "今天 " + hm;
        }
        if (yesterday) {
            return "昨天 " + hm;
        }
        if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR)) {
            return new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).format(new Date(ts));
        }
        return new SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(new Date(ts));
    }

    private static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        if (dot < 0 || dot == lower.length() - 1) {
            return "";
        }
        return lower.substring(dot + 1);
    }

    private static String nameFromUri(String uri) {
        if (TextUtils.isEmpty(uri)) {
            return "文档";
        }
        String last = Uri.parse(uri).getLastPathSegment();
        if (TextUtils.isEmpty(last)) {
            return uri;
        }
        int slash = last.lastIndexOf('/');
        if (slash >= 0 && slash < last.length() - 1) {
            last = last.substring(slash + 1);
        }
        int colon = last.lastIndexOf(':');
        if (colon >= 0 && colon < last.length() - 1) {
            last = last.substring(colon + 1);
        }
        return last;
    }

    private static String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('\n', ' ').replace('\u0001', ' ');
    }

    private static boolean isVideoRecord(String name, String cat, String mime) {
        if ("video".equals(cat)) {
            return true;
        }
        if (mime != null && mime.toLowerCase(Locale.ROOT).startsWith("video/")) {
            return true;
        }
        String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp")
                || lower.endsWith(".mov") || lower.endsWith(".avi") || lower.endsWith(".m4v") || lower.endsWith(".flv")
                || lower.endsWith(".wmv") || lower.endsWith(".rmvb") || lower.endsWith(".mpg") || lower.endsWith(".mpeg");
    }
}
