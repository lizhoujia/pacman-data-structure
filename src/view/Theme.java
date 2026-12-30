package view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 全局的颜色、字体和常用绘制方法，保证各个画面风格一致。
 */
public final class Theme {
    public static final Color BACKGROUND = new Color(0x070A1A);
    public static final Color CARD = new Color(0x121937);
    public static final Color CARD_LINE = new Color(0x2A3568);
    public static final Color TEXT = new Color(0xF3F5FF);
    public static final Color TEXT_DIM = new Color(0x93A0CF);
    public static final Color GOLD = new Color(0xFFD23F);
    public static final Color CYAN = new Color(0x6FE3FF);
    public static final Color GREEN = new Color(0x74E3A0);

    private static final String FAMILY = chooseFamily();

    private Theme() {}

    /** 不同系统自带的中文字体不同，按顺序选第一个存在的。 */
    private static String chooseFamily() {
        String[] names = {"PingFang SC", "Microsoft YaHei", "微软雅黑", "Noto Sans CJK SC", "Source Han Sans SC", "Hiragino Sans GB"};
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : names) {
            if (installed.contains(name)) return name;
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 1).deriveFont(size);
    }

    public static Color alpha(Color c, double a) {
        int v = (int) Math.round(Math.max(0, Math.min(1, a)) * 255);
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), v);
    }

    public static Color mix(Color a, Color b, double k) {
        double t = Math.max(0, Math.min(1, k));
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** 打开抗锯齿，让曲线和文字边缘平滑。 */
    public static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    public static void card(Graphics2D g, double x, double y, double w, double h) {
        Shape s = new RoundRectangle2D.Double(x, y, w, h, 22, 22);
        g.setPaint(new GradientPaint(0, (float) y, mix(CARD, Color.WHITE, 0.035), 0, (float) (y + h), CARD));
        g.fill(s);
        g.setColor(CARD_LINE);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(s);
    }

    /** align：-1 左对齐，0 居中，1 右对齐。y 是文字基线。返回文字宽度。 */
    public static double text(Graphics2D g, String s, double x, double y, Font font, Color color, int align) {
        g.setFont(font);
        g.setColor(color);
        double w = font.getStringBounds(s, g.getFontRenderContext()).getWidth();
        g.drawString(s, (float) (align < 0 ? x : align > 0 ? x - w : x - w / 2), (float) y);
        return w;
    }
}
