package cn.split.service.impl;

import cn.split.pojo.FigureSplitSum;
import cn.split.pojo.responseBody;
import cn.split.service.FigureSplitSumService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FigureSplitSumServiceImpl implements FigureSplitSumService {

    /**
     * 获取拆分和列表
     *
     * @param figureSplitSum 数字拆分请求体
     * @return 结果
     */
    @Override
    public Object splitSum(FigureSplitSum figureSplitSum) {
        if (figureSplitSum.getRequestFigure() <= 0 || figureSplitSum.getSplitNumber() <= 0 ||
                figureSplitSum.getRequestFigure() < figureSplitSum.getSplitNumber()) {
            throw new IllegalArgumentException("Invalid requestFigure or splitNumber");
        }

        Random random = new Random();
        List<Map<Long, Long>> sumList = new ArrayList<>();
        Map<Long, Long> resultMap = new HashMap<>();

        long totalSum = figureSplitSum.getRequestFigure();
        int splitNumber = figureSplitSum.getSplitNumber();

        // 初始化一个临时列表，用于累积随机生成的数值
        List<Long> tempParts = new ArrayList<>(splitNumber);

        for (int i = 0; i < splitNumber - 1; i++) {
            long part = random.nextInt((int)(totalSum / splitNumber) + 1); // 随机数范围从1到剩余可分配的最大值
            tempParts.add(part);
            totalSum -= part;
        }
        // 添加最后一部分，确保总和准确无误
        tempParts.add(totalSum);

        // 对临时列表进行排序，并累计求和
        Collections.sort(tempParts);
        long currentSum = 0;
        for (int i = 0; i < tempParts.size(); i++) {
            currentSum += tempParts.get(i);
            // 如果当前累积和大于目标总和，则从下一个较大的数中借位
            while (currentSum > totalSum && i < tempParts.size() - 1) {
                long difference = currentSum - totalSum;
                tempParts.set(i + 1, tempParts.get(i + 1) + difference);
                tempParts.set(i, tempParts.get(i) - difference);
                currentSum -= difference;
            }
        }
        System.err.println("tempParts = " + tempParts);
        Object obj = this.CumulativeCalculation(tempParts);
        // 将临时列表中的数据放入Map中，并随机打乱顺序后添加到sumList中
        for (long part : tempParts) {
            resultMap.put((long) (resultMap.size() + 1), part);
        }
        sumList.add(resultMap);

        responseBody response = new responseBody();
        response.setRequestFigure(figureSplitSum.getRequestFigure());
        response.setSumList(sumList);

        return response;
    }

    @Override
    public Object CumulativeCalculation(List<Long> tempParts) {
        for (Long tempPart : tempParts) {
            List<Long> longs = randomSplitToZero(tempPart, 5);
            System.out.println("longs = " + longs);
        }
        return null;
    }

    public List<Long> randomSplitToZero(long total, int splitNumber) {
        if (splitNumber <= 0 || splitNumber > total * 2 + 1) {
            throw new IllegalArgumentException("Invalid splitNumber");
        }

        Random random = new Random();
        List<Long> parts = new ArrayList<>(splitNumber);

        while (total != 0 && parts.size() < splitNumber - 1) {
            long value = Math.abs(random.nextInt((int) total * 2) + 1); // 随机生成一个1到(2*剩余总和)之间的正整数
            long oppositeValue = -value; // 对应的负数

            parts.add(value);
            parts.add(oppositeValue);

            total -= value + oppositeValue;
        }

        // 处理最后一个数使得所有数字之和为零
        long lastValue = total;
        parts.add(lastValue);

        return parts;
    }
}
