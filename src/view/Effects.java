package view;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 吃到豆子和被抓住时飞出的小光点。位置由经过的时间直接算出，不需要逐帧累加。
 */
public class Effects {
    private static class Burst {
        final double x, y, start, life, speed;
        final int count;
        final Color color;

        Burst(double x, double y, double start, double life, double speed, int count, Color color) {
            this.x = x;
            this.y = y;
            this.start = start;
            this.life = life;
            this.speed = speed;
            this.count = count;
            this.color = color;
        }
    }

    private final List<Burst> bursts = new ArrayList<>();

    public void bite(double x, double y, double now) {
        bursts.add(new Burst(x, y, now, 300, 13, 7, new Color(0xFFE9B0)));
    }

    public void caught(double x, double y, double now) {
        bursts.add(new Burst(x, y, now, 700, 46, 16, Theme.GOLD));
    }

    public void draw(Graphics2D g, double now) {
        for (int i = bursts.size() - 1; i >= 0; i--) {
            Burst b = bursts.get(i);
            double k = (now - b.start) / b.life;
            if (k >= 1) {
                bursts.remove(i);
                continue;
            }
            if (k < 0) continue;
            double out = 1 - (1 - k) * (1 - k), size = 2.2 * (1 - k) + 0.3;
            g.setColor(Theme.alpha(b.color, 1 - k));
            for (int n = 0; n < b.count; n++) {
                double a = Math.PI * 2 * n / b.count + b.x * 0.7, d = 15 + b.speed * out * (n % 2 == 0 ? 1 : 0.7);
                g.fill(new Ellipse2D.Double(b.x + Math.cos(a) * d - size, b.y + Math.sin(a) * d - size, size * 2, size * 2));
            }
        }
    }
}
