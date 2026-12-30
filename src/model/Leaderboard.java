package model;

import ds.MySort;
import ds.MySearch;

public class Leaderboard {
    private int[] scores = new int[100]; // 假设最多100条记录
    private int size = 0;

    // 新分数加到末尾，再从高到低排序
    public void addScore(int score) {
        if (size < scores.length) {
            scores[size++] = score;
        }
        MySort.sort(scores, size); // 排序
    }

    // 查找
    public boolean contains(int score) {
        return MySearch.contains(scores, size, score);
    }

    // 名次：比它高的有几个，再加1
    public int getRank(int score) {
        int rank = 1;
        for (int i = 0; i < size; i++) {
            if (scores[i] > score) rank++;
        }
        return rank;
    }

    public int size() { return size; }

    public int[] getScores() {
        int[] arr = new int[size];
        System.arraycopy(scores, 0, arr, 0, size);
        return arr;
    }
}
