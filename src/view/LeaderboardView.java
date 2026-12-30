package view;

import java.awt.*;
import java.awt.geom.*;
import model.Leaderboard;

/**
 * 右侧的得分卡片和排行榜。
 */
public class LeaderboardView {
    private static final Color[] MEDALS = {new Color(0xFFD23F), new Color(0xC9D3EC), new Color(0xE39A5B)};
    private final Leaderboard leaderboard;

    public LeaderboardView(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    /** pop：刚吃到豆子时从 1 降到 0，让数字跳一下。lives：还剩几条命。finished：本局分数是否已经进入排行榜。 */
    public void drawScore(Graphics2D g, double x, double y, double w, int score, double pop, int lives, int left, int total, boolean finished) {
        Theme.card(g, x, y, w, 146);
        Theme.text(g, "得分", x + 20, y + 32, Theme.font(Font.PLAIN, 15), Theme.TEXT_DIM, -1);
        AffineTransform old = g.getTransform();
        g.translate(x + 20, y + 80);
        double s = 1 + 0.10 * pop;
        g.scale(s, s);
        Theme.text(g, String.valueOf(score), 0, 0, Theme.font(Font.BOLD, score < 1000 ? 46 : 38), Theme.mix(Theme.GOLD, Color.WHITE, pop * 0.5), -1);
        g.setTransform(old);

        int players = leaderboard.size() + (finished ? 0 : 1);
        Theme.text(g, "当前名次", x + w - 20, y + 32, Theme.font(Font.PLAIN, 15), Theme.TEXT_DIM, 1);
        double tail = Theme.text(g, " / " + players, x + w - 20, y + 76, Theme.font(Font.PLAIN, 18), Theme.TEXT_DIM, 1);
        Theme.text(g, "第 " + leaderboard.getRank(score) + " 名", x + w - 20 - tail, y + 76, Theme.font(Font.BOLD, 24), Theme.TEXT, 1);

        double end = Theme.text(g, "剩余豆子", x + 20, y + 112, Theme.font(Font.PLAIN, 14), Theme.TEXT_DIM, -1);
        end += 10 + Theme.text(g, String.valueOf(left), x + 30 + end, y + 112, Theme.font(Font.BOLD, 16), Theme.TEXT, -1);
        Theme.text(g, " / " + total, x + 20 + end, y + 112, Theme.font(Font.PLAIN, 14), Theme.TEXT_DIM, -1);
        for (int i = 0; i < lives; i++) PacmanView.icon(g, x + w - 29 - i * 23, y + 106.5, 8.5);   // 剩余的命
        double bw = w - 40, k = total == 0 ? 0 : (total - left) / (double) total;
        g.setColor(new Color(0x0A0F26));
        g.fill(new RoundRectangle2D.Double(x + 20, y + 122, bw, 8, 8, 8));
        if (k > 0) {
            g.setPaint(new GradientPaint((float) x + 20, 0, new Color(0xFF9F1C), (float) (x + 20 + bw), 0, Theme.GOLD));
            g.fill(new RoundRectangle2D.Double(x + 20, y + 122, Math.max(8, bw * k), 8, 8, 8));
        }
    }

    /** latest：最近一局的分数，会高亮显示；没有时传 -1。label：高亮那一行的说明。 */
    public void drawRanking(Graphics2D g, double x, double y, double w, double h, int latest, String label) {
        Theme.card(g, x, y, w, h);
        int[] scores = leaderboard.getScores();
        Theme.text(g, "排行榜", x + 20, y + 32, Theme.font(Font.BOLD, 18), Theme.TEXT, -1);
        Theme.text(g, "共 " + scores.length + " 局", x + w - 20, y + 31, Theme.font(Font.PLAIN, 14), Theme.TEXT_DIM, 1);
        if (scores.length == 0) {
            Theme.text(g, "还没有成绩", x + w / 2, y + h / 2 + 10, Theme.font(Font.PLAIN, 16), Theme.TEXT_DIM, 0);
            Theme.text(g, "玩完一局后，分数会从高到低排列", x + w / 2, y + h / 2 + 34, Theme.font(Font.PLAIN, 13), Theme.alpha(Theme.TEXT_DIM, 0.75), 0);
            return;
        }
        boolean marked = false;
        for (int i = 0; i < scores.length && i < 5; i++) {
            double ry = y + 50 + i * 31;
            boolean hot = !marked && scores[i] == latest;
            if (hot) marked = true;
            double bar = Math.max(30, (w - 40) * (scores[0] == 0 ? 1 : scores[i] / (double) scores[0]));
            g.setColor(hot ? Theme.alpha(Theme.GOLD, 0.24) : Theme.alpha(new Color(0x5B78E8), 0.16));
            g.fill(new RoundRectangle2D.Double(x + 20, ry, bar, 24, 12, 12));
            Color c = i < 3 ? MEDALS[i] : new Color(0x3A477F);
            g.setColor(c);
            g.fill(new Ellipse2D.Double(x + 23, ry + 3, 18, 18));
            Theme.text(g, String.valueOf(i + 1), x + 32, ry + 16.5, Theme.font(Font.BOLD, 12), i < 3 ? new Color(0x2A1C05) : Theme.TEXT, 0);
            Theme.text(g, scores[i] + " 分", x + w - 28, ry + 17.5, Theme.font(Font.BOLD, 15), hot ? Theme.GOLD : Theme.TEXT, 1);
            if (hot) Theme.text(g, label, x + 52, ry + 17, Theme.font(Font.PLAIN, 13), Theme.GOLD, -1);
        }
    }
}
