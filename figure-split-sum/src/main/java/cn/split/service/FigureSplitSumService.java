package cn.split.service;

import cn.split.pojo.FigureSplitSum;

import java.util.List;

public interface FigureSplitSumService {

    /**
     * 获取拆分和列表
     *
     * @param figureSplitSum 数字拆分请求体
     * @return 结果
     */
    Object splitSum(FigureSplitSum figureSplitSum);

    Object CumulativeCalculation(List<Long> tempParts);
}
