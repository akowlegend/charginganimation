package com.akramjon.chargeanim;
import android.content.Context;
import android.graphics.*;
import android.view.View;
public class ChargeView extends View {
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    int level = 0;
    long t0 = System.currentTimeMillis();
    static final float[] BOLT = {0.15f,-0.5f, -0.25f,0.05f, 0f,0.05f, -0.15f,0.5f, 0.25f,-0.1f, 0f,-0.1f};
    public ChargeView(Context c) { super(c); }
    void setLevel(int l) { level = l; }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2, cy = h * 0.42f;
        float t = (System.currentTimeMillis() - t0) / 1000f;
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h, 0xFF050B1A, 0xFF0B2A3F, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p); p.setShader(null);
        float bw = w * 0.28f, bh = bw * 1.7f;
        // pulse rings
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4);
        for (int i = 0; i < 3; i++) {
            float f = ((t / 2.4f) + i / 3f) % 1f;
            p.setColor(Color.argb((int) (170 * (1 - f)), 0, 229, 160));
            c.drawCircle(cx, cy, bw * 0.8f + w * 0.4f * f, p);
        }
        RectF body = new RectF(cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFFCFEFFF);
        c.drawRoundRect(cx - bw * 0.2f, body.top - bw * 0.1f, cx + bw * 0.2f, body.top + 6, 8, 8, p);
        Path clip = new Path(); clip.addRoundRect(body, bw * 0.18f, bw * 0.18f, Path.Direction.CW);
        c.save(); c.clipPath(clip);
        p.setColor(0x22FFFFFF); c.drawRect(body, p);
        float top = body.bottom - bh * Math.max(level, 8) / 100f;
        Path wv = new Path(); wv.moveTo(body.left, body.bottom); wv.lineTo(body.left, top);
        for (float x = 0; x <= bw; x += 6)
            wv.lineTo(body.left + x, top + (float) Math.sin(x / bw * 9.42 + t * 3) * bh * 0.015f);
        wv.lineTo(body.right, body.bottom); wv.close();
        p.setColor(0xFF00E5A0); c.drawPath(wv, p);
        c.restore();
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7); p.setColor(0xFFCFEFFF);
        c.drawRoundRect(body, bw * 0.18f, bw * 0.18f, p);
        // bolt
        float s = bw * 0.8f * (1 + 0.06f * (float) Math.sin(t * 4));
        Path b = new Path();
        for (int i = 0; i < 6; i++) {
            float x = cx + BOLT[i * 2] * s, y = cy + BOLT[i * 2 + 1] * s;
            if (i == 0) b.moveTo(x, y); else b.lineTo(x, y);
        }
        b.close(); p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); c.drawPath(b, p);
        // texts
        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(Color.WHITE); p.setTextSize(w * 0.14f); p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText(level + "%", cx, body.bottom + h * 0.09f, p);
        p.setTextSize(w * 0.05f); p.setTypeface(Typeface.DEFAULT); p.setColor(0xFFBFE9FF);
        int dots = (int) (t * 2) % 4; String d = "...".substring(0, dots);
        c.drawText("Tez quvvatlanmoqda" + d, cx, body.bottom + h * 0.14f, p);
        p.setColor(0xFF00E5A0); p.setTextSize(w * 0.065f); p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("MAX 69W", cx, body.bottom + h * 0.2f, p);
        postInvalidateOnAnimation();
    }
}
