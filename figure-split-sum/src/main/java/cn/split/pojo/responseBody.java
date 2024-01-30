package cn.split.pojo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 响应体
 * @author Administrator
 */
@Setter
@Getter
public class responseBody {

    /**
     * 要计算的数字
     */
    private Integer requestFigure;

    /**
     * 返回计算后的列表
     */
    private List<Integer> sumList;

}
