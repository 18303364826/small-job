package cn.split.controller;

import cn.split.pojo.FigureSplitSum;
import cn.split.service.FigureSplitSumService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 数字计算controller
 *
 * @author Administrator
 */
@RestController
@RequestMapping("/split/sum")
public class FigureSplitSumController {

    @Resource
    private FigureSplitSumService figureSplitSumService;

    /**
     * 获取拆分和列表
     *
     * @param figureSplitSum 数字拆分请求体
     * @return 结果
     */
    @PostMapping("/list")
    public Object splitSumList(@RequestBody FigureSplitSum figureSplitSum) {
        return figureSplitSumService.splitSum(figureSplitSum);
    }

    /**
     * 数字拆分新需求
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    @PostMapping("/list2obj")
    public Object list2obj(FigureSplitSum figureSplitSum) {
        return figureSplitSumService.list2obj(figureSplitSum);
    }

    /**
     * 数字拆分新需求
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    @PostMapping("/list3obj")
    public Object list3obj(FigureSplitSum figureSplitSum) {
        return figureSplitSumService.list3obj(figureSplitSum);
    }
}
