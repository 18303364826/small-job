package cn.split.utils;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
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
                if (/*splits.stream().noneMatch(split -> split < sonSplitNumber)
                        && */splits.stream().mapToLong(Integer::longValue).sum() == total && splits.size() == count) {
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


    public static boolean isValid(List<Integer> sonList, int parentNumber, int sonSplitAmount) {
        int sum = sonList.stream().mapToInt(Integer::intValue).sum();
        return sonList.size() == sonSplitAmount && sum < 0 && Math.abs(sum) == parentNumber && !sonList.contains(0);
    }

    public static List<Integer> getSonList(int parentNumber, int sonSplitAmount) {
        List<Integer> sonList;
        do {
            sonList = Utils.splitNumber(parentNumber, sonSplitAmount);
        } while (!isValid(sonList, parentNumber, sonSplitAmount));
        System.err.println("sonList.size() = " + sonList.size());
        System.out.println("sonListSum(sonList) = " + sonListSum(sonList));
        return sonList;
    }

    private static List<Integer> splitNumber(int parentNumber, int sonSplitAmount) {
        List<Integer> sonList = new ArrayList<>();
        //随机数
        int randomNum;
        //未处理的数
        for (int i = 0; i < sonSplitAmount; i++) {
            randomNum = RandomUtil.randomInt(1, parentNumber / 2);
            int sonListSize = sonList.size();
            //检查是否为偶数
            if (NumberUtil.isEven(sonListSize)) {
                randomNum = -randomNum;
            }
            if (sonSplitAmount - sonListSize == 1) {
                int sonListSum = sonListSum(sonList);
                // 负数与否
                boolean negate = String.valueOf(sonListSum).startsWith("-");
                if (negate) {
                    randomNum = -(parentNumber + sonListSum);
                } else {
                    randomNum = -(parentNumber + sonListSum);
                }
                logger.info("sonListSum: {}", sonListSum);
            }
            logger.info("sonListSize:{}", sonListSize);
            logger.info("i:{}", i);
            sonList.add(randomNum);
        }
        System.out.println("sonList = " + sonList);
        return sonList;
    }

    public static int sonListSum(List<Integer> sonList) {
        return sonList.stream().mapToInt(Integer::intValue).sum();
    }


    public static List<Integer> splitNumber1(int requestNumber, int parentSplitAmount) {
        List<Integer> parentNumberList = new ArrayList<>();
        Random random = new Random();

        // 确保requestNumber的最后一位是0
        requestNumber -= requestNumber % 10;

        // 拆分数字，保证累加和等于requestNumber
        for (int i = 0; i < parentSplitAmount - 1; i++) {
            int randomNumber = random.nextInt(requestNumber / (parentSplitAmount - i - 1) / 10) + 1;
            // 确保拆分出的数字最后一位为0
            parentNumberList.add(randomNumber * 10);
            requestNumber -= randomNumber * 10;
        }
        // 最后一个数字直接取剩余的requestNumber
        parentNumberList.add(requestNumber);

        return parentNumberList;
    }

    public static void main(String[] args) {
        int requestNumber = 9990;
        int parentSplitAmount = 600;

        List<Integer> parentNumberList = splitNumber1(requestNumber, parentSplitAmount);

        // 打印结果
        System.out.println("拆分后的数字列表：" + parentNumberList);
        System.out.println("拆分后的数字累加和：" + parentNumberList.stream().mapToInt(Integer::intValue).sum());

        // 检查最后一位是否为0
        boolean allEndWithZero = parentNumberList.stream().allMatch(num -> num % 10 == 0);
        System.out.println("所有元素最后一位是否为0：" + allEndWithZero);
    }
}
