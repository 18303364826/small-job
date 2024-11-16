package cn.zht;

import cn.hutool.core.util.IdcardUtil;
import org.apache.commons.lang3.StringUtils;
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
import java.util.stream.Collectors;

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

    @Test
    public void test9() {
        List<Map<String, Object>> headlist = new ArrayList<>();

        // 示例数据
        Map<String, Object> map1 = new HashMap<>();
        map1.put("headid", "1");
        map1.put("paymentmethod", "A");
        headlist.add(map1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("headid", "2");
        map2.put("paymentmethod", "A");
        headlist.add(map2);

        Map<String, Object> map3 = new HashMap<>();
        map3.put("headid", "2");
        map3.put("paymentmethod", "A");
        headlist.add(map3);

        Map<String, Object> map4 = new HashMap<>();
        map4.put("headid", "3");
        map4.put("paymentmethod", "B");
        headlist.add(map4);

        Map<String, String> headidMap = headlist.stream().filter(map -> "A".equals(map.get("paymentmethod")) || "B".equals(map.get("paymentmethod")))  // 只筛选 paymentmethod 为 A 或 B 的记录
                .collect(Collectors.groupingBy(map -> map.get("paymentmethod").toString(),             // 以 paymentmethod 为分组键
                        Collectors.mapping(map -> "'" + Objects.toString(map.get("headid"), "") + "'",  // 转换 headid 并加单引号
                                Collectors.collectingAndThen(Collectors.toSet(),                    // 去重
                                        set -> set.stream().filter(id -> !id.isEmpty()).collect(Collectors.joining(","))  // 拼接成逗号分隔的字符串
                                ))));
        System.out.println("headidMap = " + headidMap);
    }

    @Test
    public void test10() {
        String sql = "";
        String starttime = "";
        String endtime = "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 如果开始时间和结束时间都为空，则设置默认时间区间为前 30 天
        if (StringUtils.isEmpty(starttime) && StringUtils.isEmpty(endtime)) {
            LocalDate today = LocalDate.now();
            LocalDate thirtyDaysAgo = today.minusDays(30);
            starttime = thirtyDaysAgo.format(formatter);
            endtime = today.format(formatter);
        }

        if (StringUtils.isNotEmpty(starttime)) {
            sql += " and a.shipdate >= '" + starttime + " 00:00:00'";
        }

        if (StringUtils.isNotEmpty(endtime)) {
            sql += " and a.shipdate < '" + endtime + " 23:59:59'";
        }
        System.err.println("sql = " + sql);
    }

    @Test
    public void test11() {
        String idcard = "510723199510063364";
        int ageByIdCard = IdcardUtil.getAgeByIdCard(idcard);
        System.out.println("ageByIdCard = " + ageByIdCard);
        String cityCodeByIdCard = IdcardUtil.getCityCodeByIdCard(idcard);
        System.out.println("cityCodeByIdCard = " + cityCodeByIdCard);
        String provinceByIdCard = IdcardUtil.getProvinceByIdCard(idcard);
        System.out.println("provinceByIdCard = " + provinceByIdCard);
    }

    @Test
    public void test12() throws Exception {
        String returnstatus = "";
        BigDecimal totalReturnqty = new BigDecimal("5");//退货数量
        BigDecimal totalConsignqty = new BigDecimal("7");//补发数量
        int compareTo = totalReturnqty.compareTo(totalConsignqty);
        if (compareTo == 0) {
            returnstatus = "G";//已补发
        } else if (compareTo > 0) {
            returnstatus = "F";//部分补发
        } else if (compareTo < 0) {
            throw new Exception("补发数量不能大于退货数量");
        }
        System.out.println("returnstatus = " + returnstatus);
    }

    @Test
    public void test13() {
        List<Map<String, Object>> productmaplist = new ArrayList<>();
        Map<String, Object> map1 = new HashMap<>();
        map1.put("productdate", "2024-11-12");
        map1.put("consignqty", "22");
        productmaplist.add(map1);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("productdate", "2024-11-12");
        map2.put("consignqty", "23");
        productmaplist.add(map2);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("productdate", "2024-11-13");
        map3.put("consignqty", "55");
        productmaplist.add(map3);
        /*//使用stream流将productmaplist中的productdate相同的数据的consignqty求和,并最终得到List<Map<String, Object>>,要求输出的map的key为productdate,value为求和后的consignqty
        List<Map<String, Object>> result = productmaplist.stream()
                .collect(Collectors.groupingBy(
                        map -> (String) map.get("productdate"),  // 按 productdate 分组
                        Collectors.mapping(
                                map -> new BigDecimal(String.valueOf(map.get("consignqty"))),  // 将 consignqty 转换为 BigDecimal
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)  // 累加 consignqty
                        )
                ))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("productdate", entry.getKey());
                    resultMap.put("consignqty", entry.getValue());
                    return resultMap;
                })
                .collect(Collectors.toList());
        System.out.println("result = " + result);*/
        //使用stream流将productmaplist中consignqty求和得到一个BigDecimal
        BigDecimal totalConsignqty = productmaplist.stream()
                .map(map -> new BigDecimal(String.valueOf(map.get("consignqty"))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("totalConsignqty = " + totalConsignqty);
    }

    @Test
    public void test14() {
        /*
        水旗,4.0000000000,5.0000000000
        工装(春夏）,6.0000000000,6.0000000000
        工装(春夏）,7.0000000000,7.0000000000
         */

        List<HashMap<String, Object>> itemqtyMapList = new ArrayList<>();
        HashMap<String, Object> map1 = new HashMap<>();
        map1.put("itemname", "水旗");
        map1.put("reissueqty", "6.0000000000");
        map1.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map1);
        HashMap<String, Object> map2 = new HashMap<>();
        map2.put("itemname", "工装(春夏）");
        map2.put("reissueqty", "4.0000000000");
        map2.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map2);
        HashMap<String, Object> map3 = new HashMap<>();
        map3.put("itemname", "工装(春夏）");
        map3.put("reissueqty", "4.0000000000");
        map3.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map3);

        String itemnameStr = itemqtyMapList.stream()
                .filter(map -> {
                    BigDecimal reissueQty = new BigDecimal(map.get("reissueqty").toString());
                    BigDecimal returnQty = new BigDecimal(map.get("returnqty").toString());
                    return reissueQty.compareTo(returnQty) == 0;        // 比较 reissueqty 和 returnqty 是否不相等
                })
                .map(map -> map.get("itemname").toString())             // 获取 itemname
                .filter(itemname -> !itemname.isEmpty())                // 过滤掉空的 itemname
                .distinct()                                             // 去重
                .collect(Collectors.joining(","));           // 拼接成逗号分隔的字符串
        System.out.println("itemnameStr = " + itemnameStr);
    }

    @Test
    public void test15() {
        List<HashMap<String, Object>> itemqtyMapList = new ArrayList<>();
        HashMap<String, Object> map1 = new HashMap<>();
        map1.put("itemname", "水旗");
        map1.put("reissueqty", "5.0000000000");
        map1.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map1);
        HashMap<String, Object> map2 = new HashMap<>();
        map2.put("itemname", "工装(春夏）");
        map2.put("reissueqty", "5.0000000000");
        map2.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map2);
        HashMap<String, Object> map3 = new HashMap<>();
        map3.put("itemname", "工装(春夏）");
        map3.put("reissueqty", "5.0000000000");
        map3.put("returnqty", "5.0000000000");
        itemqtyMapList.add(map3);
        // 检查是否所有 reissueqty 和 returnqty 都相等
        boolean allEqual = itemqtyMapList.stream()
                .allMatch(map -> {
                    BigDecimal reissueQty = new BigDecimal(map.get("reissueqty").toString());
                    BigDecimal returnQty = new BigDecimal(map.get("returnqty").toString());
                    return reissueQty.compareTo(returnQty) == 0;
                });

        System.out.println("allEqual: " + allEqual);
    }

}
