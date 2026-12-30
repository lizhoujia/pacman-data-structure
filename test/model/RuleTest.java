package model;

import ds.MyLinkedList;

/**
 * 游戏规则的测试：移动、转向、豆子和名次。
 */
public class RuleTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("  [失败] " + name);
        }
    }

    public static void main(String[] args) {
        testMove();
        testDots();
        testRank();
        System.out.println("通过 " + passed + " 项，失败 " + failed + " 项");
        if (failed > 0) System.exit(1);
    }

    /** 每个格子、每个方向都试一遍：能走就走一格，是墙就停在原地，朝向总是等于按键方向。 */
    private static void testMove() {
        int[][] keys = {{37, 0, -1}, {38, -1, 0}, {39, 0, 1}, {40, 1, 0}};
        boolean position = true, facing = true, eat = true;
        for (int row = 0; row < Map.ROWS; row++) {
            for (int col = 0; col < Map.COLS; col++) {
                Map map = new Map();
                if (map.isWall(row, col)) continue;
                for (int[] key : keys) {
                    map = new Map();
                    Pacman pacman = new Pacman(row, col);
                    int before = map.getDotCount();
                    pacman.setDirection(key[0]);
                    boolean ate = pacman.move(map);
                    boolean open = !map.isWall(row + key[1], col + key[2]);
                    position &= pacman.getRow() == (open ? row + key[1] : row) && pacman.getCol() == (open ? col + key[2] : col);
                    facing &= pacman.getDirRow() == key[1] && pacman.getDirCol() == key[2];
                    eat &= map.getDotCount() == before - (ate ? 1 : 0);
                }
            }
        }
        check("能走就走一格，遇到墙不动", position);
        check("朝向总是等于按键方向", facing);
        check("吃到豆子时数量减一", eat);
    }

    private static void testDots() {
        Map map = new Map();
        boolean reachable = true;
        for (MyLinkedList.Node n = map.getDotList().getHead(); n != null; n = n.next) {
            Dot dot = (Dot) n.value;
            reachable &= map.getGraph().bfs(Map.COLS + 1, dot.row * Map.COLS + dot.col) != null;
        }
        check("所有豆子都能走到，可以通关", reachable);
    }

    private static void testRank() {
        Leaderboard board = new Leaderboard();
        check("没有成绩时是第1名", board.getRank(0) == 1);
        for (int score : new int[]{300, 900, 500}) board.addScore(score);
        check("名次等于更高分的个数加1", board.getRank(1000) == 1 && board.getRank(500) == 2 && board.getRank(100) == 4);
        check("能查到已有的分数", board.contains(500) && !board.contains(501));
    }
}
