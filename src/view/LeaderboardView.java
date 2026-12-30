package view;

import java.awt.*;
import model.Leaderboard;

public class LeaderboardView {
    private Leaderboard leaderboard;
    public LeaderboardView(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }
    public void draw(Graphics g, int x, int y, int score) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        g.drawString("得分: " + score, x, y);
        y += 40;
        int rank = 1;
        int total = leaderboard.getScores().length;
        int[] scores = leaderboard.getScores();
        for (int i = 0; i < scores.length; i++) {
            if (score < scores[i]) rank++;
        }
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("当前名次: 第" + rank + "名/共" + (total + 1) + "人", x, y);
    }

    // 显示排好序的历史得分，最多5条
    public void drawHistory(Graphics g, int x, int y) {
        int[] scores = leaderboard.getScores();
        g.setColor(Color.CYAN);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        g.drawString("历史得分排行（共" + scores.length + "局）：", x, y);
        for (int i = 0; i < scores.length && i < 5; i++) {
            g.drawString("第" + (i + 1) + "名  " + scores[i] + "分", x, y + 24 + i * 20);
        }
    }
}
