package view;

import java.awt.*;
import java.awt.geom.*;
import model.Ghost;

/**
 * 画幽灵：半圆的头、会摆动的裙边，眼睛看向移动方向。
 */
public class GhostView {
    /** 四个幽灵的颜色，和 GamePanel 里的顺序一致：红、粉、蓝、橙 */
    public static final Color[] COLORS = {new Color(0xF23B32), new Color(0xFF86C3), new Color(0x35B4F5), new Color(0xFF8A24)};
    private static final double R = 16.5;

    private final Ghost ghost;
    private final Color color;
    private final double phase;
    private final Glide glide;
    private final Glide look = new Glide(0, 0);       // 眼睛看的方向
    private final Glide spread = new Glide(0, 0);     // 几个幽灵在同一格时错开的距离

    public GhostView(Ghost ghost, int index) {
        this.ghost = ghost;
        this.color = COLORS[index % COLORS.length];
        this.phase = index * 1.7;
        this.glide = new Glide(PacmanView.centerX(ghost.col), PacmanView.centerY(ghost.row));
    }

    /** 幽灵走了一格之后调用，让画面平滑地跟过去。 */
    public void follow(double now, double ms) {
        glide.moveTo(PacmanView.centerX(ghost.col), PacmanView.centerY(ghost.row), now, ms);
        look.moveTo(ghost.dirCol, ghost.dirRow, now, 120);
    }

    public void spreadTo(double dx, double dy, double now) {
        spread.moveTo(dx, dy, now, 200);
    }

    public double x(double now) { return glide.x(now) + spread.x(now); }
    public double y(double now) { return glide.y(now) + spread.y(now); }

    public void drawShadow(Graphics2D g, double now, double opacity) {
        if (opacity <= 0) return;
        g.setColor(new Color(0, 0, 0, (int) (100 * Math.min(1, opacity))));
        g.fill(new Ellipse2D.Double(x(now) - R * 0.9, y(now) + R * 0.42, R * 1.8, R * 0.74));
    }

    public void draw(Graphics2D g, double now, double opacity) {
        if (opacity <= 0) return;
        Composite old = g.getComposite();
        if (opacity < 1) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) opacity));
        double bob = Math.sin(now / 210 + phase) * 1.2;
        paint(g, x(now), y(now), R, bob, now / 95 + phase, look.x(now), look.y(now), color);
        g.setComposite(old);
    }

    private static void paint(Graphics2D g, double x, double y, double r, double bob, double wave,
                              double lookX, double lookY, Color color) {
        AffineTransform old = g.getTransform();
        g.translate(x, y + bob - 1);

        // 轮廓：上半部分是半圆，下边缘是正弦波，波形随时间左右流动
        Path2D body = new Path2D.Double();
        body.moveTo(-r, 0);
        body.append(new Arc2D.Double(-r, -r, r * 2, r * 2, 180, -180, Arc2D.OPEN), true);
        double bottom = r * 0.88;
        body.lineTo(r, bottom);
        for (int i = 1; i <= 32; i++) {
            double t = i / 32.0;
            double edge = Math.min(1, Math.min(t, 1 - t) * 8);
            body.lineTo(r - 2 * r * t, bottom + Math.sin(t * Math.PI * 6 + wave) * r * 0.13 * edge);
        }
        body.closePath();

        g.setPaint(new RadialGradientPaint(new Point2D.Double(-r * 0.35, -r * 0.5), (float) (r * 2.1),
                new float[]{0f, 0.35f, 1f},
                new Color[]{Theme.mix(color, Color.WHITE, 0.62), color, Theme.mix(color, new Color(0x14051F), 0.55)}));
        g.fill(body);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(-r * 0.42, -r * 0.58), (float) (r * 0.4),
                new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 170), new Color(255, 255, 255, 0)}));
        g.fill(body);

        for (int side = -1; side <= 1; side += 2) {
            double ex = side * r * 0.38 + lookX * r * 0.12, ey = -r * 0.16 + lookY * r * 0.12;
            double w = r * 0.27, h = r * 0.35;
            g.setColor(Theme.alpha(Theme.mix(color, Color.BLACK, 0.55), 0.45));
            g.fill(new Ellipse2D.Double(ex - w - 0.8, ey - h, w * 2 + 1.6, h * 2 + 1.6));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(ex - w, ey - h, w * 2, h * 2));
            double pr = r * 0.155, px = ex + lookX * r * 0.13, py = ey + lookY * r * 0.19;
            g.setColor(new Color(0x17288F));
            g.fill(new Ellipse2D.Double(px - pr, py - pr, pr * 2, pr * 2));
            g.setColor(new Color(255, 255, 255, 220));
            g.fill(new Ellipse2D.Double(px - pr * 0.2, py - pr * 0.75, pr * 0.7, pr * 0.7));
        }
        g.setTransform(old);
    }
}
