package cn.split.service.impl;

import cn.split.pojo.FigureSplitSum;
import cn.split.pojo.responseBody;
import cn.split.service.FigureSplitSumService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author zht
 */
@Service
public class FigureSplitSumServiceImpl implements FigureSplitSumService {

    /**
     * 获取拆分和列表
     *
     * @param request 数字拆分请求体
     * @return 结果
     */
    @Override
    public Object splitSum(FigureSplitSum request) {
// 初始化响应体
        responseBody response = new responseBody();

        // 获取要拆分的数字
        Integer requestFigure = request.getRequestFigure();
        // 获取拆分的数量
        int splitNumber = request.getSplitNumber();

        int sonSplitNumber = request.getSonSplitNumber();

        if (splitNumber <= 0 || requestFigure < splitNumber) {
            throw new IllegalArgumentException("Invalid arguments: splitNumber should be positive and less than or equal to the requestFigure");
        }

        List<Integer> randomSplits = generateRandomSplits(requestFigure, splitNumber, sonSplitNumber);
        List<Map<Integer, Integer>> sumList = new ArrayList<>();
        Map<Integer, Integer> currentMap = new HashMap<>(16);
        for (Integer number : randomSplits) {
            currentMap.put(number, number);
        }
        sumList.add(currentMap);

        response.setRequestFigure(requestFigure);
        response.setSumList(sumList);

        return response;
    }

    /**
     * 获取随机数集合
     *
     * @param total          随机数
     * @param count          拆分数量
     * @param sonSplitNumber 子拆分数量
     * @return 随机数集合
     */
    public static List<Integer> generateRandomSplits(Integer total, int count, int sonSplitNumber) {
        Random random = new Random();
        List<Integer> splits = new ArrayList<>(count);

        Integer remaining = total;
        while (splits.size() < count - 1) {
            // 随机值范围从1到剩余数值的一半
            int randomSplit = random.nextInt(remaining / 2) + 1;
            remaining -= randomSplit;
            splits.add(randomSplit);
        }
        // 最后一个数直接用剩余的数值填满
        splits.add(remaining);

        // 检查总和是否正确
        if (splits.stream().anyMatch(split -> split < sonSplitNumber) || splits.stream().mapToLong(Integer::longValue).sum() != total) {
            // 如果不正确，重新生成（这里可以优化为循环直至满足条件为止）
            return generateRandomSplits(total, count, sonSplitNumber);
        }
        return splits;
    }

}
