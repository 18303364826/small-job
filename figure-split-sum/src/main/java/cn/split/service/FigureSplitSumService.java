package cn.split.service;

import cn.split.pojo.FigureSplitSum;

/**
 * @author Administrator
 */
public interface FigureSplitSumService {

    /**
     * 获取拆分和列表
     *
     * @param figureSplitSum 数字拆分请求体
     * @return 结果
     */
    Object splitSum(FigureSplitSum figureSplitSum);

    /**
     * 数字拆分新需求
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    Object list2obj(FigureSplitSum figureSplitSum);

    /**
     * 数字拆分新需求
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    Object list3obj(FigureSplitSum figureSplitSum);
}
