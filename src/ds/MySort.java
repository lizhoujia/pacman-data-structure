package ds;

public class MySort {
    /**
     * 对数组进行降序排序
     * @param arr 待排序数组
     * @param size 有效元素个数
     */
    public static void sort(int[] arr, int size) {
        // 冒泡排序：每一轮从后往前比较，把剩余部分的最大值冒到最前面
        for (int i = 0; i < size - 1; i++) {
            boolean swapped = false;
            for (int j = size - 1; j > i; j--) {
                if (arr[j] > arr[j - 1]) {
                    int tmp = arr[j];
                    arr[j] = arr[j - 1];
                    arr[j - 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) {
                // 这一轮没有交换，说明已经有序，提前结束
                break;
            }
        }
    }
}
