package cn.split.service.impl;

import cn.split.pojo.FigureSplitSum;
import cn.split.pojo.ResponseBody;
import cn.split.service.FigureSplitSumService;
import cn.split.utils.ResultObject;
import cn.split.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


/**
 * @author zht
 */
@Service
public class FigureSplitSumServiceImpl implements FigureSplitSumService {
    private static final Logger logger = LoggerFactory.getLogger(FigureSplitSumServiceImpl.class);

    /**
     * 数字拆分
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    @Override
    public Object splitSum(FigureSplitSum figureSplitSum) {
        // 获取要拆分的数字列表
        List<Integer> requestNumberList = figureSplitSum.getRequestNumberList();
        // 获取拆分的数量
        int parentSplitAmount = figureSplitSum.getParentSplitAmount();
        List<ResponseBody> responseBodyList = new ArrayList<>();
        for (Integer requestNumber : requestNumberList) {
            List<Integer> parentNumberList;
            try {
                parentNumberList = Utils.splitNumber(requestNumber, parentSplitAmount);
                boolean allEndWithZero = parentNumberList.stream().allMatch(num -> num % 10 == 0);
                // 打印结果
                logger.info("拆分后的数字列表：{}", parentNumberList);
                logger.info("拆分后的数字累加和：{},", parentNumberList.stream().mapToInt(Integer::intValue).sum());
                // 检查最后一位是否为0
                logger.info("所有元素最后一位是否为0：{}", allEndWithZero);
            } catch (Exception e) {
                e.printStackTrace();
                logger.error("异常：{}", "递归异常");
                return ResultObject.wrapError("当前数据无法拆分，请减少拆分个数或增大拆分数");
            }

            ResponseBody res = new ResponseBody();
            res.setRequestNumber(requestNumber);
            Random random = new Random();
            for (int i = 0; i < parentNumberList.size(); i++) {
                // 随机决定是否改变当前元素的符号
                if (random.nextBoolean()) {
                    parentNumberList.set(i, -parentNumberList.get(i));
                }
            }
            res.setParentNumberList(parentNumberList);
            responseBodyList.add(res);
        }
        return ResultObject.wrapData(responseBodyList);
    }
}
