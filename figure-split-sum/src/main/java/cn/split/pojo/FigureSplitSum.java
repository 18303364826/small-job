package cn.split.pojo;

/**
 * 请求体
 */
public class FigureSplitSum {

    /**
     * 要计算的数字
     */
    private Long requestFigure;

    /**
     * 拆分个数
     */
    private Integer splitNumber;

    private Integer sonSplitNumber;

    public Long getRequestFigure() {
        return requestFigure;
    }

    public void setRequestFigure(Long requestFigure) {
        this.requestFigure = requestFigure;
    }

    public Integer getSplitNumber() {
        return splitNumber;
    }

    public void setSplitNumber(Integer splitNumber) {
        this.splitNumber = splitNumber;
    }

    public Integer getSonSplitNumber() {
        return sonSplitNumber;
    }

    public void setSonSplitNumber(Integer sonSplitNumber) {
        this.sonSplitNumber = sonSplitNumber;
    }
}
