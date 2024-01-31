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
public class ResponseBody2 {

    /**
     * 要计算的数字
     */
    private Integer requestNumber;

    /**
     * 拆分列表
     */
    private List<Integer> parentNumberList;

}
