package cn.split.service.impl;

import cn.split.pojo.FigureSplitSum;
import cn.split.pojo.responseBody;
import cn.split.service.FigureSplitSumService;
import cn.split.utils.Utils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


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
        List<Integer> sonSplitNumberList = new ArrayList<>();
        List<Integer> randomSplits = Utils.generateRandomSplits(requestFigure, splitNumber, sonSplitNumber);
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
}
