package cn.zht;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public class WorkTimeSplitter {

    public static void main(String[] args) {
        String worktime = "0.367";
        String[] worktimeArr = splitWorktime(worktime, 1);

        System.out.println(Arrays.toString(worktimeArr)); // 输出结果
    }

    /**
     * 将worktime分成n份，并确保总和等于worktime
     *
     * @param worktime 要分割的工时
     * @param n        分成的份数
     * @return 分割后的工时数组
     */
    public static String[] splitWorktime(String worktime, int n) {
        // 将worktime转换为BigDecimal
        BigDecimal totalWorktime = new BigDecimal(worktime);
        BigDecimal[] worktimeArr = new BigDecimal[n];

        // 计算每份的基础值
        BigDecimal baseValue = totalWorktime.divide(BigDecimal.valueOf(n), 3, RoundingMode.DOWN);

        // 计算余数
        BigDecimal remainder = totalWorktime.subtract(baseValue.multiply(BigDecimal.valueOf(n)));

        // 分配基础值给每一份
        for (int i = 0; i < n; i++) {
            worktimeArr[i] = baseValue;
        }

        // 将余数分配给前几份
        for (int i = 0; i < remainder.multiply(BigDecimal.valueOf(1000)).intValue(); i++) {
            worktimeArr[i] = worktimeArr[i].add(BigDecimal.valueOf(0.001));
        }

        // 将BigDecimal数组转换为String数组
        String[] resultArr = new String[n];
        for (int i = 0; i < n; i++) {
            resultArr[i] = worktimeArr[i].setScale(3, RoundingMode.HALF_UP).toString();
        }

        return resultArr;
    }
}

