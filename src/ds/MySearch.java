package ds;

public class MySearch {
    /**
     * 判断数组中是否包含指定元素（降序有序数组二分查找）
     * @param arr 数组
     * @param size 有效元素个数
     * @param val 要查找的值
     * @return 是否包含该值
     */
    public static boolean contains(int[] arr, int size, int val) {
        int left = 0;
        int right = size - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] == val) {
                return true;
            }
            if (arr[mid] > val) {
                // 数组是降序的：中间值偏大，目标在右半边
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return false;
    }
}
