package cn.zht;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TestController {
    Logger logger = LoggerFactory.getLogger(TestController.class);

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

    @Test
    public void test5() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("xxc", 2);
        logger.info("现成V型出v", "sderg" + map);
    }

    /**
     * (月初)时间查询列表
     * 当前日期前24个月月初的时间列表,格式(yyyy-MM-dd HH:mm:ss)
     * 返回 List<Map<String, String>> 格式，Map 中键为月份，值为月份月初时间
     */
    @Test
    public void test6() {
        logger.info("当前月份向前推算24个月,格式(yyyy-MM-dd HH:mm:ss)");
        List<Map<String, String>> startTimeQueryList = new ArrayList<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        LocalDate currentDate = LocalDate.now();

        for (int i = 0; i < 24; i++) {
            LocalDate date = currentDate.minusMonths(i);
            String value = date.format(monthFormatter);
            LocalDate localDate = date.withDayOfMonth(1);
            String format = localDate.format(monthFormatter);
            System.err.println("format = " + format);
            // 获取当前月的第一天，并设置时间为 00:00:00
            LocalDateTime startOfMonth = date.withDayOfMonth(1).atStartOfDay();
            String code = startOfMonth.format(dateTimeFormatter);

            Map<String, String> dateMap = new HashMap<>();
            dateMap.put("code", code);
            dateMap.put("value", value);
            startTimeQueryList.add(dateMap);
        }

        logger.info("时间列表: {}", startTimeQueryList);
    }

    @Test
    public void test7() {
        logger.info("当前月份向前推算24个月,格式(yyyy-MM-dd HH:mm:ss)");
        List<Map<String, String>> endTimeQueryList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        LocalDate currentDate = LocalDate.now();

        for (int i = 0; i < 24; i++) {
            LocalDate date = currentDate.minusMonths(i);
            String value = date.format(formatter);

            // 获取当前月的最后一天
            LocalDate lastDayOfMonth = date.withDayOfMonth(date.lengthOfMonth());
            String format = lastDayOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            System.err.println("format = " + format);
            String code = lastDayOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59";

            Map<String, String> dateMap = new HashMap<>();
            dateMap.put("code", code);
            dateMap.put("value", value);
            endTimeQueryList.add(dateMap);
        }

        logger.info("时间列表: {}", endTimeQueryList);
    }

    @Test
    public void test8() {
        Object str = null;
        String xxx = (String) str;
        System.out.println("xxx = " + xxx);
        String format = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        System.out.println("format = " + format);
    }

}
