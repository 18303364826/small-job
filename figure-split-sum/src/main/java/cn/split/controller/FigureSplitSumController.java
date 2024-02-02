package cn.split.controller;

import cn.split.pojo.FigureSplitSum;
import cn.split.service.FigureSplitSumService;
import org.springframework.web.bind.annotation.PostMapping;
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
     * 数字拆分
     *
     * @param figureSplitSum 入参
     * @return 结果
     */
    @PostMapping("/list")
    public Object splitSum(FigureSplitSum figureSplitSum) {
        return figureSplitSumService.splitSum(figureSplitSum);
    }
}
