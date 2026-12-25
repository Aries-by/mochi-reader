package com.uc.office.reader;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Small line-icon view drawn with Canvas so the UI keeps a consistent iOS-style
 * stroke look without shipping extra vector assets.
 */
public class IconView extends View {
    public static final String BACK = "back";
    public static final String CHEVRON = "chevron";
    public static final String PLUS = "plus";
    public static final String MINUS = "minus";

    private String glyph = CHEVRON;
    private int tint = IosUi.LABEL2;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public IconView(Context context) {
        super(context);
        init();
    }

    public IconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    public IconView setGlyph(String g) {
        this.glyph = g;
        invalidate();
        return this;
    }

    public IconView setTint(int color) {
        this.tint = color;
        invalidate();
        return this;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w, h);
        float cx = w / 2f;
        float cy = h / 2f;
        paint.setColor(tint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, s * 0.095f));
        path.reset();

        if (BACK.equals(glyph)) {
            path.moveTo(cx + s * 0.10f, cy - s * 0.20f);
            path.lineTo(cx - s * 0.10f, cy);
            path.lineTo(cx + s * 0.10f, cy + s * 0.20f);
            canvas.drawPath(path, paint);
        } else if (CHEVRON.equals(glyph)) {
            path.moveTo(cx - s * 0.08f, cy - s * 0.18f);
            path.lineTo(cx + s * 0.10f, cy);
            path.lineTo(cx - s * 0.08f, cy + s * 0.18f);
            canvas.drawPath(path, paint);
        } else if (PLUS.equals(glyph)) {
            float r = s * 0.22f;
            canvas.drawLine(cx - r, cy, cx + r, cy, paint);
            canvas.drawLine(cx, cy - r, cx, cy + r, paint);
        } else if (MINUS.equals(glyph)) {
            float r = s * 0.22f;
            canvas.drawLine(cx - r, cy, cx + r, cy, paint);
        }
    }
}
