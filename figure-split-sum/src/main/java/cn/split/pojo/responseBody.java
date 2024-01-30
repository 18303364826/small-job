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
    private Integer requestFigure;

    /**
     * 返回计算后的列表
     */
    private List<Map<Integer, Integer>> sumList;

    public Integer getRequestFigure() {
        return requestFigure;
    }

    public void setRequestFigure(Integer requestFigure) {
        this.requestFigure = requestFigure;
    }

    public List<Map<Integer, Integer>> getSumList() {
        return sumList;
    }

    public void setSumList(List<Map<Integer, Integer>> sumList) {
        this.sumList = sumList;
    }
}
