package cn.split.pojo;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 请求体
 *
 * @author Administrator
 */
@Setter
@Getter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FigureSplitSum implements Serializable {

    private static final long serialVersionUID = -1242493306307174690L;

    /**
     * 要计算的数字
     */
    private Integer requestNumber;

    /**
     * 父拆分个数
     */
    private Integer parentSplitAmount;

    /**
     * 子拆分数
     */
    private Integer sonSplitAmount;

    private List<Integer> requestNumberList;

}
