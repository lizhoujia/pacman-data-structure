package model;

import java.util.List;

public class Ghost {
    public int row, col;
    // 当前朝向，用来决定眼睛看向哪边
    public int dirRow = 0, dirCol = 0;

    public Ghost(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * 沿最短路径朝目标走一格。目标不可达时停在原地。
     */
    public void moveBFS(Map map, int targetRow, int targetCol) {
        int startId = row * Map.COLS + col;
        int targetId = targetRow * Map.COLS + targetCol;
        List<Integer> path = map.getGraph().bfs(startId, targetId);
        if (path != null && path.size() > 1) {
            int nextId = path.get(1);
            int newRow = nextId / Map.COLS;
            int newCol = nextId % Map.COLS;
            dirRow = newRow - row;
            dirCol = newCol - col;
            row = newRow;
            col = newCol;
        }
    }
}
