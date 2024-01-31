package cn.split.service.impl;

import cn.split.pojo.FigureSplitSum;
import cn.split.pojo.ResponseBody;
import cn.split.pojo.ResponseBody2;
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
     * 获取拆分和列表
     *
     * @param request 数字拆分请求体
     * @return 结果
     */
    @Override
    public Object splitSum(FigureSplitSum request) {
        // 获取要拆分的数字
        Integer requestNumber = request.getRequestNumber();
        // 获取拆分的数量
        int parentSplitAmount = request.getParentSplitAmount();

        int sonSplitAmount = request.getSonSplitAmount();

        if (parentSplitAmount <= 0 || requestNumber < parentSplitAmount) {
            logger.error("无效参数：parentSplitAmount:{} 应为正数且小于或等于 requestNumber:{}", parentSplitAmount, requestNumber);
            return ResultObject.wrapError("当前数据无法拆分，请更换拆分个数或增大拆分数或减小子拆分数");
        }
        List<Integer> parentNumberList;
        try {
            parentNumberList = Utils.generateRandomSplits(requestNumber, parentSplitAmount, sonSplitAmount, 100);
            logger.info("第一次拆分集合randomSplits:{}", parentNumberList);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("异常：{}", "递归异常");
            return ResultObject.wrapError("当前数据无法拆分，请更换拆分个数或增大拆分数或减小子拆分数");
        }
        List<ResponseBody> responseBodyList = new ArrayList<>();
        for (Integer parentNumber : parentNumberList) {
            // 初始化响应体
            ResponseBody responseBody = new ResponseBody();
            List<Integer> sonNumberList = Utils.getSonList(parentNumber, sonSplitAmount);
            responseBody.setRequestNumber(requestNumber);
            responseBody.setParentNumber(parentNumber);
            responseBody.setSonNumberList(sonNumberList);
            responseBodyList.add(responseBody);
            System.err.println("----------------------------------");
            System.err.println("parentNumber = " + parentNumber);
            System.err.println("sonList = " + sonNumberList);
            System.err.println("----------------------------------");
        }
        return ResultObject.wrapData(responseBodyList);
    }

    /**
     * 数字拆分新需求
     *
     * @param request 入参
     * @return 结果
     */
    @Override
    public Object list2obj(FigureSplitSum request) {
        // 获取要拆分的数字
        Integer requestNumber = request.getRequestNumber();
        // 获取拆分的数量
        int parentSplitAmount = request.getParentSplitAmount();

        int tempNum = requestNumber / 10;
        if (parentSplitAmount <= 0 || requestNumber < parentSplitAmount || tempNum < parentSplitAmount) {
            logger.error("无效参数：parentSplitAmount:{} 应为正数且小于或等于 requestNumber:{}", parentSplitAmount, requestNumber);
            return ResultObject.wrapError("当前数据无法拆分，请减少拆分个数或增大拆分数");
        }
        List<Integer> parentNumberList;
        try {
            parentNumberList = Utils.generateRandomSplits(requestNumber / 10, parentSplitAmount, 0, 100);
            logger.info("第一次拆分集合randomSplits:{}", parentNumberList);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("异常：{}", "递归异常");
            return ResultObject.wrapError("当前数据无法拆分，请减少拆分个数或增大拆分数");
        }
        ResponseBody2 res2 = new ResponseBody2();
        res2.setRequestNumber(requestNumber);
        Random random = new Random();
        for (int i = 0; i < parentNumberList.size(); i++) {
            parentNumberList.set(i, parentNumberList.get(i) * 10);
            // 随机决定是否改变当前元素的符号
            if (random.nextBoolean()) {
                parentNumberList.set(i, -parentNumberList.get(i));
            }
        }
        res2.setParentNumberList(parentNumberList);
        return ResultObject.wrapData(res2);
    }

    /**
     * 数字拆分新需求
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    @Override
    public Object list3obj(FigureSplitSum figureSplitSum) {
        // 获取要拆分的数字列表
        List<Integer> requestNumberList = figureSplitSum.getRequestNumberList();
        // 获取拆分的数量
        int parentSplitAmount = figureSplitSum.getParentSplitAmount();
        List<ResponseBody2> responseBody2List = new ArrayList<>();
        for (Integer requestNumber : requestNumberList) {
            int tempNum = requestNumber / 10;
            if (parentSplitAmount <= 0 || requestNumber < parentSplitAmount || tempNum < parentSplitAmount) {
                logger.error("无效参数：parentSplitAmount:{} 应为正数且小于或等于 requestNumber:{}", parentSplitAmount, requestNumber);
                return ResultObject.wrapError("当前数据无法拆分，请减少拆分个数或增大拆分数");
            }
            List<Integer> parentNumberList;
            try {
                parentNumberList = Utils.generateRandomSplits(requestNumber / 10, parentSplitAmount, 0, 100);
                logger.info("第一次拆分集合randomSplits:{}", parentNumberList);
            } catch (Exception e) {
                e.printStackTrace();
                logger.error("异常：{}", "递归异常");
                return ResultObject.wrapError("当前数据无法拆分，请减少拆分个数或增大拆分数");
            }

            ResponseBody2 res2 = new ResponseBody2();
            res2.setRequestNumber(requestNumber);
            Random random = new Random();
            for (int i = 0; i < parentNumberList.size(); i++) {
                parentNumberList.set(i, parentNumberList.get(i) * 10);
                // 随机决定是否改变当前元素的符号
                if (random.nextBoolean()) {
                    parentNumberList.set(i, -parentNumberList.get(i));
                }
            }
            res2.setParentNumberList(parentNumberList);
            responseBody2List.add(res2);
        }
        return ResultObject.wrapData(responseBody2List);
    }
}
