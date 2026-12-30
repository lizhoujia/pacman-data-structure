package view;

import java.awt.*;
import java.awt.geom.*;
import model.Map;
import model.Pacman;

/**
 * 画吃豆人。嘴始终朝向前进方向，走到两格中间时张得最大，碰到豆子的瞬间合上。
 */
public class PacmanView {
    private static final double R = 17.5;
    private static final double TURN_MS = 110;

    private final Glide glide;
    // 朝向用角度表示：0 右，90 上，180 左，270 下。side 表示眼睛在嘴的哪一侧：1 逆时针一侧，-1 顺时针一侧
    private double angle = 0, oldAngle = 0, turnStart = -1000;
    private int side = 1, oldSide = 1;
    private double bumpStart = -1000;
    private int dirRow = 0, dirCol = 1;

    public PacmanView(Pacman pacman) {
        glide = new Glide(centerX(pacman.getCol()), centerY(pacman.getRow()));
    }

    static double centerX(int col) { return (col + 0.5) * Map.TILE_SIZE; }
    static double centerY(int row) { return (row + 0.5) * Map.TILE_SIZE; }

    /**
     * 转向。左右走时眼睛必须在上方；上下走时保持原来那一侧，这样转弯时嘴不会扫过眼睛。
     */
    public void face(int dRow, int dCol, double now) {
        if (dRow == 0 && dCol == 0) return;
        if (dRow == dirRow && dCol == dirCol) return;
        oldAngle = angle;
        oldSide = side;
        boolean reverse = dRow == -dirRow && dCol == -dirCol;
        dirRow = dRow;
        dirCol = dCol;
        angle = dCol > 0 ? 0 : dRow < 0 ? 90 : dCol < 0 ? 180 : 270;
        if (dRow == 0) side = dCol;
        else if (reverse) side = -side;
        turnStart = now;
    }

    public void moveTo(int row, int col, double now, double ms) {
        glide.moveTo(centerX(col), centerY(row), now, ms);
    }

    /** 前面是墙：往前顶一下再弹回来，提示这边走不通。 */
    public void bump(double now) {
        if (now - bumpStart > 160) bumpStart = now;
    }

    private double bumpOffset(double now) {
        double k = (now - bumpStart) / 160;
        return k < 0 || k > 1 ? 0 : 4 * Math.sin(Math.PI * k);
    }

    public double x(double now) { return glide.x(now) + dirCol * bumpOffset(now); }
    public double y(double now) { return glide.y(now) + dirRow * bumpOffset(now); }
    public double arriveTime() { return glide.endTime(); }

    public void drawShadow(Graphics2D g, double now) {
        g.setColor(new Color(0, 0, 0, 100));
        g.fill(new Ellipse2D.Double(x(now) - R * 0.92, y(now) + R * 0.20, R * 1.84, R * 0.92));
    }

    /** death：0 表示正常，0 到 1 是被抓住后的消失过程。 */
    public void draw(Graphics2D g, double now, double death) {
        double p = glide.progress(now);
        double mouth = p < 1 ? 5 + 43 * Math.sin(Math.PI * p) : 20 + 5 * Math.sin(now / 260);
        double k = Math.max(0, Math.min(1, (now - turnStart) / TURN_MS));
        k = k * k * (3 - 2 * k);
        double diff = (((angle - oldAngle) % 360) + 540) % 360 - 180;
        double dir, eyeAngle, eyeOpen = 1;
        if (Math.abs(diff) > 170) {
            // 掉头：嘴在原来一侧合上，再从另一侧张开，眼睛只移动一点点
            mouth *= Math.abs(Math.cos(Math.PI * k));
            dir = k < 0.5 ? oldAngle : angle;
            double from = oldAngle + oldSide * 79, to = angle + side * 79;
            eyeAngle = from + ((((to - from) % 360) + 540) % 360 - 180) * k;
        } else {
            // 转弯：整个身体一起转；眼睛需要换到另一侧时，转到一半眨一下眼
            dir = oldAngle + diff * k;
            eyeAngle = dir + (k < 0.5 ? oldSide : side) * 79;
            if (side != oldSide) eyeOpen = Math.abs(Math.cos(Math.PI * k));
        }
        if (death > 0) mouth = 20 + 160 * Math.min(1, death * 1.25);
        paint(g, x(now), y(now), R, dir, mouth, eyeAngle, death > 0.12 ? 0 : eyeOpen);
    }

    /** 朝右的静态小图标，用在标题和窗口图标上。 */
    public static void icon(Graphics2D g, double x, double y, double r) {
        paint(g, x, y, r, 0, 34, 79, 1);
    }

    private static void paint(Graphics2D g, double x, double y, double r, double angle, double mouth, double eyeAngle, double eyeOpen) {
        if (mouth > 179.5) return;
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        // 身体：左上受光，边缘偏橙，看起来是一个球
        g.setPaint(new RadialGradientPaint(new Point2D.Double(-r * 0.32, -r * 0.42), (float) (r * 1.65),
                new float[]{0f, 0.38f, 0.78f, 1f},
                new Color[]{new Color(0xFFF6B0), new Color(0xFFDC35), new Color(0xF6A712), new Color(0xB96A05)}));
        g.fill(sector(r, angle + mouth, 360 - 2 * mouth));
        // 高光
        g.setPaint(new RadialGradientPaint(new Point2D.Double(-r * 0.38, -r * 0.56), (float) (r * 0.42),
                new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 190), new Color(255, 255, 255, 0)}));
        g.fill(sector(r, angle + mouth, 360 - 2 * mouth));
        // 嘴的切面：贴着上下两条边的窄扇形，颜色更深，表现厚度
        double lip = Math.min(11, (180 - mouth) * 0.5);
        g.setColor(new Color(0xA3, 0x4B, 0x08, 135));
        g.fill(sector(r, angle + mouth, lip));
        g.fill(sector(r, angle - mouth - lip, lip));
        if (eyeOpen > 0.02) {
            double a = Math.toRadians(eyeAngle), er = r * 0.155, ex = Math.cos(a) * r * 0.53, ey = -Math.sin(a) * r * 0.53;
            double h = er * 1.15 * eyeOpen;
            g.setColor(new Color(0x1B1208));
            g.fill(new Ellipse2D.Double(ex - er, ey - h, er * 2, h * 2));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(ex - er * 0.1, ey - h * 0.74, er * 0.75, er * 0.75 * eyeOpen));
        }
        g.setTransform(old);
    }

    private static Shape sector(double r, double start, double extent) {
        return new Arc2D.Double(-r, -r, r * 2, r * 2, start, extent, Arc2D.PIE);
    }
}
