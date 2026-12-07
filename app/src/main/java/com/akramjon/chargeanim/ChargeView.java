package com.akramjon.chargeanim;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class ChargeView extends View {
    private static final Typeface LIGHT = Typeface.create("sans-serif-light", Typeface.NORMAL);
    private static final Typeface REG = Typeface.create("sans-serif", Typeface.NORMAL);
    private static final Typeface BOLD = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final long t0 = System.currentTimeMillis();
    private int level = 0;
    private float cx, cy, r;
    private SweepGradient gMain, gInner;
    private RadialGradient glow;

    public ChargeView(Context c) { super(c); }
    void setLevel(int l) { level = l; }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        cx = w / 2f; cy = h * 0.45f; r = w * 0.2f;
        gMain = new SweepGradient(cx, cy,
            new int[]{0x007C3AED, 0x667C3AED, 0xFFB388FF, 0xFFF1E8FF},
            new float[]{0f, 0.45f, 0.8f, 0.83f});
        gInner = new SweepGradient(cx, cy,
            new int[]{0x00C4A1FF, 0x99C4A1FF, 0xFFE4D4FF},
            new float[]{0f, 0.35f, 0.55f});
        glow = new RadialGradient(cx, cy, r * 2.6f,
            new int[]{0x6E7C3AED, 0x007C3AED}, null, Shader.TileMode.CLAMP);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float t = (System.currentTimeMillis() - t0) / 1000f;
        float fade = Math.min(1f, t / 0.7f);
        float pulse = 0.5f + 0.5f * (float) Math.sin(t * 1.8f);

        p.setShader(null); p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK); p.setAlpha((int) (140 * fade));
        c.drawRect(0, 0, w, h, p);

        p.setShader(glow); p.setAlpha((int) ((150 + 80 * pulse) * fade));
        c.drawCircle(cx, cy, r * 2.6f, p);
        p.setShader(null);

        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w * 0.004f);
        p.setColor(0xFFB388FF); p.setAlpha((int) (70 * fade));
        c.drawCircle(cx, cy, r * 1.22f, p);

        float sw = w * 0.02f;
        float a1 = (t * 160f + 18f * (float) Math.sin(t * 1.4f)) % 360f;
        p.setStrokeCap(Paint.Cap.ROUND);
        oval.set(cx - r, cy - r, cx + r, cy + r);
        p.setShader(gMain);
        c.save(); c.rotate(a1, cx, cy);
        float[] ws = {sw * 4.5f, sw * 2.4f, sw};
        int[] al = {40, 90, 255};
        for (int i = 0; i < 3; i++) {
            p.setStrokeWidth(ws[i]); p.setAlpha((int) (al[i] * fade));
            c.drawArc(oval, 0, 300, false, p);
        }
        c.restore();

        float r2 = r * 0.8f;
        oval.set(cx - r2, cy - r2, cx + r2, cy + r2);
        p.setShader(gInner);
        c.save(); c.rotate(-((t * 105f) % 360f), cx, cy);
        float[] ws2 = {sw * 2.2f, sw * 0.6f};
        int[] al2 = {40, 230};
        for (int i = 0; i < 2; i++) {
            p.setStrokeWidth(ws2[i]); p.setAlpha((int) (al2[i] * fade));
            c.drawArc(oval, 0, 200, false, p);
        }
        c.restore();

        double ang = Math.toRadians(a1 + 300f);
        float hx = cx + r * (float) Math.cos(ang), hy = cy + r * (float) Math.sin(ang);
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(0xFFE9DDFF);
        p.setAlpha((int) (60 * fade)); c.drawCircle(hx, hy, sw * 2.2f, p);
        p.setAlpha((int) (255 * fade)); c.drawCircle(hx, hy, sw * 0.75f, p);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(LIGHT); p.setTextSize(w * 0.12f);
        p.setColor(Color.WHITE); p.setAlpha((int) (255 * fade));
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText(level + "%", cx, cy - (fm.ascent + fm.descent) / 2f, p);
        p.setTypeface(REG); p.setTextSize(w * 0.04f);
        p.setColor(0xFFD9C8FF); p.setAlpha((int) (230 * fade));
        c.drawText("Tez quvvatlanmoqda", cx, cy + r * 1.8f, p);
        p.setTypeface(BOLD); p.setTextSize(w * 0.05f);
        p.setColor(Color.WHITE); p.setAlpha((int) (255 * fade));
        c.drawText("MAX 69W", cx, cy + r * 1.8f + w * 0.08f, p);

        postInvalidateOnAnimation();
    }
}
