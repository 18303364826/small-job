package cn.split.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @author Administrator
 */
public class Utils {
    private static final Logger logger = LoggerFactory.getLogger(Utils.class);

    private static final Random RANDOM = new Random();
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
                if (splits.stream().noneMatch(split -> split < sonSplitNumber) && splits.stream().mapToLong(Integer::longValue).sum() == total && splits.size() == count) {
                    // Conditions met, so return the result
                    return splits;
                }
            } catch (Exception e) {
                System.out.println("remaining = " + remaining);
                throw new RuntimeException(e);
            }

            attempts++;
        }

        throw new RuntimeException("Exceeded maximum attempts to generate a valid random split.");
    }

    public static List<Integer> splitNumber(int parentNumber, int sonSplitAmount) {
        if (sonSplitAmount <= 0 || parentNumber <= 0) {
            throw new IllegalArgumentException("Invalid parameters: Total should be positive and exactly 2 for this problem.");
        }

        Random random = new Random();
        List<Integer> sonList = new ArrayList<>();
        // 随机生成第一个非零整数
        int firstNumber = Math.abs(random.nextInt(parentNumber / 2 + 1));
        sonList.add(firstNumber);

        // 计算第二个数，确保两者之和为负且绝对值等于sum
        int secondNumber = -parentNumber + firstNumber;
        sonList.add(secondNumber);
        logger.info("firstNumber1:{},secondNumber1:{}", firstNumber, secondNumber);
        // 随机决定第三个数的正负，但必须与前两个数不同以避免连续或重复
        boolean isNegativeThird = random.nextBoolean();
        int thirdNumber = isNegativeThird ? -Math.abs(random.nextInt(parentNumber / 4 + 1)) : Math.abs(random.nextInt(parentNumber / 4 + 1));
        while (thirdNumber == 0 || thirdNumber == firstNumber || thirdNumber == -secondNumber) {
            thirdNumber = isNegativeThird ? -Math.abs(random.nextInt(parentNumber / 4 + 1)) : Math.abs(random.nextInt(parentNumber / 4 + 1));
        }
        sonList.add(thirdNumber);
        logger.info("firstNumber:{},secondNumber:{},thirdNumber:{}", firstNumber, secondNumber, thirdNumber);
        return sonList;
    }

    public static List<Integer> getSonList(int parentNumber, int sonSplitAmount) {
        List<Integer> sonList;
        do {
            sonList = splitNumber(parentNumber, sonSplitAmount);
            System.err.println("sonList.size() = " + sonList.size());
        } while (!isValid(sonList, parentNumber, sonSplitAmount));
        return sonList;
    }

    public static boolean isValid(List<Integer> sonList, int parentNumber, int sonSplitAmount) {
        int sum = sonList.stream().mapToInt(Integer::intValue).sum();
        return sonList.size() == sonSplitAmount && sum < 0 && Math.abs(sum) == parentNumber && !sonList.contains(0);
    }
}
