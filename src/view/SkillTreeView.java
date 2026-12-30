package view;

import ds.MyTree;
import ds.SkillTree;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 右侧的技能树卡片：画出二叉树的结构，并显示先序遍历、节点数、深度和叶子节点。
 */
public class SkillTreeView {
    private static final double SIZE = 40, LEVEL = 66;
    private final SkillTree skillTree;

    public SkillTreeView(SkillTree skillTree) {
        this.skillTree = skillTree;
    }

    public void draw(Graphics2D g, double x, double y, double w, double h) {
        MyTree tree = skillTree.getTree();
        Theme.card(g, x, y, w, h);
        Theme.text(g, "技能树", x + 20, y + 32, Theme.font(Font.BOLD, 18), Theme.TEXT, -1);
        double cx = x + w / 2;
        drawNode(g, tree.getRoot(), cx, y + 50, 64);

        double sy = y + 262, col = (w - 40) / 3;
        stat(g, "节点数", tree.getNodeCount(), x + 20 + col * 0.5, sy);
        stat(g, "深度", tree.getDepth(), x + 20 + col * 1.5, sy);
        stat(g, "叶子数", tree.getLeafCount(), x + 20 + col * 2.5, sy);

        List<String> names = new ArrayList<>();
        for (SkillTree.Skill skill : tree.traverse()) names.add(skill.name);
        List<String> leaves = new ArrayList<>();
        collectLeaves(tree.getRoot(), leaves);
        wrapped(g, "先序遍历", names, " → ", x + 20, y + 304, w - 40, Theme.CYAN);
        wrapped(g, "最强技能", leaves, "、", x + 20, y + 342, w - 40, Theme.GOLD);
    }

    private void stat(Graphics2D g, String label, int value, double cx, double y) {
        Font big = Theme.font(Font.BOLD, 19), small = Theme.font(Font.PLAIN, 13);
        double lw = small.getStringBounds(label, g.getFontRenderContext()).getWidth();
        double vw = big.getStringBounds(String.valueOf(value), g.getFontRenderContext()).getWidth();
        double left = cx - (lw + 6 + vw) / 2;
        Theme.text(g, label, left, y + 15, small, Theme.TEXT_DIM, -1);
        Theme.text(g, String.valueOf(value), left + lw + 6, y + 16.5, big, Theme.GREEN, -1);
    }

    /** 标题占左边一列，内容放不下时自动换行。 */
    private void wrapped(Graphics2D g, String label, List<String> items, String sep, double x, double y, double w, Color color) {
        Theme.text(g, label, x, y, Theme.font(Font.PLAIN, 12.5f), Theme.TEXT_DIM, -1);
        Font f = Theme.font(Font.PLAIN, 12.5f);
        double left = x + 60, cur = left, line = y;
        for (int i = 0; i < items.size(); i++) {
            String s = items.get(i) + (i < items.size() - 1 ? sep : "");
            if (cur > left && cur + f.getStringBounds(s.trim(), g.getFontRenderContext()).getWidth() > x + w) {
                cur = left;
                line += 18;
            }
            cur += Theme.text(g, s, cur, line, f, color, -1);
        }
    }

    private void collectLeaves(MyTree.Node node, List<String> out) {
        if (node == null) return;
        if (node.left == null && node.right == null) {
            out.add(node.val.name);
            return;
        }
        collectLeaves(node.left, out);
        collectLeaves(node.right, out);
    }

    private void drawNode(Graphics2D g, MyTree.Node node, double cx, double top, double spread) {
        if (node == null) return;
        double childTop = top + LEVEL;
        if (node.left != null) link(g, cx, top, cx - spread, childTop);
        if (node.right != null) link(g, cx, top, cx + spread, childTop);
        drawNode(g, node.left, cx - spread, childTop, spread * 0.55);
        drawNode(g, node.right, cx + spread, childTop, spread * 0.55);

        boolean leaf = node.left == null && node.right == null;
        Color c = colorOf(node.val.name);
        Shape box = new RoundRectangle2D.Double(cx - SIZE / 2, top, SIZE, SIZE, 14, 14);
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new RoundRectangle2D.Double(cx - SIZE / 2, top + 3, SIZE, SIZE, 14, 14));
        g.setPaint(new GradientPaint(0, (float) top, Theme.mix(c, Color.WHITE, 0.12), 0, (float) (top + SIZE), Theme.mix(c, Theme.BACKGROUND, 0.45)));
        g.fill(box);
        g.setStroke(new BasicStroke(leaf ? 2.2f : 1.4f));
        g.setColor(leaf ? Theme.GOLD : Theme.mix(c, Color.WHITE, 0.45));
        g.draw(box);
        icon(g, node.val.name, cx, top + SIZE / 2);
        // 名称放在外侧，不压住连线
        Font f = Theme.font(Font.BOLD, 12.5f);
        double mid = top + SIZE / 2 + 4.5;
        if (leaf) Theme.text(g, node.val.name, cx, top + SIZE + 16, f, Theme.TEXT, 0);
        else if (nameOnLeft(node)) Theme.text(g, node.val.name, cx - SIZE / 2 - 8, mid, f, Theme.TEXT, 1);
        else Theme.text(g, node.val.name, cx + SIZE / 2 + 8, mid, f, Theme.TEXT, -1);
    }

    private boolean nameOnLeft(MyTree.Node node) {
        MyTree.Node root = skillTree.getTree().getRoot();
        return node != root && node.val.compareTo(root.val) < 0;
    }

    private void link(Graphics2D g, double x1, double top1, double x2, double top2) {
        double y1 = top1 + SIZE / 2, y2 = top2 + SIZE / 2, my = (top1 + SIZE + top2) / 2;
        Path2D p = new Path2D.Double();
        p.moveTo(x1, y1);
        p.curveTo(x1, my + 6, x2, my - 6, x2, y2);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x4F63B5));
        g.draw(p);
    }

    private static Color colorOf(String name) {
        switch (name) {
            case "加速": return new Color(0x2FA8E0);
            case "无敌": return new Color(0xD64545);
            case "分数加成": return new Color(0x2FAF7B);
            case "穿墙": return new Color(0x8A5BE0);
            default: return new Color(0x4A62D8);
        }
    }

    /** 图标用矢量图形画，放大后也清晰。 */
    private static void icon(Graphics2D g, String name, double cx, double cy) {
        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "加速":
                g.fill(polygon(2, -12, -8, 2, -1.5, 2, -3, 12, 8, -3, 1.5, -3));
                break;
            case "无敌": {
                Path2D s = new Path2D.Double();
                s.moveTo(0, -12);
                s.curveTo(4, -9, 8, -8.5, 10, -8.5);
                s.curveTo(10.5, 1, 7, 8, 0, 12);
                s.curveTo(-7, 8, -10.5, 1, -10, -8.5);
                s.curveTo(-8, -8.5, -4, -9, 0, -12);
                g.fill(s);
                g.setColor(colorOf(name));
                g.draw(new Line2D.Double(-4, 0, -1, 3.5));
                g.draw(new Line2D.Double(-1, 3.5, 4.5, -3.5));
                break;
            }
            case "分数加成": {
                Path2D s = new Path2D.Double();
                for (int i = 0; i < 10; i++) {
                    double a = -Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? 12 : 5.2;
                    if (i == 0) s.moveTo(Math.cos(a) * r, Math.sin(a) * r);
                    else s.lineTo(Math.cos(a) * r, Math.sin(a) * r);
                }
                s.closePath();
                g.fill(s);
                break;
            }
            case "穿墙":
                for (int row = 0; row < 4; row++) {
                    double y = -11 + row * 5.8, shift = row % 2 == 0 ? 0 : 3;
                    g.fill(new RoundRectangle2D.Double(-11, y, 4 + shift, 4.4, 1.5, 1.5));
                    g.fill(new RoundRectangle2D.Double(7 - shift, y, 4 + shift, 4.4, 1.5, 1.5));
                }
                g.draw(new Line2D.Double(-4.5 + 2, 0.4, 4, 0.4));
                g.draw(new Line2D.Double(4, 0.4, 0.8, -2.8));
                g.draw(new Line2D.Double(4, 0.4, 0.8, 3.6));
                break;
            default:
                g.draw(new Line2D.Double(0, -6, -7, 6));
                g.draw(new Line2D.Double(0, -6, 7, 6));
                g.fill(new Ellipse2D.Double(-4.2, -11.2, 8.4, 8.4));
                g.fill(new Ellipse2D.Double(-11, 3, 8, 8));
                g.fill(new Ellipse2D.Double(3, 3, 8, 8));
        }
        g.setTransform(old);
    }

    private static Shape polygon(double... p) {
        Path2D s = new Path2D.Double();
        s.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) s.lineTo(p[i], p[i + 1]);
        s.closePath();
        return s;
    }
}
