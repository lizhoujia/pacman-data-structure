package view;

import ds.MyLinkedList;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import model.Dot;
import model.Map;

/**
 * 画迷宫和豆子。墙不会变化，只画一次并保存成图片；豆子每帧遍历链表来画。
 */
public class MapView {
    private static final int T = Map.TILE_SIZE;
    private static final int WIDTH = Map.COLS * T, HEIGHT = Map.ROWS * T;
    private static final double LIFT = 7;       // 墙的高度，表现立体感

    private final Map map;
    private BufferedImage background;
    private BufferedImage dotImage;
    private double cachedScale = 0;
    /** 已经从链表删除、但吃豆人的嘴还没有碰到的豆子：{行, 列, 碰到的时刻} */
    private final List<double[]> leaving = new ArrayList<>();

    public MapView(Map map) {
        this.map = map;
    }

    /** 豆子在按键时就从链表删除，画面上等吃豆人走到才消失。 */
    public void leaveUntil(int row, int col, double time) {
        leaving.add(new double[]{row, col, time});
    }

    /** 地面和墙。角色的影子画在它之后、豆子之前。 */
    public void drawMaze(Graphics2D g) {
        double scale = g.getTransform().getScaleX();
        if (background == null || Math.abs(scale - cachedScale) > 1e-6) {
            cachedScale = scale;
            background = renderBackground(scale);
            dotImage = renderDot(scale);
        }
        blit(g, background, 0, 0, scale);
    }

    /** 从头节点开始遍历链表，每个节点画一颗豆子。 */
    public void drawDots(Graphics2D g, double now) {
        double scale = cachedScale;
        MyLinkedList.Node cur = map.getDotList().getHead();
        while (cur != null) {
            Dot dot = (Dot) cur.value;
            drawDot(g, dot.row, dot.col, scale);
            cur = cur.next;
        }
        for (int i = leaving.size() - 1; i >= 0; i--) {
            double[] d = leaving.get(i);
            if (now >= d[2]) leaving.remove(i);
            else drawDot(g, (int) d[0], (int) d[1], scale);
        }
    }

    private void drawDot(Graphics2D g, int row, int col, double scale) {
        double w = dotImage.getWidth() / scale, h = dotImage.getHeight() / scale;
        blit(g, dotImage, PacmanView.centerX(col) - w / 2, PacmanView.centerY(row) - h / 2, scale);
    }

    /** 按屏幕的真实像素贴图，高分辨率屏幕上不会发虚。 */
    private static void blit(Graphics2D g, BufferedImage img, double x, double y, double scale) {
        AffineTransform at = AffineTransform.getTranslateInstance(x, y);
        at.scale(1 / scale, 1 / scale);
        g.drawImage(img, at, null);
    }

    private static BufferedImage renderDot(double scale) {
        double r = 5.2, box = 15;
        int px = (int) Math.ceil(box * 2 * scale);
        BufferedImage img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.smooth(g);
        g.scale(scale, scale);
        double c = px / scale / 2;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(c, c), (float) box, new float[]{0f, 0.35f, 1f},
                new Color[]{new Color(255, 226, 150, 105), new Color(255, 214, 120, 48), new Color(255, 214, 120, 0)}));
        g.fill(new Ellipse2D.Double(c - box, c - box, box * 2, box * 2));
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(c - r * 0.9, c + r * 0.35, r * 1.8, r * 1.1));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(c - r * 0.35, c - r * 0.4), (float) (r * 1.6),
                new float[]{0f, 0.45f, 1f}, new Color[]{Color.WHITE, new Color(0xFFECC0), new Color(0xD99A45)}));
        g.fill(new Ellipse2D.Double(c - r, c - r, r * 2, r * 2));
        g.dispose();
        return img;
    }

    private BufferedImage renderBackground(double scale) {
        BufferedImage img = new BufferedImage((int) Math.ceil(WIDTH * scale), (int) Math.ceil(HEIGHT * scale), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Theme.smooth(g);
        g.scale(scale, scale);
        paintFloor(g);
        Area walls = wallShape();

        // 墙投在地面上的影子
        g.setColor(new Color(0, 0, 0, 34));
        for (int i = 1; i <= 5; i++) g.fill(move(walls, i * 0.9, i * 1.7));
        // 墙的侧面：从地面一层一层往上叠，越往上越亮
        for (double h = 0; h < LIFT; h += 0.5) {
            g.setColor(Theme.mix(new Color(0x0C1560), new Color(0x1B2FA8), h / LIFT));
            g.fill(move(walls, 0, -h));
        }
        // 墙的顶面
        Area top = move(walls, 0, -LIFT);
        g.setPaint(new GradientPaint(0, 0, new Color(0x3355F0), WIDTH * 0.35f, HEIGHT, new Color(0x2036BE)));
        g.fill(top);
        // 顶面边缘：里面一圈暗线，外面一圈亮线，做出倒角
        Shape clip = g.getClip();
        g.clip(top);
        g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x16, 0x26, 0x96, 90));
        g.draw(top);
        g.setStroke(new BasicStroke(4.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x9DB6FF));
        g.draw(top);
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xE6EDFF));
        g.draw(top);
        g.setClip(clip);
        g.dispose();
        return img;
    }

    private void paintFloor(Graphics2D g) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(WIDTH / 2.0, HEIGHT * 0.42), HEIGHT * 0.72f, new float[]{0f, 1f},
                new Color[]{new Color(0x151B3A), new Color(0x080B1C)}));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(255, 255, 255, 9));
        for (int row = 0; row < Map.ROWS; row++) {
            for (int col = 0; col < Map.COLS; col++) {
                if (!map.isWall(row, col)) g.fill(new RoundRectangle2D.Double(col * T + 2, row * T + 2, T - 4, T - 4, 10, 10));
            }
        }
    }

    /** 把相邻的墙格合并成一整块，再往里收一圈并磨圆拐角。 */
    private Area wallShape() {
        Area area = new Area(new Rectangle(-T, -T, WIDTH + 2 * T, HEIGHT + 2 * T));
        for (int row = 0; row < Map.ROWS; row++) {
            for (int col = 0; col < Map.COLS; col++) {
                if (!map.isWall(row, col)) area.subtract(new Area(new Rectangle(col * T, row * T, T, T)));
            }
        }
        double inset = 5.5, round = 9;
        area.subtract(new Area(stroke(inset + round).createStrokedShape(area)));
        area.add(new Area(stroke(round).createStrokedShape(area)));
        return area;
    }

    private static BasicStroke stroke(double half) {
        return new BasicStroke((float) (2 * half), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    private static Area move(Area a, double dx, double dy) {
        return a.createTransformedArea(AffineTransform.getTranslateInstance(dx, dy));
    }
}
