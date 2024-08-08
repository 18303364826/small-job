package cn.zht;

import org.junit.Test;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class TestController {
    @Test
    public void test1() {
        double a = 0.1;
        double b = 0.2;
        double res = a + b;
        System.out.println("res = " + res);
        String format = String.format("%.2f", res);
        System.out.println("format = " + format);
        BigDecimal biga = new BigDecimal(String.valueOf(a));
        BigDecimal bigb = new BigDecimal(String.valueOf(b));
        BigDecimal bigres = biga.add(bigb);
        System.out.println("bigres = " + bigres);
    }

    @Test
    public void test2() {
        Map<String, String> map = new HashMap<>();
        map.put("b", "2");
        map.put("a", "1");
        System.out.println("map = " + map);

        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("b", "2");
        linkedHashMap.put("a", "1");
        linkedHashMap.put("a", "3");
        System.out.println("linkedHashMap = " + linkedHashMap);
    }

    @Test
    public void test3() {
        Map<String, Object> map = new HashMap<>();
        map.put("originalorderno", null);
        String originalorderno = (String) map.get("originalorderno");
        System.out.println("originalorderno = " + originalorderno);
    }

    @Test
    public void test4() {
        HashMap<String, Object> map = new HashMap<>();
//        map.put("xxc", 2);
        if (CollectionUtils.isEmpty(map)) {
            System.out.println("111");
        } else {
            System.out.println("222");
        }
    }

}
