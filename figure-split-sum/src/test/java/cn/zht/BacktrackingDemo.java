package cn.zht;

import java.util.ArrayList;
import java.util.List;

public class BacktrackingDemo {

    public static void main(String[] args) {
        int[] nums = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
        List<List<Integer>> result = permute(nums);
        System.out.println(result);
    }

    public static List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        boolean[] used = new boolean[nums.length];
        backtrack(nums, used, new ArrayList<>(), result);
        return result;
    }

    private static void backtrack(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> result) {

        // 终止条件：路径长度等于数组长度
        if (path.size() == nums.length) {
            result.add(new ArrayList<>(path));
            return;
        }

        // 遍历选择列表
        for (int i = 0; i < nums.length; i++) {

            // 剪枝：已使用的元素不能再用
            if (used[i]) {
                continue;
            }

            // 1️⃣ 做选择
            used[i] = true;
            path.add(nums[i]);

            // 2️⃣ 进入下一层决策
            backtrack(nums, used, path, result);

            // 3️⃣ 撤销选择（回溯）
            used[i] = false;
            path.remove(path.size() - 1);
        }
    }
}
