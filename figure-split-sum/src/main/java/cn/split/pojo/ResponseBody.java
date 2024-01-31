package cn.split.pojo;

import lombok.*;

import java.util.List;

/**
 * 响应体
 *
 * @author Administrator
 */
@Setter
@Getter
@Data
@AllArgsConstructor
@NoArgsConstructor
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

    private List<Integer> parentNumberList;

}
