package cn.split.pojo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 响应体
 *
 * @author Administrator
 */
@Setter
@Getter
public class ResponseBody {

    /**
     * 要计算的数字
     */
    private Integer requestNumber;

    /**
     * 父级拆分数
     */
    private Integer parentNumber;

    /**
     * 返回计算后的列表
     */
    private List<Integer> sonNumberList;

}
