package cn.split.pojo;

import lombok.Getter;
import lombok.Setter;

/**
 * 请求体
 *
 * @author Administrator
 */
@Setter
@Getter
public class FigureSplitSum {

    /**
     * 要计算的数字
     */
    private Integer requestFigure;

    /**
     * 拆分个数
     */
    private Integer splitNumber;

    /**
     * 子拆分数
     */
    private Integer sonSplitNumber;

}
