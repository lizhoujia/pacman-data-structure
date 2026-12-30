package app;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import view.GamePanel;
import view.PacmanView;
import view.Theme;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Game::open);
    }

    private static void open() {
        JFrame frame = new JFrame("吃豆人 · 数据结构课程设计");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImage(icon());
        GamePanel panel = new GamePanel();
        // 屏幕放不下时按比例缩小，保证整张地图都能看到
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        Dimension size = panel.getPreferredSize();
        double scale = Math.min(1, Math.min(screen.width / (double) size.width, (screen.height - 40) / (double) size.height));
        panel.setPreferredSize(new Dimension((int) (size.width * scale), (int) (size.height * scale)));
        frame.add(panel);
        frame.pack();
        frame.setMinimumSize(new Dimension(660, 560));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
    }

    private static Image icon() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.smooth(g);
        PacmanView.icon(g, 64, 64, 56);
        g.dispose();
        return img;
    }
}
