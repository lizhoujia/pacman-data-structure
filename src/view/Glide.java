package view;

/**
 * 两格之间的平滑移动：棋子的行列是一格一格变的，画面上的位置由它补出中间过程。
 */
public class Glide {
    private double fromX, fromY, toX, toY;
    private double start = 0, duration = 1;

    public Glide(double x, double y) {
        jump(x, y);
    }

    /** 直接放到某个位置，没有过程。 */
    public void jump(double x, double y) {
        fromX = toX = x;
        fromY = toY = y;
        start = 0;
        duration = 1;
    }

    /** 从现在画面上的位置出发，用 ms 毫秒移动到目标。 */
    public void moveTo(double x, double y, double now, double ms) {
        fromX = x(now);
        fromY = y(now);
        toX = x;
        toY = y;
        start = now;
        duration = ms;
    }

    /** 移动的进度，0 到 1。 */
    public double progress(double now) {
        return Math.max(0, Math.min(1, (now - start) / duration));
    }

    public double x(double now) { return fromX + (toX - fromX) * progress(now); }
    public double y(double now) { return fromY + (toY - fromY) * progress(now); }
    public double endTime() { return start + duration; }
}
