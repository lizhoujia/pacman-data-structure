package view;

import java.awt.*;
import java.awt.geom.*;

/**
 * 盖在地图中央的提示卡片：开始、暂停、结束。最多两个按钮，可以用鼠标点，也可以用键盘。
 */
public class OverlayView {
    private static final double W = 440, X = 400 - W / 2;
    private final Rectangle2D[] buttons = new Rectangle2D[2];

    /** big 是中间的大字，可以为 null；appear 从 0 到 1，是卡片出现的进度。 */
    public void draw(Graphics2D g, double appear, String title, Color titleColor, String big, String[] lines,
                     String primary, String secondary, int hover) {
        double k = 1 - Math.pow(1 - Math.max(0, Math.min(1, appear)), 3);
        g.setColor(new Color(4, 6, 18, (int) (150 * k)));
        g.fill(new Rectangle2D.Double(0, 0, 800, 880));
        double h = 150 + (big == null ? 0 : 74) + lines.length * 28 + 34, y = 440 - h / 2 + (1 - k) * 24;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) k));
        g.setColor(new Color(0, 0, 0, 110));
        g.fill(new RoundRectangle2D.Double(X - 4, y + 8, W + 8, h, 34, 34));
        Shape s = new RoundRectangle2D.Double(X, y, W, h, 30, 30);
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x1C2654), 0, (float) (y + h), new Color(0x0F1533)));
        g.fill(s);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(new Color(0x4A5EB8));
        g.draw(s);

        double cx = X + W / 2, cy = y + 58;
        Theme.text(g, title, cx, cy, Theme.font(Font.BOLD, 32), titleColor, 0);
        if (big != null) {
            cy += 74;
            Theme.text(g, big, cx, cy, Theme.font(Font.BOLD, 56), Theme.TEXT, 0);
        }
        cy += 12;
        for (String line : lines) {
            cy += 28;
            Theme.text(g, line, cx, cy, Theme.font(Font.PLAIN, 17), Theme.TEXT_DIM, 0);
        }
        double by = y + h - 74, bw = secondary == null ? 220 : 180;
        button(g, 0, secondary == null ? cx - bw / 2 : cx - bw - 8, by, bw, primary, true, hover == 0);
        if (secondary != null) button(g, 1, cx + 8, by, bw, secondary, false, hover == 1);
        else buttons[1] = null;
        g.setComposite(old);
    }

    private void button(Graphics2D g, int index, double x, double y, double w, String label, boolean main, boolean hot) {
        buttons[index] = new Rectangle2D.Double(x, y, w, 46);
        Shape s = new RoundRectangle2D.Double(x, y, w, 46, 46, 46);
        if (main) {
            g.setPaint(new GradientPaint(0, (float) y, hot ? new Color(0xFFE680) : new Color(0xFFDA55), 0, (float) y + 46, hot ? new Color(0xFFBE2E) : new Color(0xF7A91C)));
            g.fill(s);
        } else {
            g.setColor(hot ? new Color(0x33407F) : new Color(0x232D5E));
            g.fill(s);
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(new Color(0x5468BE));
            g.draw(s);
        }
        Theme.text(g, label, x + w / 2, y + 29.5, Theme.font(Font.BOLD, 17), main ? new Color(0x2A1A02) : Theme.TEXT, 0);
    }

    /** 返回鼠标所在的按钮编号，没有则返回 -1。 */
    public int buttonAt(double x, double y) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] != null && buttons[i].contains(x, y)) return i;
        }
        return -1;
    }

    /** 地图下方的一行小提示。 */
    public static void hint(Graphics2D g, String s, double now) {
        double a = 0.72 + 0.28 * Math.sin(now / 320);
        Font f = Theme.font(Font.BOLD, 19);
        double w = f.getStringBounds(s, g.getFontRenderContext()).getWidth() + 48;
        Shape box = new RoundRectangle2D.Double(400 - w / 2, 497, w, 46, 46, 46);
        g.setColor(new Color(10, 14, 36, 225));
        g.fill(box);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(Theme.alpha(Theme.GOLD, a));
        g.draw(box);
        Theme.text(g, s, 400, 527, f, Theme.alpha(Theme.GOLD, a), 0);
    }
}
