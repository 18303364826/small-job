package cn.zht;

import com.alibaba.fastjson2.JSON;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorktimeSplit {

    public static List<HashMap<String, String>> worktimeSplit(String[] answeruserArr, String worktime) {
        List<HashMap<String, String>> resultList = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        int length = answeruserArr.length;
        //将worktime乘1000除length得到的工时
        for (int i = 0; i < answeruserArr.length; i++) {
            map.put("answeruser", answeruserArr[i]);

        }

        return resultList;
    }

    public static void main(String[] args) {
        String[] answeruserArr = {"zht", "wcc", "hxf"};
        String worktime = "0.375";
        List<HashMap<String, String>> mapList = worktimeSplit(answeruserArr, worktime);
        System.out.println(mapList);
    }

    @Test
    public void test() {
        int n = 3;
        String worktime = "0.365";
        // 将worktime转换为BigDecimal
        BigDecimal totalWorktime = new BigDecimal(worktime);
        BigDecimal[] worktimeArr = new BigDecimal[n];

        // 计算每份的基础值
        BigDecimal baseValue = totalWorktime.divide(BigDecimal.valueOf(n), 3, RoundingMode.DOWN);

        // 计算余数
        BigDecimal remainder = totalWorktime.subtract(baseValue.multiply(BigDecimal.valueOf(n)));

        // 分配基础值给每一份
        for (int i = 0; i < n; i++) {
            worktimeArr[i] = baseValue;
        }

        // 将余数分配给前几份
        for (int i = 0; i < remainder.scale(); i++) {
            worktimeArr[i] = worktimeArr[i].add(BigDecimal.valueOf(0.001));
        }

        // 将BigDecimal数组转换为String数组
        String[] resultArr = new String[n];
        for (int i = 0; i < n; i++) {
            resultArr[i] = worktimeArr[i].setScale(3, RoundingMode.HALF_UP).toString();
        }
        System.out.println("resultArr = " + JSON.toJSONString(resultArr));
    }
}
