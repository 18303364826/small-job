package cn.split.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @author Administrator
 */
public class Utils {
    int recursionLimit = 1000; // 假设设置最大递归次数为1000次

    /**
     * 获取随机数集合
     *
     * @param total          随机数
     * @param count          拆分数量
     * @param sonSplitNumber 子拆分数量
     * @return 随机数集合
     */
    public static List<Integer> generateRandomSplits(Integer total, int count, int sonSplitNumber, int maxAttempts) {
        Random random = new Random();
        List<Integer> splits = new ArrayList<>(count);

        Integer remaining = total;
        int attempts = 0;

        while (attempts < maxAttempts) {
            // Reset the list and start again if we've made an attempt already
            if (attempts > 0) {
                splits.clear();
                remaining = total;
            }

            try {
                while (splits.size() < count - 1) {
                    if (remaining == 1) {
                        break;
                    }
                    int randomSplit = random.nextInt(remaining / 2) + 1;
                    remaining -= randomSplit;
                    splits.add(randomSplit);
                }
                splits.add(remaining);

                // Check if the generated sequence satisfies the conditions
                if (splits.stream().noneMatch(split -> split < sonSplitNumber)
                        && splits.stream().mapToLong(Integer::longValue).sum() == total
                        && splits.size() == count) {
                    return splits; // Conditions met, so return the result
                }
            } catch (Exception e) {
                System.out.println("remaining = " + remaining);
                throw new RuntimeException(e);
            }

            attempts++;
        }

        throw new RuntimeException("Exceeded maximum attempts to generate a valid random split.");
    }
}
