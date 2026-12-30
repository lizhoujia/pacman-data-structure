package view;

import ds.SkillTree;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import javax.swing.*;
import model.Ghost;
import model.Leaderboard;
import model.Map;
import model.Pacman;
import model.UndoStack;

/**
 * 游戏主画面：处理按键，推进游戏，并把各部分画出来。
 * 棋子在数据里一格一格地走，画面每秒刷新 60 次以上，由 Glide 补出中间过程。
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final long serialVersionUID = 12345L;

    private static final int VIEW_W = 1100, VIEW_H = 880;   // 设计尺寸，实际窗口按比例缩放
    private static final double STEP_MS = 150;              // 吃豆人走一格的时间
    private static final double GHOST_MS = 400;             // 幽灵走一格的时间
    private static final double QUEUE_MS = 280;             // 提前按下的转弯键保留多久
    private static final double DEATH_MS = 1150;
    private static final int LIVES = 3;                     // 每局有几条命

    /** 等待开始、进行中、暂停、被抓住的动画、吃完的停顿、一局结束 */
    private enum State { READY, PLAYING, PAUSED, DYING, CLEARED, FINISHED }

    private State state = State.READY;
    private boolean firstRun = true;
    private boolean won = false;

    private Map map;
    private Pacman pacman;
    private List<Ghost> ghosts;
    private UndoStack undoStack;
    private final Leaderboard leaderboard = new Leaderboard();
    private final SkillTree skillTree = new SkillTree();

    private MapView mapView;
    private PacmanView pacmanView;
    private List<GhostView> ghostViews;
    private Effects effects;
    private final LeaderboardView leaderboardView = new LeaderboardView(leaderboard);
    private final SkillTreeView skillTreeView = new SkillTreeView(skillTree);
    private final OverlayView overlay = new OverlayView();
    private final SoundPlayer sound = new SoundPlayer();

    private double time = 0;            // 游戏内的时间，暂停时不走
    private double uiTime = 0;          // 界面动画的时间，一直在走
    private double lastReal;
    private double stateSince = 0;      // 进入当前状态的界面时间
    private double placedSince = 0;     // 棋子回到起点的界面时间，用来淡入
    private double nextStep, nextGhost, actionEnd;
    private boolean actionSoundPlayed;

    private final LinkedList<Integer> held = new LinkedList<>();   // 正按住的方向键，新按的在前
    private int queuedKey = 0;                                     // 刚按下、还没执行的方向
    private double queuedUntil = 0;

    private int lives, score, totalDots, lastRank, latestScore = -1;
    private boolean tied;
    private double lastBite = -1000;
    private final List<double[]> bites = new ArrayList<>();        // 还没碰到的豆子：{时刻, x, y}
    private int hover = -1;
    private BufferedImage sideImage;       // 右侧面板的缓存，内容变化时才重画
    private String sideKey = "";

    public GamePanel() {
        setFocusable(true);
        enableInputMethods(false);      // 不经过输入法，开着中文输入时 Z、P、M 也能用
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(VIEW_W, VIEW_H));
        addKeyListener(this);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                held.clear();
                if (state == State.PLAYING) pause();
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hover = overlayVisible() ? buttonAt(e) : -1;
                setCursor(Cursor.getPredefinedCursor(hover >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (overlayVisible()) pressButton(buttonAt(e));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        newGame();
        lastReal = clock();
        new Timer(8, this).start();
    }

    /** 当前时间，单位毫秒。 */
    protected double clock() {
        return System.nanoTime() / 1e6;
    }

    private void newGame() {
        map = new Map();
        map.eatDot(1, 1);               // 起点上的豆子不算，避免压在吃豆人身下
        totalDots = map.getDotCount();
        mapView = new MapView(map);
        effects = new Effects();
        bites.clear();
        held.clear();
        score = 0;
        lives = LIVES;
        won = false;
        placePieces();
    }

    /** 吃豆人和幽灵回到起点，等玩家按键。豆子和得分不变；撤销记录清空，不能退回被抓之前。 */
    private void placePieces() {
        pacman = new Pacman(1, 1);
        ghosts = new ArrayList<>();
        ghosts.add(new Ghost(10, 10));  // 红色
        ghosts.add(new Ghost(10, 9));   // 粉色
        ghosts.add(new Ghost(11, 10));  // 蓝色
        ghosts.add(new Ghost(11, 9));   // 橙色
        undoStack = new UndoStack();
        pacmanView = new PacmanView(pacman);
        ghostViews = new ArrayList<>();
        for (int i = 0; i < ghosts.size(); i++) ghostViews.add(new GhostView(ghosts.get(i), i));
        queuedKey = 0;
        placedSince = uiTime;
        setState(State.READY);
    }

    private void setState(State next) {
        state = next;
        stateSince = uiTime;
        hover = -1;
        setCursor(Cursor.getDefaultCursor());
    }

    // ================= 推进游戏 =================

    @Override
    public void actionPerformed(ActionEvent e) {
        double real = clock(), dt = Math.max(0, Math.min(100, real - lastReal));
        lastReal = real;
        uiTime += dt;
        if (state != State.PAUSED) time += dt;

        if (state == State.PLAYING) updatePacman();
        if (state == State.PLAYING && time >= nextGhost) moveGhosts();
        showBites();
        if (state == State.DYING || state == State.CLEARED) updateEnding();
        repaint();
    }

    /** 选出这一步要走的方向：刚按下的优先；它走不通时，先沿仍然按住的方向继续走。 */
    private void updatePacman() {
        if (time < nextStep) return;
        if (queuedKey != 0) {
            int key = queuedKey;
            int other = openHeldKey();
            if (canGo(key) || other == 0) {
                queuedKey = 0;
                stepPacman(key);
                return;
            }
            if (time > queuedUntil) queuedKey = 0;
        }
        int key = openHeldKey();
        if (key != 0) stepPacman(key);
    }

    private int openHeldKey() {
        for (int key : held) {
            if (canGo(key)) return key;
        }
        return 0;
    }

    private boolean canGo(int key) {
        return !map.isWall(pacman.getRow() + rowOf(key), pacman.getCol() + colOf(key));
    }

    private static int rowOf(int key) { return key == KeyEvent.VK_UP ? -1 : key == KeyEvent.VK_DOWN ? 1 : 0; }
    private static int colOf(int key) { return key == KeyEvent.VK_LEFT ? -1 : key == KeyEvent.VK_RIGHT ? 1 : 0; }

    private void stepPacman(int key) {
        int oldRow = pacman.getRow(), oldCol = pacman.getCol();
        double begin = time - nextStep < 40 ? nextStep : time;   // 接着上一格继续走，连续移动时没有停顿
        pacman.setDirection(key);
        boolean ate = pacman.move(map);
        pacmanView.face(pacman.getDirRow(), pacman.getDirCol(), begin);
        if (pacman.getRow() == oldRow && pacman.getCol() == oldCol) {
            pacmanView.bump(time);                               // 前面是墙，没有移动，也不记入撤销
            return;
        }
        undoStack.push(oldRow, oldCol);
        pacmanView.moveTo(pacman.getRow(), pacman.getCol(), begin, STEP_MS);
        nextStep = begin + STEP_MS;
        if (ate) {
            score += 10;
            mapView.leaveUntil(pacman.getRow(), pacman.getCol(), nextStep - 25);
            bites.add(new double[]{nextStep - 25, PacmanView.centerX(pacman.getCol()), PacmanView.centerY(pacman.getRow())});
        }
        if (map.getDotCount() == 0) {                            // 最后一颗豆子和幽灵在同一格时，算通关
            actionEnd = nextStep + 500;
            actionSoundPlayed = false;
            setState(State.CLEARED);
        } else if (touching()) caught(nextStep);
    }

    /** 嘴碰到豆子的那一刻才出现光点和声音。 */
    private void showBites() {
        while (!bites.isEmpty() && time >= bites.get(0)[0]) {
            double[] b = bites.remove(0);
            lastBite = time;
            effects.bite(b[1], b[2], time);
            playEatSound();
        }
    }

    private void moveGhosts() {
        double begin = time - nextGhost < 40 ? nextGhost : time;
        for (int i = 0; i < ghosts.size(); i++) {
            Ghost ghost = ghosts.get(i);
            int targetRow = pacman.getRow();
            int targetCol = pacman.getCol();
            if (i == 1) { // 粉色，追Pacman前方4格
                int[] front = pacman.getFront(4, map);
                targetRow = front[0];
                targetCol = front[1];
            } else if (i == 2) { // 蓝色，追Pacman和红色幽灵的中点
                Ghost red = ghosts.get(0);
                targetRow = (pacman.getRow() + red.row) / 2;
                targetCol = (pacman.getCol() + red.col) / 2;
            } else if (i == 3) { // 橙色，远时追Pacman，近时去左下角
                int dist = Math.abs(ghost.row - pacman.getRow()) + Math.abs(ghost.col - pacman.getCol());
                if (dist <= 8) {
                    targetRow = map.getRows() - 2;
                    targetCol = 1;
                }
            }
            ghost.moveBFS(map, targetRow, targetCol);
            ghostViews.get(i).follow(begin, GHOST_MS);
        }
        nextGhost = begin + GHOST_MS;
        spreadGhosts();
        if (touching()) caught(Math.max(pacmanView.arriveTime(), begin + GHOST_MS * 0.6));
    }

    /** 几个幽灵走到同一格时稍微错开，不会叠成一个。 */
    private void spreadGhosts() {
        for (int i = 0; i < ghosts.size(); i++) {
            int same = 0, order = 0;
            for (int j = 0; j < ghosts.size(); j++) {
                if (ghosts.get(j).row == ghosts.get(i).row && ghosts.get(j).col == ghosts.get(i).col) {
                    if (j < i) order++;
                    same++;
                }
            }
            double a = Math.PI * 2 * order / same + 0.6;
            ghostViews.get(i).spreadTo(same > 1 ? Math.cos(a) * 8 : 0, same > 1 ? Math.sin(a) * 6 : 0, time);
        }
    }

    private boolean touching() {
        for (Ghost ghost : ghosts) {
            if (ghost.row == pacman.getRow() && ghost.col == pacman.getCol()) return true;
        }
        return false;
    }

    /** when 是画面上真正碰到的时刻，之后播放消失动画。 */
    private void caught(double when) {
        actionEnd = when + DEATH_MS;
        actionSoundPlayed = false;
        setState(State.DYING);
        sound.musicOff();
    }

    private double deathProgress() {
        return state == State.DYING ? Math.max(0, 1 - (actionEnd - time) / DEATH_MS) : 0;
    }

    private void updateEnding() {
        boolean dying = state == State.DYING;
        if (!actionSoundPlayed && (!dying || deathProgress() > 0)) {
            actionSoundPlayed = true;
            if (dying) {
                lives--;
                sound.caught();
                effects.caught(pacmanView.x(time), pacmanView.y(time), time + 760);
            }
        }
        if (time < actionEnd) return;
        if (dying && lives > 0) placePieces();
        else finish(!dying);
    }

    private void finish(boolean cleared) {
        won = cleared;
        tied = leaderboard.contains(score);     // 二分查找：以前有没有得过同样的分数
        lastRank = leaderboard.getRank(score);
        leaderboard.addScore(score);
        latestScore = score;
        sound.musicOff();
        if (cleared) sound.win();
        setState(State.FINISHED);
    }

    public void showGameOverDialog() {
        finish(false);
    }

    public void playEatSound() {
        sound.eat();
    }

    // ================= 按键和鼠标 =================

    /** 方向键和 WASD 都可以控制，统一换成方向键的编号。 */
    private static int directionKey(int code) {
        switch (code) {
            case KeyEvent.VK_LEFT: case KeyEvent.VK_A: return KeyEvent.VK_LEFT;
            case KeyEvent.VK_UP: case KeyEvent.VK_W: return KeyEvent.VK_UP;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: return KeyEvent.VK_RIGHT;
            case KeyEvent.VK_DOWN: case KeyEvent.VK_S: return KeyEvent.VK_DOWN;
            default: return 0;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode(), dir = directionKey(code);
        if (code == KeyEvent.VK_M) {
            sound.setMuted(!sound.isMuted());
            if (sound.isMuted()) sound.musicOff();
            else if (state == State.PLAYING) sound.musicOn();
            return;
        }
        if (dir != 0 && !held.contains(dir)) {      // 按住不放时系统会重复发送，只认第一次
            held.addFirst(dir);
            if (state == State.READY) play();
            if (state == State.PLAYING) {
                queuedKey = dir;
                queuedUntil = time + QUEUE_MS;
            }
            return;
        }
        if (state == State.PLAYING) {
            if (code == KeyEvent.VK_Z) undo();
            else if (code == KeyEvent.VK_P || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ESCAPE) pause();
        } else if (overlayVisible()) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || (state == State.PAUSED && code == KeyEvent.VK_P)) pressButton(0);
            else if (code == KeyEvent.VK_R && state == State.PAUSED) pressButton(1);
            else if (code == KeyEvent.VK_ESCAPE && state == State.FINISHED) pressButton(1);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        held.remove(Integer.valueOf(directionKey(e.getKeyCode())));
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    private void play() {
        if (state == State.READY) {
            nextStep = time;
            nextGhost = time + GHOST_MS;
        }
        firstRun = false;
        setState(State.PLAYING);
        sound.musicOn();
    }

    private void pause() {
        held.clear();
        queuedKey = 0;
        setState(State.PAUSED);
        sound.musicOff();
    }

    /** 从栈顶取出上一步的位置，退回去。脸保持原来的方向，看起来是倒着走。 */
    private void undo() {
        if (time < pacmanView.arriveTime() - 30) return;
        int[] pos = undoStack.pop();
        if (pos == null) return;
        pacmanView.face(pacman.getRow() - pos[0], pacman.getCol() - pos[1], time);
        pacman.setPosition(pos[0], pos[1]);
        pacmanView.moveTo(pos[0], pos[1], time, 120);
        nextStep = time + 120;
        queuedKey = 0;
        sound.undo();
        if (touching()) caught(nextStep);
    }

    private boolean overlayVisible() {
        return state == State.PAUSED || state == State.FINISHED || (state == State.READY && firstRun);
    }

    private void pressButton(int index) {
        if (index < 0) return;
        if (state == State.READY) play();
        else if (state == State.PAUSED) {
            if (index == 0) play();
            else newGame();
        } else if (state == State.FINISHED) {
            if (index == 0) newGame();
            else System.exit(0);
        }
    }

    private int buttonAt(MouseEvent e) {
        double s = viewScale();
        return overlay.buttonAt((e.getX() - (getWidth() - VIEW_W * s) / 2) / s, (e.getY() - (getHeight() - VIEW_H * s) / 2) / s);
    }

    // ================= 画面 =================

    private double viewScale() {
        return Math.min(getWidth() / (double) VIEW_W, getHeight() / (double) VIEW_H);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.smooth(g);
        double s = viewScale();
        g.translate((getWidth() - VIEW_W * s) / 2, (getHeight() - VIEW_H * s) / 2);
        g.scale(s, s);
        drawBoard(g);
        drawSideCached(g);
        g.dispose();
    }

    /** 右侧面板大部分时间不变，画好后存成图片；分数正在跳动时直接画。 */
    private void drawSideCached(Graphics2D g) {
        if (time - lastBite < 180) {
            drawSide(g);
            return;
        }
        double scale = g.getTransform().getScaleX();
        String key = scale + "|" + score + "|" + map.getDotCount() + "|" + lives + "|" + leaderboard.size() + "|" + (state == State.FINISHED) + "|" + sound.isMuted();
        if (!key.equals(sideKey)) {
            sideKey = key;
            sideImage = new BufferedImage((int) Math.ceil(300 * scale), (int) Math.ceil(VIEW_H * scale), BufferedImage.TYPE_INT_RGB);
            Graphics2D s = sideImage.createGraphics();
            Theme.smooth(s);
            s.scale(scale, scale);
            s.translate(-800, 0);
            drawSide(s);
            s.dispose();
        }
        AffineTransform at = AffineTransform.getTranslateInstance(800, 0);
        at.scale(1 / scale, 1 / scale);
        g.drawImage(sideImage, at, null);
    }

    private void drawBoard(Graphics2D g) {
        Shape clip = g.getClip();
        g.clip(new Rectangle(0, 0, Map.COLS * Map.TILE_SIZE, Map.ROWS * Map.TILE_SIZE));
        double death = state == State.FINISHED && !won ? 1 : deathProgress();
        double appear = Math.min(1, (uiTime - placedSince) / 320);
        double ghostOpacity = death > 0 ? 1 - death * 5 : appear;   // 被抓后幽灵先淡出，再播放吃豆人消失的动画
        mapView.drawMaze(g);
        if (death == 0) pacmanView.drawShadow(g, time);
        for (GhostView view : ghostViews) view.drawShadow(g, time, ghostOpacity);
        mapView.drawDots(g, time);
        effects.draw(g, time);
        Composite solid = g.getComposite();
        if (death == 0) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) appear));
        pacmanView.draw(g, time, Math.max(0, (death - 0.18) / 0.82));
        g.setComposite(solid);
        for (GhostView view : ghostViews) view.draw(g, time, ghostOpacity);
        drawOverlay(g);
        g.setClip(clip);
    }

    private void drawOverlay(Graphics2D g) {
        double appear = (uiTime - stateSince) / 260;
        if (state == State.READY && firstRun) {
            overlay.draw(g, 1, "吃豆人", Theme.GOLD, null,
                    new String[]{"吃完所有豆子就获胜，每局有 " + LIVES + " 条命", "方向键移动　Z 撤销　P 暂停　M 静音"}, "开始游戏", null, hover);
        } else if (state == State.READY) {
            OverlayView.hint(g, lives < LIVES ? "还剩 " + lives + " 条命，按方向键继续" : "按方向键开始", uiTime);
        } else if (state == State.PAUSED) {
            overlay.draw(g, appear, "已暂停", Theme.TEXT, null, new String[]{"按 P 继续，按 R 重新开始"}, "继续", "重新开始", hover);
        } else if (state == State.FINISHED) {
            String rank = "第 " + lastRank + " 名，共 " + leaderboard.size() + " 局" + (tied ? "（和以前的成绩相同）" : "");
            overlay.draw(g, appear, won ? "全部吃完，你赢了！" : "被幽灵抓住了", won ? Theme.GREEN : Theme.GOLD, score + " 分",
                    new String[]{rank}, "再来一局", "退出", hover);
        }
    }

    private void drawSide(Graphics2D g) {
        double x = 816, w = 268;
        g.setColor(Theme.BACKGROUND);
        g.fill(new Rectangle(800, 0, 300, VIEW_H));
        PacmanView.icon(g, x + 18, 34, 15);
        Theme.text(g, "吃豆人", x + 44, 42, Theme.font(Font.BOLD, 23), Theme.TEXT, -1);
        Theme.text(g, "数据结构课程设计", x + w, 41, Theme.font(Font.PLAIN, 13), Theme.TEXT_DIM, 1);
        double pop = Math.max(0, 1 - (time - lastBite) / 180);
        leaderboardView.drawScore(g, x, 60, w, score, pop, lives, map.getDotCount(), totalDots, state == State.FINISHED);
        skillTreeView.draw(g, x, 218, w, 360);
        leaderboardView.drawRanking(g, x, 590, w, 218, latestScore, state == State.FINISHED ? "本局" : "上一局");
        drawKeys(g, x, 820, w);
    }

    private void drawKeys(Graphics2D g, double x, double y, double w) {
        String[][] keys = {{"方向键", "移动"}, {"Z", "撤销"}, {"P", "暂停"}, {"M", sound.isMuted() ? "已静音" : "静音"}};
        Font f = Theme.font(Font.BOLD, 13);
        double[] widths = new double[keys.length];
        double gap = w - 20;
        for (int i = 0; i < keys.length; i++) {
            widths[i] = Math.max(28, f.getStringBounds(keys[i][0], g.getFontRenderContext()).getWidth() + 18);
            gap -= widths[i];
        }
        gap /= keys.length - 1;
        double kx = x + 10;
        for (int i = 0; i < keys.length; i++) {
            double kw = widths[i];
            Shape cap = new RoundRectangle2D.Double(kx, y, kw, 25, 9, 9);
            g.setColor(new Color(0x0A0F26));
            g.fill(new RoundRectangle2D.Double(kx, y + 3, kw, 25, 9, 9));
            g.setColor(new Color(0x2A3568));
            g.fill(cap);
            Theme.text(g, keys[i][0], kx + kw / 2, y + 17.5, f, Theme.TEXT, 0);
            Theme.text(g, keys[i][1], kx + kw / 2, y + 45, Theme.font(Font.PLAIN, 12.5f), Theme.TEXT_DIM, 0);
            kx += kw + gap;
        }
    }
}
