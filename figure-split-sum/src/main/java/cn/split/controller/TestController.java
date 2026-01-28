package cn.split.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestController {
    public List<Map<String, String>> getSourceTypeList(String menusource) throws Exception {
        List<Map<String, String>> reMaps = new ArrayList<>();
        if (menusource.equals("purcustship")) {//门店到货来源
            String[] codeArr = {"A", "C", "D", "E", "F"};
            String[] valueArr = {"自定义", "采购订单", "销售接收", "POS采购到货", "小程序到货"};
            for (int i = 0; i < valueArr.length; i++) {
                HashMap reMap = new HashMap();
                reMap.put("code", codeArr[i]);
                reMap.put("value", valueArr[i]);
                reMaps.add(reMap);
            }
        } else if (menusource.equals("purship")) {
            //采购到货来源
            String[] codeArr = {"A", "B", "C"};
            String[] valueArr = {"自定义", "双汇erp读入", "采购订单"};

            for (int i = 0; i < valueArr.length; i++) {
                HashMap reMap = new HashMap();
                reMap.put("code", codeArr[i]);
                reMap.put("value", valueArr[i]);
                reMaps.add(reMap);
            }
        }
        return reMaps;
    }

    public static void main(String[] args) {
        
        
        
    }
    
}
