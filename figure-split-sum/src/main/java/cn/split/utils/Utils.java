package cn.split.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @author Administrator
 */
public class Utils {

    public static List<Integer> splitNumber(int requestNumber, int parentSplitAmount) {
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
}
