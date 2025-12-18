package cn.sort;

public class QuickSort {
    // 排序核心方法
    public void sort(int[] nums) {
        if (nums == null || nums.length <= 1) {
            return;
        }
        quickSort(nums, 0, nums.length - 1);
    }

    private void quickSort(int[] nums, int left, int right) {
        // 小数据规模用插入排序（阈值设为15）
        if (right - left <= 15) {
            insertionSort(nums, left, right);
            return;
        }
        // 三数取中选基准
        int pivot = medianOfThree(nums, left, right);
        // 三路分区
        int[] p = partition(nums, left, right, pivot);
        quickSort(nums, left, p[0] - 1);  // 小于pivot的区间
        quickSort(nums, p[1] + 1, right); // 大于pivot的区间
    }

    // 三数取中：左、中、右三个位置的中位数作为pivot
    private int medianOfThree(int[] nums, int left, int right) {
        int mid = left + (right - left) / 2;
        // 调整顺序：nums[left] <= nums[mid] <= nums[right]
        if (nums[left] > nums[mid]) {
            swap(nums, left, mid);
        }
        if (nums[left] > nums[right]) {
            swap(nums, left, right);
        }
        if (nums[mid] > nums[right]) {
            swap(nums, mid, right);
        }
        // 把基准放到左边界（方便后续分区）
        swap(nums, mid, left);
        return nums[left];
    }

    // 三路分区：返回[等于区左边界, 等于区右边界]
    private int[] partition(int[] nums, int left, int right, int pivot) {
        int i = left + 1; // 遍历指针
        int lt = left;    // 小于区右边界
        int gt = right;   // 大于区左边界
        while (i <= gt) {
            if (nums[i] < pivot) {
                swap(nums, i++, lt++);
            } else if (nums[i] > pivot) {
                swap(nums, i, gt--);
            } else {
                i++;
            }
        }
        return new int[]{lt, gt};
    }

    // 局部插入排序（针对[left, right]区间）
    private void insertionSort(int[] nums, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int temp = nums[i];
            int j = i - 1;
            while (j >= left && nums[j] > temp) {
                nums[j + 1] = nums[j];
                j--;
            }
            nums[j + 1] = temp;
        }
    }

    // 交换数组元素
    private void swap(int[] nums, int i, int j) {
        int temp = nums[i];
        nums[i] = nums[j];
        nums[j] = temp;
    }

    // 打印数组
    private void printArray(int[] nums) {
        for (int num : nums) {
            System.out.print(num + " ");
        }
        System.out.println();
    }

    // 测试主方法
    public static void main(String[] args) {
        QuickSort quickSort = new QuickSort();
        int[] nums = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5};
        System.out.println("排序前：");
        quickSort.printArray(nums);
        quickSort.sort(nums);
        System.out.println("排序后：");
        quickSort.printArray(nums);
    }
    /*
    * 1
    * 2
    * */
}