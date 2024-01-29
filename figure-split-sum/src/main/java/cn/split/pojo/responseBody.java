package cn.split.pojo;

import java.util.List;
import java.util.Map;

/**
 * 响应体
 */
public class responseBody {

    /**
     * 要计算的数字
     */
    private Long requestFigure;

    /**
     * 返回计算后的列表
     */
    private List<Map<Long, Long>> sumList;

    public Long getRequestFigure() {
        return requestFigure;
    }

    public void setRequestFigure(Long requestFigure) {
        this.requestFigure = requestFigure;
    }

    public List<Map<Long, Long>> getSumList() {
        return sumList;
    }

    public void setSumList(List<Map<Long, Long>> sumList) {
        this.sumList = sumList;
    }
}
