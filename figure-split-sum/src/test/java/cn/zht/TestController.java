package cn.zht;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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

        logger.warn("时间列表: {}", startTimeQueryList);
        logger.error("时间列表: {}", startTimeQueryList);
        logger.debug("时间列表: {}", startTimeQueryList);
        logger.trace("时间列表: {}", startTimeQueryList);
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
        BigDecimal totalConsignqty = productmaplist.stream().map(map -> new BigDecimal(String.valueOf(map.get("consignqty")))).reduce(BigDecimal.ZERO, BigDecimal::add);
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

        String itemnameStr = itemqtyMapList.stream().filter(map -> {
                    BigDecimal reissueQty = new BigDecimal(map.get("reissueqty").toString());
                    BigDecimal returnQty = new BigDecimal(map.get("returnqty").toString());
                    return reissueQty.compareTo(returnQty) == 0;        // 比较 reissueqty 和 returnqty 是否不相等
                }).map(map -> map.get("itemname").toString())             // 获取 itemname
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
        boolean allEqual = itemqtyMapList.stream().allMatch(map -> {
            BigDecimal reissueQty = new BigDecimal(map.get("reissueqty").toString());
            BigDecimal returnQty = new BigDecimal(map.get("returnqty").toString());
            return reissueQty.compareTo(returnQty) == 0;
        });

        System.out.println("allEqual: " + allEqual);
    }

    @Test
    public void test16() {
        //初始化一个集合
        List<String> list = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j");
        //获取集合中前5个元素
        List<String> subList = list.subList(0, 5);
        //打印结果
        System.out.println(subList);
        //使用stream流遍历集合,并将元素转换为大写
        List<String> upperCaseList = list.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println(upperCaseList);
        //使用stream流给集合中的元素添加前缀,并将结果转换为大写, 并打印出来
        List<String> prefixList = list.stream().map(s -> "prefix_" + s).map(String::toUpperCase).collect(Collectors.toList());
        System.out.println(prefixList);
    }

    @Test
    public void test17() {
        String str = "好吃佬快餐鱼（五香、麻辣混合）238g";
        //汉字转简拼,全拼
        String pinyin = PinyinUtil.getPinyin(str, "");
        System.out.println("pinyin = " + pinyin);
        String firstLetter = PinyinUtil.getFirstLetter(str, "");
        System.out.println("firstLetter = " + firstLetter);
        boolean 〇 = PinyinUtil.isChinese('〇');
        System.out.println("〇 = " + 〇);
    }

    @Test
    public void test18() {
        HashMap<String, String> map = new HashMap<>();
        boolean notEmpty = MapUtil.isNotEmpty(map);
        System.out.println("notEmpty = " + notEmpty);
        HashMap<Object, Object> map1 = MapUtil.newHashMap(1, false);
        System.out.println("map1 = " + map1);
    }

    @Test
    public void test19() throws Exception {
        String jsonData = "{\"STATUS\":\"OK\",\"DATA\":[{\"code\":811,\"value\":\"(3051门店库)通利福尼亚(3051)\"},{\"code\":932,\"value\":\"ly002(ly002)\"},{\"code\":801,\"value\":\"lya(lya)\"},{\"code\":804,\"value\":\"lyb(lyb)\"},{\"code\":818,\"value\":\"lyc(lyc)\"},{\"code\":823,\"value\":\"lyd(lyd)\"},{\"code\":830,\"value\":\"lye(lye)\"},{\"code\":849,\"value\":\"lyf(lyf)\"},{\"code\":852,\"value\":\"lyg(lyg)\"},{\"code\":874,\"value\":\"lyh(lyh)\"},{\"code\":876,\"value\":\"lyi(lyi)\"},{\"code\":885,\"value\":\"lyj(lyj)\"},{\"code\":923,\"value\":\"lyk(lyk)\"},{\"code\":924,\"value\":\"lyl(lyl)\"},{\"code\":928,\"value\":\"lym(lym)\"},{\"code\":948,\"value\":\"lyn(lyn)\"},{\"code\":237,\"value\":\"wh测试库(whkf)\"},{\"code\":685,\"value\":\"农夫山泉1号店(039508)\"},{\"code\":692,\"value\":\"农夫山泉3号店(039510)\"},{\"code\":955,\"value\":\"杨尚坡04(ysp04)\"},{\"code\":957,\"value\":\"杨尚坡05(ysp05)\"},{\"code\":959,\"value\":\"杨尚坡06(ysp06)\"},{\"code\":951,\"value\":\"杨尚坡(ysp02)\"},{\"code\":962,\"value\":\"杨杨(ysp07)\"},{\"code\":964,\"value\":\"杨杨(ysp08)\"},{\"code\":210,\"value\":\"演示库(yanshi)\"},{\"code\":1,\"value\":\"生鲜库(sxk1)\"},{\"code\":557,\"value\":\"绿茶1号店库房(0395001)\"},{\"code\":787,\"value\":\"门店库房(ly)\"},{\"code\":820,\"value\":\"门店库房(ly10)\"},{\"code\":822,\"value\":\"门店库房(ly11)\"},{\"code\":918,\"value\":\"鲜冻保定办事处(xd0312)\"},{\"code\":917,\"value\":\"鲜冻石家庄办事处(xd0311)\"},{\"code\":919,\"value\":\"鲜冻郑州办事处(xd0371)\"},{\"code\":938,\"value\":\"鲜冻驻马店办事处(xd0396)\"},{\"code\":787,\"value\":\"门店库房(ly)\"},{\"code\":820,\"value\":\"门店库房(ly10)\"},{\"code\":822,\"value\":\"门店库房(ly11)\"},{\"code\":932,\"value\":\"ly002(ly002)\"},{\"code\":811,\"value\":\"(3051门店库)通利福尼亚(3051)\"}]}";
        // 使用 Jackson 解析 JSON 数据
        ObjectMapper objectMapper = new ObjectMapper();
        Map parsedData = objectMapper.readValue(jsonData, Map.class);
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) parsedData.get("DATA");

        // 查找重复数据
        Map<Map<String, Object>, Long> duplicates = dataList.stream().collect(Collectors.groupingBy(map -> map, LinkedHashMap::new, // 保证顺序
                        Collectors.counting())).entrySet().stream().filter(entry -> entry.getValue() > 1) // 筛选出现次数大于1的项
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // 打印重复项
        System.out.println("重复数据如下：");
        duplicates.forEach((key, value) -> System.out.println("数据: " + key + "，出现次数: " + value));

        //给出的json数据进行去重
        List<Map<String, Object>> distinctDataList = dataList.stream().distinct().collect(Collectors.toList());
        System.out.println("去重后数据如下：");
        distinctDataList.forEach(System.err::println);
    }

    @Test
    public void test20() throws Exception {
        // JSON 数据
        String jsonData = "[{\"batchcreate\":\"0\",\"code\":811,\"type\":\"N\",\"value\":\"(3051门店库)通利福尼亚(3051)\"},{\"batchcreate\":\"0\",\"code\":932,\"type\":\"N\",\"value\":\"ly002(ly002)\"},{\"batchcreate\":\"0\",\"code\":801,\"type\":\"N\",\"value\":\"lya(lya)\"},{\"batchcreate\":\"0\",\"code\":804,\"type\":\"Y\",\"value\":\"lyb(lyb)\"},{\"batchcreate\":\"0\",\"code\":818,\"type\":\"N\",\"value\":\"lyc(lyc)\"},{\"batchcreate\":\"0\",\"code\":823,\"type\":\"N\",\"value\":\"lyd(lyd)\"},{\"batchcreate\":\"0\",\"code\":830,\"type\":\"Y\",\"value\":\"lye(lye)\"},{\"batchcreate\":\"0\",\"code\":849,\"type\":\"N\",\"value\":\"lyf(lyf)\"},{\"batchcreate\":\"0\",\"code\":852,\"type\":\"Y\",\"value\":\"lyg(lyg)\"},{\"batchcreate\":\"2\",\"code\":874,\"type\":\"N\",\"value\":\"lyh(lyh)\"},{\"batchcreate\":\"2\",\"code\":876,\"type\":\"Y\",\"value\":\"lyi(lyi)\"},{\"batchcreate\":\"0\",\"code\":885,\"type\":\"N\",\"value\":\"lyj(lyj)\"},{\"batchcreate\":\"0\",\"code\":923,\"type\":\"N\",\"value\":\"lyk(lyk)\"},{\"batchcreate\":\"0\",\"code\":924,\"type\":\"Y\",\"value\":\"lyl(lyl)\"},{\"batchcreate\":\"0\",\"code\":928,\"type\":\"N\",\"value\":\"lym(lym)\"},{\"batchcreate\":\"0\",\"code\":948,\"type\":\"N\",\"value\":\"lyn(lyn)\"},{\"batchcreate\":\"3\",\"code\":237,\"type\":\"Y\",\"value\":\"wh测试库(whkf)\"},{\"batchcreate\":\"0\",\"code\":685,\"type\":\"Y\",\"value\":\"农夫山泉1号店(039508)\"},{\"batchcreate\":\"0\",\"code\":692,\"type\":\"N\",\"value\":\"农夫山泉3号店(039510)\"},{\"batchcreate\":\"1\",\"code\":955,\"type\":\"Y\",\"value\":\"杨尚坡04(ysp04)\"},{\"batchcreate\":\"1\",\"code\":957,\"type\":\"Y\",\"value\":\"杨尚坡05(ysp05)\"},{\"batchcreate\":\"1\",\"code\":959,\"type\":\"Y\",\"value\":\"杨尚坡06(ysp06)\"},{\"batchcreate\":\"1\",\"code\":951,\"type\":\"Y\",\"value\":\"杨尚坡(ysp02)\"},{\"batchcreate\":\"1\",\"code\":962,\"type\":\"Y\",\"value\":\"杨杨(ysp07)\"},{\"batchcreate\":\"1\",\"code\":964,\"type\":\"Y\",\"value\":\"杨杨(ysp08)\"},{\"batchcreate\":\"0\",\"code\":210,\"type\":\"Y\",\"value\":\"演示库(yanshi)\"},{\"batchcreate\":\"1\",\"code\":1,\"type\":\"N\",\"value\":\"生鲜库(sxk1)\"},{\"batchcreate\":\"0\",\"code\":557,\"type\":\"Y\",\"value\":\"绿茶1号店库房(0395001)\"},{\"batchcreate\":\"0\",\"code\":787,\"type\":\"N\",\"value\":\"门店库房(ly)\"},{\"batchcreate\":\"1\",\"code\":820,\"type\":\"Y\",\"value\":\"门店库房(ly10)\"},{\"batchcreate\":\"3\",\"code\":822,\"type\":\"Y\",\"value\":\"门店库房(ly11)\"},{\"batchcreate\":\"1\",\"code\":918,\"type\":\"Y\",\"value\":\"鲜冻保定办事处(xd0312)\"},{\"batchcreate\":\"1\",\"code\":917,\"type\":\"Y\",\"value\":\"鲜冻石家庄办事处(xd0311)\"},{\"batchcreate\":\"1\",\"code\":919,\"type\":\"Y\",\"value\":\"鲜冻郑州办事处(xd0371)\"},{\"batchcreate\":\"1\",\"code\":938,\"type\":\"Y\",\"value\":\"鲜冻驻马店办事处(xd0396)\"},{\"batchcreate\":\"0\",\"code\":787,\"type\":\"N\",\"value\":\"门店库房(ly)\"},{\"batchcreate\":\"1\",\"code\":820,\"type\":\"Y\",\"value\":\"门店库房(ly10)\"},{\"batchcreate\":\"3\",\"code\":822,\"type\":\"Y\",\"value\":\"门店库房(ly11)\"},{\"batchcreate\":\"0\",\"code\":932,\"type\":\"N\",\"value\":\"ly002(ly002)\"},{\"batchcreate\":\"0\",\"code\":811,\"type\":\"N\",\"value\":\"(3051门店库)通利福尼亚(3051)\"}]";

        // 解析 JSON
        ObjectMapper objectMapper = new ObjectMapper();
//        List<Map<String, Object>> dataList = objectMapper.readValue(jsonData, new TypeReference<>() {
//        });
        List<Map<String, Object>> dataList = objectMapper.readValue(jsonData, List.class);
        // 查找重复数据
        Map<Map<String, Object>, Long> duplicates = dataList.stream().collect(Collectors.groupingBy(map -> map, LinkedHashMap::new, // 保证顺序
                        Collectors.counting())).entrySet().stream().filter(entry -> entry.getValue() > 1) // 筛选出现次数大于1的项
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // 打印结果
        if (duplicates.isEmpty()) {
            System.out.println("没有重复数据");
        } else {
            System.out.println("重复数据如下：");
            duplicates.forEach((key, value) -> System.out.println("数据: " + key + "，出现次数: " + value));
        }
    }

    @Test
    public void test21() throws Exception {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("1", "1");
        linkedHashMap.put("3", "3");
        linkedHashMap.put("2", "2");
        System.out.println("linkedHashMap = " + linkedHashMap);
    }

    @Test
    public void test22() throws Exception {
        //json格式化程序
        //{"STATUS":"OK","DATA":[{"head":{"headid":1069850,"orderno":"241120001","paymentmethod":"B","customercode":"ly","customername":"刘洋","orderdate":"2024-11-20 09:17:52","receivedamt":33.7900000000,"discountamt":0.7000000000,"roundingamt":0.0900000000,"actualamt":33.0000000000},"payment":[{"id":2528,"headid":1069850,"paymentid":1,"paymentamt":3.0000000000,"paymentdesc":"微信"},{"id":2529,"headid":1069850,"paymentid":2,"paymentamt":10.0000000000,"paymentdesc":"支付宝"},{"id":2530,"headid":1069850,"paymentid":3,"paymentamt":10.0000000000,"paymentdesc":"转账"},{"id":2531,"headid":1069850,"paymentid":4,"paymentamt":10.0000000000,"paymentdesc":"现金"}],"detail":[{"headid":1069850,"itemid":439,"itemcode":"000150","itemname":"双汇去骨香肘（熟）","isweighingitem":true,"consignqty":3.1000000000,"unitcode":"GE","unitdesc":"个","consignprice":10.9000000000}],"refund":[{"paymentamt":33.00,"paymentdesc":"现金","paymentcode":"rmb","paymentid":"4","headid":"1069850"},{"paymentamt":0.00,"paymentdesc":"收钱吧","paymentcode":"sqb","paymentid":"8","headid":"1069850"}]}]}
//        String jsonData = "[{\"batchcreate\":\"0\",\"code\":811,\"type\":\"N\",\"value\":\"(3051门店库)通利福尼亚(3051)\"},{\"batchcreate\":\"0\",\"code\":932,\"type\":\"N\",\"value\":\"ly002(ly002)\"},{\"batchcreate\":\"0\",\"code\":801,\"type\":\"N\",\"value\":\"lya(lya)\"},{\"batchcreate\":\"0\",\"code\":804,\"type\":\"Y\",\"value\":\"lyb(lyb)\"},{\"batchcreate\":\"0\",\"code\":818,\"type\":\"N\",\"value\":\"lyc(lyc)\"},{\"batchcreate\":\"0\",\"code\":823,\"type\":\"N\",\"value\":\"lyd(lyd)\"},{\"batchcreate\":\"0\",\"code\":830,\"type\":\"Y\",\"value\":\"lye(lye)\"},{\"batchcreate\":\"0\",\"code\":849,\"type\":\"N\",\"value\":\"lyf(lyf)\"},{\"batchcreate\":\"0\",\"code\":852,\"type\":\"Y\",\"value\":\"lyg(lyg)\"},{\"batchcreate\":\"2\",\"code\":874,\"type\":\"N\",\"value\":\"lyh(lyh)\"},{\"batchcreate\":\"2\",\"code\":876,\"type\":\"Y\",\"value\":\"lyi(lyi)\"},{\"batchcreate\":\"0\",\"code\":885,\"type\":\"N\",\"value\":\"lyj(lyj)\"},{\"batchcreate\":\"0\",\"code\":923,\"type\":\"N\",\"value\":\"lyk(lyk)\"},{\"batchcreate\":\"0\",\"code\":924,\"type\":\"Y\",\"value\":\"lyl(lyl)\"},{\"batchcreate\":\"0\",\"code\":928,\"type\":\"N\",\"value\":\"lym(lym)\"},{\"batchcreate\":\"0\",\"code\":948,\"type\":\"N\",\"value\":\"lyn(lyn)\"},{\"batchcreate\":\"3\",\"code\":237,\"type\":\"Y\",\"value\":\"wh测试库(whkf)\"},{\"batchcreate\":\"0\",\"code\":685,\"type\":\"Y\",\"value\":\"农夫山泉1号店(039508)\"},{\"batchcreate\":\"0\",\"code\":692,\"type\":\"N\",\"value\":\"农夫山泉3号店(039510)\"},{\"batchcreate\":\"1\",\"code\":955,\"type\":\"Y\",\"value\":\"杨尚坡04(ysp04)\"},{\"batchcreate\":\"1\",\"code\":957,\"type\":\"Y\",\"value\":\"杨尚坡05(ysp05)\"},{\"batchcreate\":\"1\",\"code\":959,\"type\":\"Y\",\"value\":\"杨尚坡06(ysp06)\"},{\"batchcreate\":\"1\",\"code\":951,\"type\":\"Y\",\"value\":\"杨尚坡(ysp02)\"},{\"batchcreate\":\"1\",\"code\":962,\"type\":\"Y\",\"value\":\"杨杨(ysp07)\"},{\"batchcreate\":\"1\",\"code\":964,\"type\":\"Y\",\"value\":\"杨杨(ysp08)\"},{\"batchcreate\":\"0\",\"code\":210,\"type\":\"Y\",\"value\":\"演示库(yanshi)\"},{\"batchcreate\":\"1\",\"code\":1,\"type\":\"N\",\"value\":\"生鲜库(sxk1)\"},{\"batchcreate\":\"0\",\"code\":557,\"type\":\"Y\",\"value\":\"绿茶1号店库房(0395001)\"},{\"batchcreate\":\"0\",\"code\":787,\"type\":\"N\",\"value\":\"门店库房(ly)\"},{\"batchcreate\":\"1\",\"code\":820,\"type\":\"Y\",\"value\":\"门店库房(ly10)\"},{\"batchcreate\":\"3\",\"code\":822,\"type\":\"Y\",\"value\":\"门店库房(ly11)\"},{\"batchcreate\":\"1\",\"code\":918,\"type\":\"Y\",\"value\":\"鲜冻保定办事处(xd0312)\"},{\"batchcreate\":\"1\",\"code\":917,\"type\":\"Y\",\"value\":\"鲜冻石家庄办事处(xd0311)\"},{\"batchcreate\":\"1\",\"code\":919,\"type\":\"Y\",\"value\":\"鲜冻郑州办事处(xd0371)\"},{\"batchcreate\":\"1\",\"code\":938,\"type\":\"Y\",\"value\":\"鲜冻驻马店办事处(xd0396)\"},{\"batchcreate\":\"0\",\"code\":787,\"type\":\"N\",\"value\":\"门店库房(ly)\"},{\"batchcreate\":\"1\",\"code\":820,\"type\":\"Y\",\"value\":\"门店库房(ly10)\"},{\"batchcreate\":\"3\",\"code\":822,\"type\":\"Y\",\"value\":\"门店库房(ly11)\"},{\"batchcreate\":\"0\",\"code\":932,\"type\":\"N\",\"value\":\"ly002(ly002)\"},{\"batchcreate\":\"0\",\"code\":811,\"type\":\"N\",\"value\":\"(3051门店库)通利福尼亚(3051)\"}]";
//
//        String s = JSONUtil.formatJsonStr(jsonData);
//        System.out.println("s = " + s);


        SimpleDateFormat sb = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sb.format(new Date());
        System.err.println("format = " + format);

        //2024-11-20 10:50:48
        Date date = new Date();
        long time = date.getTime();
        System.out.println("time = " + time);
        DateUnit day = DateUnit.DAY;
        System.out.println("day = " + day);
    }

    @Test
    public void test23() throws Exception {
        /*
        20241120105048,20241120105030,20241120105013,20241120105002,20241120104941,20241120104930,20241120104918,20241120104851,20241120104447,20241120094936,20241119174111,20241119174111,20241119173657,20241119173657,20241119173333,20241119152222,20241119151530,20241119145238,20241119145221,20241119145152,20241119145010,20241119143047,20241119143047,20241119130325,20241119130308,20241119130247,20241119130231,20241119130211,20241119124504,20241119124129,20241119122228,20241119121559,20241119121222,20241119115721,20241119115648,20241118164248,20241118162037,20241118162028,20241118133756,20241118133742,20241118112440,20241118112440,20241118094456,20241116184922,20241116184641,20241116161455,20241115153215,20241115152145,20241115103424,20241115101311,20241115095843,20241115095354,20241115095354,20241115091412,20241115091209,20241114181459,20241114181448,20241114164207,20241114164153,20241114162029,20241114162024,20241114161639,20241114152135,20241114152135,20241114144230,20241114130609,20241114110958,20241114095651,20241114095430,20241114095334,20241114094752,20241114094407,20241114094407,20241113170208,20241113163032,20241113155404,20241113155141,20241113151254,20241113151223,20241113151146,20241113151101,20241113142402,20241113140628,20241113133723,20241113113329,20241113112358,20241113103750,20241112175125,20241112175002,20241112171222,20241112161311,20241112155630,20241112155630,20241112154837,20241112141557,20241112111742,20241112111742,20241112111341,20241112111341,20241112111322,20241112111322,20241112110835,20241112102124,20241112100905,20241112100826,20241112100011,20241112093855,20241112093855,20241112093515,20241112093515,20241111165514,20241111165514,20241111114223,20241111114212,20241111094442,20241111092825,20241111091330,20241111091330,20241108190836,20241108190059,20241108190059,20241108181516,20241108181516,20241108172810,20241108172155,20241108172155,20241108172130,20241108172130,20241108172116,20241108172116,20241108161958,20241108143613,20241108120054,20241108104433,20241108100740,20241108090424,20241108090424,20241107163128,20241107163128,20241107161546,20241107161536,20241107161434,20241107150009,20241107145306,20241107143954,20241107143954,20241107114113,20241107113116,20241107095229,20241107094534,20241107094459,20241107094234,20241107094209,20241107093544,20241107093135,20241107092913,20241107092852,20241107092805,20241107092734,20241107092619,20241107092509,20241107092509,20241107092411,20241107092402,20241107092359,20241107092359,20241107092336,20241107092336,20241107092315,20241107092315,20241107090947,20241107090730,20241106161416,20241106161416,20241106142859,20241106142859,20241106141839,20241106141839,20241106141828,20241106141828,20241106141816,20241106141816,20241106141752,20241106141752,20241106101409,20241106100551,20241106100551,20241106100535,20241106100535,20241105175146,20241105174958,20241105134225,20241105132112,20241105113336,20241105113011,20241105105900,20241105093856,20241105092925,20241105092000,20241104201157,20241104164104,20241104162508,20241104153328,20241104153328,20241104153255,20241104153255,20241104142646,20241104100459,20241104100447,20241104100413,20241104095734,20241104091832,20241102160534,20241102160534,20241102160309,20241102160055,20241102160055,20241102105101,20241102105043,20241101193932,20241101193828,20241101170806,20241101170806,20241101170738,20241101170738,20241101170726,20241101170726,20241101170713,20241101170713,20241101162058,20241101160020,20241101160020,20241101130914,20241101130914,20241101113758,20241101113758,20241101112251,20241101112251,20241101110312,20241101110229,20241101110229,20241101105010,20241101105010,20241101104947,20241101104947,20241031180659,20241031180659,20241031162647,20241031153912,20241031153853,20241031153816,20241031153058,20241031153058,20241031151626,20241031151626,20241031151450,20241031151450,20241031151428,20241031151313,20241031151313,20241031151132,20241031151132,20241031102008,20241031094515,20241031091533,20241031091234,20241031091234,20241031090917,20241031090917,20241031090823,20241030175546,20241030174939,20241030174939,20241030174905,20241030174826,20241030174826,20241030174744,20241030174744,20241030174659,20241030174659,20241030161144,20241030144144,20241030144144,20241030144059,20241030144059,20241030141831,20241030141831,20241030141123,20241030141123,20241030115027,20241030102513,20241030102513,20241030101042,20241030101042,20241030095600,20241030094853,20241030094853,20241029160838,20241029153822,20241029153809,20241029153340,20241029153340,20241029153312,20241029153312,20241029153249,20241029153249,20241029100017,20241028175347,20241028175347,20241028152936,20241028104706,20241028104419,20241028104419,20241028104353,20241028104328,20241028104253,20241028104236,20241028103340,20241028090317,20241028090249,20241028090249,20241026174156,20241026174156,20241025115315,20241025115315,20241025115304,20241025115304,20241025115107,20241025115107,20241025102523,20241024172909,20241024172909,20241024172207,20241024172207,20241024151232,20241024151232,20241024095726,20241024095726,20241024094022,20241024094022,20241023180507,20241023180507,20241023175140,20241023175113,20241023175020,20241023175020,20241023161246,20241023161246,20241023160752,20241023160752,20241023155840,20241023155840,20241023154212,20241023154147,20241023151823,20241023151823,20241023144431,20241023144431,20241023143753,20241023143753,20241023143752,20241023142721,20241023142721,20241023141500,20241023090800,20241023090800,20241023090612,20241023090612,20241022174115,20241022174115,20241022174039,20241022174039,20241022165800,20241022165800,20241022164621,20241022155658,20241022155650,20241022112844,20241022112844,20241022103219,20241022103219,20241022103154,20241022103154,20241022103130,20241022103130,20241022093828,20241022093828,20241022090834,20241022090834,20241021173043,20241021173043,20241021152441,20241021152441,20241021152428,20241021152428,20241021152300,20241021152300,20241021150126,20241021150026,20241021093604,20241021092514,20241018174325,20241018174325,20241018165406,20241018155051,20241018114654,20241018114639,20241018105918,20241018105918,20241018102313,20241018100833,20241017172702,20241017172702,20241017172009,20241017151851,20241017151851,20241017105854,20241017105854,20241016171459,20241016171459,20241016162449,20241016162449,20241016145846,20241016111800,20241016100905,20241016093923,20241016092804,20241015181621,20241015162020,20241015162020,20241015161615,20241015161615,20241015155728,20241015150621,20241015150621,20241015150211,20241015145919,20241015145553,20241015145117,20241015144904,20241015144649,20241015121332,20241015121305,20241015121241,20241015091213,20241015091213,20241015091133,20241015091133,20241015091007,20241015091007,20241015090950,20241015090933,20241015090913,20241014190755,20241014171531,20241014171531,20241014151617,20241014151617,20241014145845,20241014145845,20241014145815,20241014145815,20241014144742,20241014144742,20241014144706,20241014144706,20241014103325,20241014103302,20241014102608,20241014102608,20241012180524,20241012160222,20241012160222,20241012142339,20241012142339,20241012141917,20241012141917,20241012091047,20241012091047,20241011175223,20241011175223,20241011173757,20241011173757,20241011154423,20241011154423,20241011153842,20241011153502,20241011153220,20241011152825,20241011151640,20241011151201,20241011150819,20241011150536,20241011150419,20241011145951,20241011141938,20241011141938,20241011141919,20241011141919,20241011141857
         */
        //yyyyMMddHHmmss
        String dateStrs = "20241120105048,20241120105030,20241120105013,20241120105002,20241120104941,20241120104930,20241120104918,20241120104851,20241120104447,20241120094936,20241119174111,20241119174111,20241119173657,20241119173657,20241119173333,20241119152222,20241119151530,20241119145238,20241119145221,20241119145152,20241119145010,20241119143047,20241119143047,20241119130325,20241119130308,20241119130247,20241119130231,20241119130211,20241119124504,20241119124129,20241119122228,20241119121559,20241119121222,20241119115721,20241119115648,20241118164248,20241118162037,20241118162028,20241118133756,20241118133742,20241118112440,20241118112440,20241118094456,20241116184922,20241116184641,20241116161455,20241115153215,20241115152145,20241115103424,20241115101311,20241115095843,20241115095354,20241115095354,20241115091412,20241115091209,20241114181459,20241114181448,20241114164207,20241114164153,20241114162029,20241114162024,20241114161639,20241114152135,20241114152135,20241114144230,20241114130609,20241114110958,20241114095651,20241114095430,20241114095334,20241114094752,20241114094407,20241114094407,20241113170208,20241113163032,20241113155404,20241113155141,20241113151254,20241113151223,20241113151146,20241113151101,20241113142402,20241113140628,20241113133723,20241113113329,20241113112358,20241113103750,20241112175125,20241112175002,20241112171222,20241112161311,20241112155630,20241112155630,20241112154837,20241112141557,20241112111742,20241112111742,20241112111341,20241112111341,20241112111322,20241112111322,20241112110835,20241112102124,20241112100905,20241112100826,20241112100011,20241112093855,20241112093855,20241112093515,20241112093515,20241111165514,20241111165514,20241111114223,20241111114212,20241111094442,20241111092825,20241111091330,20241111091330,20241108190836,20241108190059,20241108190059,20241108181516,20241108181516,20241108172810,20241108172155,20241108172155,20241108172130,20241108172130,20241108172116,20241108172116,20241108161958,20241108143613,20241108120054,20241108104433,20241108100740,20241108090424,20241108090424,20241107163128,20241107163128,20241107161546,20241107161536,20241107161434,20241107150009,20241107145306,20241107143954,20241107143954,20241107114113,20241107113116,20241107095229,20241107094534,20241107094459,20241107094234,20241107094209,20241107093544,20241107093135,20241107092913,20241107092852,20241107092805,20241107092734,20241107092619,20241107092509,20241107092509,20241107092411,20241107092402,20241107092359,20241107092359,20241107092336,20241107092336,20241107092315,20241107092315,20241107090947,20241107090730,20241106161416,20241106161416,20241106142859,20241106142859,20241106141839,20241106141839,20241106141828,20241106141828,20241106141816,20241106141816,20241106141752,20241106141752,20241106101409,20241106100551,20241106100551,20241106100535,20241106100535,20241105175146,20241105174958,20241105134225,20241105132112,20241105113336,20241105113011,20241105105900,20241105093856,20241105092925,20241105092000,20241104201157,20241104164104,20241104162508,20241104153328,20241104153328,20241104153255,20241104153255,20241104142646,20241104100459,20241104100447,20241104100413,20241104095734,20241104091832,20241102160534,20241102160534,20241102160309,20241102160055,20241102160055,20241102105101,20241102105043,20241101193932,20241101193828,20241101170806,20241101170806,20241101170738,20241101170738,20241101170726,20241101170726,20241101170713,20241101170713,20241101162058,20241101160020,20241101160020,20241101130914,20241101130914,20241101113758,20241101113758,20241101112251,20241101112251,20241101110312,20241101110229,20241101110229,20241101105010,20241101105010,20241101104947,20241101104947,20241031180659,20241031180659,20241031162647,20241031153912,20241031153853,20241031153816,20241031153058,20241031153058,20241031151626,20241031151626,20241031151450,20241031151450,20241031151428,20241031151313,20241031151313,20241031151132,20241031151132,20241031102008,20241031094515,20241031091533,20241031091234,20241031091234,20241031090917,20241031090917,20241031090823,20241030175546,20241030174939,20241030174939,20241030174905,20241030174826,20241030174826,20241030174744,20241030174744,20241030174659,20241030174659,20241030161144,20241030144144,20241030144144,20241030144059,20241030144059,20241030141831,20241030141831,20241030141123,20241030141123,20241030115027,20241030102513,20241030102513,20241030101042,20241030101042,20241030095600,20241030094853,20241030094853,20241029160838,20241029153822,20241029153809,20241029153340,20241029153340,20241029153312,20241029153312,20241029153249,20241029153249,20241029100017,20241028175347,20241028175347,20241028152936,20241028104706,20241028104419,20241028104419,20241028104353,20241028104328,20241028104253,20241028104236,20241028103340,20241028090317,20241028090249,20241028090249,20241026174156,20241026174156,20241025115315,20241025115315,20241025115304,20241025115304,20241025115107,20241025115107,20241025102523,20241024172909,20241024172909,20241024172207,20241024172207,20241024151232,20241024151232,20241024095726,20241024095726,20241024094022,20241024094022,20241023180507,20241023180507,20241023175140,20241023175113,20241023175020,20241023175020,20241023161246,20241023161246,20241023160752,20241023160752,20241023155840,20241023155840,20241023154212,20241023154147,20241023151823,20241023151823,20241023144431,20241023144431,20241023143753,20241023143753,20241023143752,20241023142721,20241023142721,20241023141500,20241023090800,20241023090800,20241023090612,20241023090612,20241022174115,20241022174115,20241022174039,20241022174039,20241022165800,20241022165800,20241022164621,20241022155658,20241022155650,20241022112844,20241022112844,20241022103219,20241022103219,20241022103154,20241022103154,20241022103130,20241022103130,20241022093828,20241022093828,20241022090834,20241022090834,20241021173043,20241021173043,20241021152441,20241021152441,20241021152428,20241021152428,20241021152300,20241021152300,20241021150126,20241021150026,20241021093604,20241021092514,20241018174325,20241018174325,20241018165406,20241018155051,20241018114654,20241018114639,20241018105918,20241018105918,20241018102313,20241018100833,20241017172702,20241017172702,20241017172009,20241017151851,20241017151851,20241017105854,20241017105854,20241016171459,20241016171459,20241016162449,20241016162449,20241016145846,20241016111800,20241016100905,20241016093923,20241016092804,20241015181621,20241015162020,20241015162020,20241015161615,20241015161615,20241015155728,20241015150621,20241015150621,20241015150211,20241015145919,20241015145553,20241015145117,20241015144904,20241015144649,20241015121332,20241015121305,20241015121241,20241015091213,20241015091213,20241015091133,20241015091133,20241015091007,20241015091007,20241015090950,20241015090933,20241015090913,20241014190755,20241014171531,20241014171531,20241014151617,20241014151617,20241014145845,20241014145845,20241014145815,20241014145815,20241014144742,20241014144742,20241014144706,20241014144706,20241014103325,20241014103302,20241014102608,20241014102608,20241012180524,20241012160222,20241012160222,20241012142339,20241012142339,20241012141917,20241012141917,20241012091047,20241012091047,20241011175223,20241011175223,20241011173757,20241011173757,20241011154423,20241011154423,20241011153842,20241011153502,20241011153220,20241011152825,20241011151640,20241011151201,20241011150819,20241011150536,20241011150419,20241011145951,20241011141938,20241011141938,20241011141919,20241011141919,20241011141857";
//        List<String> list = Arrays.asList(dateStrs);
        long starttime = System.currentTimeMillis();
        String[] list = dateStrs.split(",");
        long endtime = System.currentTimeMillis();
        logger.info("耗时:{}", (endtime - starttime) + " 毫秒");
        for (String date : list) {
            String yyyy = date.substring(0, 4);
            String MM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            String HH = date.substring(8, 10);
            String mm = date.substring(10, 12);
            String ss = date.substring(12, 14);
            String yyyyMMdd = yyyy + "-" + MM + "-" + dd;
            String HHmmss = HH + ":" + mm + ":" + ss;
            String dateStr = yyyyMMdd + " " + HHmmss;
            System.err.println("dateStr = " + dateStr);
        }
    }

    @Test
    public void test24() {
        BigDecimal b1 = new BigDecimal("100");
        BigDecimal b2 = new BigDecimal("2");

        //除法
        BigDecimal divide = b1.divide(b2);
        System.out.println("divide = " + divide);
        //减法
        BigDecimal subtract = b1.subtract(b2);
        System.out.println("subtract = " + subtract);
        //加法
        BigDecimal add = b1.add(b2);
        System.out.println("add = " + add);
        //
        BigDecimal abs = b1.abs();
        System.out.println("abs = " + abs);
    }

    @Test
    public void test25() {
        String url = "https://tas.shineway-soft.com/public/saas/sam/set/toolsmodel/toolchinamap/js/chinaarea.json";
        int i = 0;
        while (true) {
            String result = HttpUtil.get(url);
            i++;
            logger.error("第{}次请求结果:{}", i, result);
        }
    }

    @Test
    public void test26() throws Exception {
        //https://kityminder-img.gz.bcebos.com/b94cbd54b177b1570227d82a02e2def3a84b4d34
        String url = "https://kityminder-img.gz.bcebos.com/b94cbd54b177b1570227d82a02e2def3a84b4d34";
        String result = HttpUtil.get(url);
        System.out.println("result = " + result);
    }

    @Test
    public void test27() throws Exception {
        //[{"paymentcode":"rmb","paymentdesc":"现金","paymentamt":9.9000000000,"headid":1392},{"paymentcode":"sqb","paymentdesc":"收钱吧","paymentamt":1.0000000000,"headid":1392}]
        String jsonStr = "[{\"paymentcode\":\"rmb\",\"paymentdesc\":\"现金\",\"paymentamt\":9.9000000000,\"headid\":1392},{\"paymentcode\":\"sqb\",\"paymentdesc\":\"收钱吧\",\"paymentamt\":1.0000000000,\"headid\":1392}]";
        List<Map<String, Object>> list = JsonUtil.fromJson(jsonStr, List.class);
        //使用stream流将list中的paymentamt使用BigDecimal累加求和
        BigDecimal sum = list.stream().map(map -> new BigDecimal(map.get("paymentamt").toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("sum = " + sum);
    }

    @Test
    public void test28() throws Exception {
        List<Map<String, Object>> resultList = new ArrayList<>();
        HashMap<String, Object> map1 = new HashMap<>();
        map1.put("cnlable", "当日");
        map1.put("id", "1");
        resultList.add(map1);
        HashMap<String, Object> map2 = new HashMap<>();
        map2.put("cnlable", "当月");
        map2.put("id", "2");
        resultList.add(map2);
        HashMap<String, Object> map3 = new HashMap<>();
        map3.put("cnlable", "当年");
        map3.put("id", "3");
        resultList.add(map3);
        Map<String, Object> resultMap = resultList.stream().collect(Collectors.toMap(map -> map.get("cnlable").toString(), map -> map.get("id")));

        System.out.println("resultMap = " + resultMap);
        if (resultMap.containsKey("当月1")) {
            System.err.println("存在");
        }
    }

    @Test
    public void test29() throws Exception {
        // 获取两个列表
        List<Map<String, String>> list1 = this.getSourceTypeList("purcustship");
        List<Map<String, String>> list2 = this.getSourceTypeList("purship");

        // 使用 Map 作为中间容器，键为 "code"，值为 Map 对象
        Map<String, Map<String, String>> mapByCode = new LinkedHashMap<>();

        // 将第一个列表的元素放入 Map
        for (Map<String, String> item : list1) {
            mapByCode.put(item.get("code"), item);
        }

        // 将第二个列表的元素放入 Map，如果键已存在则跳过
        for (Map<String, String> item : list2) {
            if (!mapByCode.containsKey(item.get("code"))) {
                mapByCode.put(item.get("code"), item);
            }
        }

        // 获取合并后的结果
        List<Map<String, String>> mergedList = new ArrayList<>(mapByCode.values());

        System.out.println("mergedList = " + mergedList);
    }

    @Test
    public void test30() throws Exception {
        // 获取两个列表
        List<Map<String, String>> list1 = this.getSourceTypeList("purcustship");
        List<Map<String, String>> list2 = this.getSourceTypeList("purship");

        // 使用 Stream 将两个列表合并，并通过 code 去重
        List<Map<String, String>> mergedList = new ArrayList<>(Stream.concat(list1.stream(), list2.stream()).collect(Collectors.toMap(map -> map.get("code"), map -> map, (existing, replacement) -> existing, HashMap::new)).values());

        // 打印合并后的结果
        System.out.println("mergedList = " + mergedList);
    }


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
        /*
        
                Map<String, Double> detailMap = detailList.stream()
                .collect(Collectors.toMap(
                        map -> map.get("itemcode").toString(),
                        map -> Double.parseDouble(map.get("shipqty").toString()) * Double.parseDouble(map.get("shipprice").toString()) / detailList.stream().mapToDouble(item -> Double.parseDouble(item.get("shipqty").toString()) * Double.parseDouble(item.get("shipprice").toString())).sum()
                ));
        System.out.println("detailMap = " + detailMap);
         */
    }

    @Test
    public void test31() throws Exception {
        String discountamt = "0.1"; // 总折扣金额
        List<HashMap<String, Object>> detailList = new ArrayList<>();
        HashMap<String, Object> detailmap1 = new HashMap<>();
        detailmap1.put("itemcode", "00001");
        detailmap1.put("shipqty", "15");
        detailmap1.put("shipprice", "100");
        detailList.add(detailmap1);
        HashMap<String, Object> detailmap2 = new HashMap<>();
        detailmap2.put("itemcode", "00002");
        detailmap2.put("shipqty", "15");
        detailmap2.put("shipprice", "200");
        detailList.add(detailmap2);

        // 使用 Stream 流计算每个商品的总金额(数量 * 金额)
        Map<String, BigDecimal> proportionMap = detailList.stream().filter(map -> map.get("itemcode") != null && map.get("shipqty") != null && map.get("shipprice") != null).collect(Collectors.toMap(map -> map.get("itemcode").toString(), map -> new BigDecimal(map.get("shipqty").toString()).multiply(new BigDecimal(map.get("shipprice").toString()))));

        // 计算总金额
        BigDecimal totalAmount = proportionMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算比例，保留两位小数
        Map<String, BigDecimal> resultMap = proportionMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().divide(totalAmount, 2, RoundingMode.HALF_UP) // 保留2位小数
        ));

        // 输出金额占比
        System.out.println("金额占比: " + resultMap);

        // 按照占比计算折扣金额，并保留两位小数
        Map<String, BigDecimal> discountMap = resultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().multiply(new BigDecimal(discountamt)).setScale(2, RoundingMode.HALF_UP) // 保留两位小数
        ));

        // 输出折扣金额
        System.out.println("折扣金额: " + discountMap);
    }

    @Test
    public void test32() throws Exception {
        String discountamt = "0.1"; // 总折扣金额
        List<HashMap<String, Object>> detailList = new ArrayList<>();
        HashMap<String, Object> detailmap1 = new HashMap<>();
        detailmap1.put("itemcode", "00001");
        detailmap1.put("shipqty", "15");
        detailmap1.put("shipprice", "100");
        detailList.add(detailmap1);
        HashMap<String, Object> detailmap2 = new HashMap<>();
        detailmap2.put("itemcode", "00001");
        detailmap2.put("shipqty", "15");
        detailmap2.put("shipprice", "100");
        detailList.add(detailmap2);

        // 使用 Stream 流计算每个商品的总金额(数量 * 金额)
        Map<String, BigDecimal> proportionMap = detailList.stream().filter(map -> map.get("itemcode") != null && map.get("shipqty") != null && map.get("shipprice") != null).collect(Collectors.toMap(map -> map.get("itemcode").toString() + "_" + map.get("shipqty").toString() + "_" + map.get("shipprice").toString() + "_" + map.hashCode(), map -> new BigDecimal(map.get("shipqty").toString()).multiply(new BigDecimal(map.get("shipprice").toString()))));


        // 计算总金额
        BigDecimal totalAmount = proportionMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算比例，保留两位小数
        Map<String, BigDecimal> resultMap = proportionMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().divide(totalAmount, 2, RoundingMode.HALF_UP) // 保留2位小数
        ));

        // 输出金额占比
        System.out.println("金额占比: " + resultMap);

        // 按照占比计算折扣金额，并保留两位小数
        Map<String, BigDecimal> discountMap = resultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().multiply(new BigDecimal(discountamt)).setScale(2, RoundingMode.HALF_UP) // 保留两位小数
        ));

        // 输出折扣金额
        System.out.println("折扣金额: " + discountMap);
    }

    @Test
    public void test33() throws Exception {
        String discountamt = "0.1"; // 总折扣金额
        List<HashMap<String, Object>> detailList = new ArrayList<>();
        HashMap<String, Object> detailmap1 = new HashMap<>();
        detailmap1.put("itemcode", "00001");
        detailmap1.put("shipqty", "15");
        detailmap1.put("shipprice", "100");
        detailList.add(detailmap1);
        HashMap<String, Object> detailmap2 = new HashMap<>();
        detailmap2.put("itemcode", "00001");
        detailmap2.put("shipqty", "15");
        detailmap2.put("shipprice", "100");
        detailList.add(detailmap2);

        // 使用 Stream 流计算每个商品的总金额(数量 * 金额)，键加上哈希值确保唯一
        Map<String, BigDecimal> proportionMap = detailList.stream().filter(map -> map.get("itemcode") != null && map.get("shipqty") != null && map.get("shipprice") != null).collect(Collectors.toMap(map -> map.get("itemcode").toString() + "_" + map.get("shipqty").toString() + "_" + map.get("shipprice").toString() + "_" + System.identityHashCode(map), // 使用内存地址确保唯一性
                map -> new BigDecimal(map.get("shipqty").toString()).multiply(new BigDecimal(map.get("shipprice").toString()))));


        // 计算总金额
        BigDecimal totalAmount = proportionMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算比例，保留两位小数
        Map<String, BigDecimal> resultMap = proportionMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().divide(totalAmount, 2, RoundingMode.HALF_UP) // 保留2位小数
        ));

        // 输出金额占比
        System.out.println("金额占比: " + resultMap);

        // 按照占比计算折扣金额，并保留两位小数
        Map<String, BigDecimal> discountMap = resultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().multiply(new BigDecimal(discountamt)).setScale(2, RoundingMode.HALF_UP) // 保留两位小数
        ));

        // 输出折扣金额
        System.out.println("折扣金额: " + discountMap);
    }

    @Test
    public void test34() throws Exception {
        String discountamt = "0.1"; // 总折扣金额
        List<HashMap<String, Object>> detailList = new ArrayList<>();
        HashMap<String, Object> detailmap1 = new HashMap<>();
        detailmap1.put("itemcode", "00001");
        detailmap1.put("shipqty", "15");
        detailmap1.put("shipprice", "100");
        detailList.add(detailmap1);
        HashMap<String, Object> detailmap2 = new HashMap<>();
        detailmap2.put("itemcode", "00001");
        detailmap2.put("shipqty", "15");
        detailmap2.put("shipprice", "100");
        detailList.add(detailmap2);
        System.out.println("最初 detailList = " + detailList);

        // 使用 Stream 流计算每个商品的总金额(数量 * 金额)，键加上内存地址确保唯一
        Map<String, BigDecimal> proportionMap = detailList.stream().filter(map -> map.get("itemcode") != null && map.get("shipqty") != null && map.get("shipprice") != null).collect(Collectors.toMap(map -> map.get("itemcode").toString() + "_" + map.get("shipqty").toString() + "_" + map.get("shipprice").toString() + "_" + System.identityHashCode(map), // 使用内存地址确保唯一性
                map -> new BigDecimal(map.get("shipqty").toString()).multiply(new BigDecimal(map.get("shipprice").toString()))));

        // 计算总金额
        BigDecimal totalAmount = proportionMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算比例，保留两位小数
        Map<String, BigDecimal> resultMap = proportionMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().divide(totalAmount, 2, RoundingMode.HALF_UP) // 保留2位小数
        ));

        // 按照占比计算折扣金额，并保留两位小数
        Map<String, BigDecimal> discountMap = resultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().multiply(new BigDecimal(discountamt)).setScale(2, RoundingMode.HALF_UP) // 保留两位小数
        ));

        // 将折扣金额赋值回 detailList
        detailList.forEach(detailmap -> {
            String key = detailmap.get("itemcode").toString() + "_" + detailmap.get("shipqty").toString() + "_" + detailmap.get("shipprice").toString() + "_" + System.identityHashCode(detailmap); // 与 proportionMap 的 key 保持一致
            BigDecimal discount = discountMap.getOrDefault(key, BigDecimal.ZERO);
            detailmap.put("discountamt", discount); // 添加折扣金额到每个 Map
        });

        // 输出最终 detailList
        System.out.println("最终 detailList: " + detailList);
    }

    @Test
    public void test35() throws Exception {
        String str = "查询,中文/English,销售数量(吨),首页,完成,省份,加权价格,发出未到,日期,销售量(吨),日期 从,累计,当月,外贸成本,产品清单,币种,客户分类,已入库,销售数据,未销量(吨)," + "业务区域,到,销售价,客户代码,加均价,商品名称,产品,暂无数据,总量,月份,当日,客户名称,所在省份,维度,未发出,厂号," + "所选结束日期不可小于开始日期,所设置结束日期时分秒不可小于开始日期所设置时分秒,请选择完整的开始和结束日期,不能小于0大于24,不能小于0大于60,请输入正确的年份格式，yyyy或者yyyy年,阴历,阴历变成阳历,阴历日期,正月初五,年,闰,初一,该日期不在可返回区间，请重新选择," + "日历,返回今天,确认,阳历,开始日期,结束日期,日,一,二,三,四,五,六,月,1月,2月,3月,4月,5月,6月,7月,8月,9月,10月,11月,12月," + "提示信息！,确定,取消";
        //将str中元素去重
        String[] split = str.split(",");
        Set<String> set = new HashSet<>(Arrays.asList(split));
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : set) {
            stringBuilder.append(s).append(",");
        }
        System.out.println(stringBuilder.toString());
    }

    @Test
    public void test36() throws Exception {
        List<String> batchsql = new ArrayList<>();
        String str = "查询,中文/English,销售数量(吨),首页,完成,省份,加权价格,发出未到,日期,销售量(吨),日期 从,累计,当月,外贸成本,产品清单,币种,客户分类,已入库,销售数据,未销量(吨)," + "业务区域,到,销售价,客户代码,加均价,商品名称,产品,暂无数据,总量,月份,当日,客户名称,所在省份,维度,未发出,厂号," + "所选结束日期不可小于开始日期,所设置结束日期时分秒不可小于开始日期所设置时分秒,请选择完整的开始和结束日期,不能小于0大于24,不能小于0大于60,请输入正确的年份格式，yyyy或者yyyy年,阴历,阴历变成阳历,阴历日期,正月初五,年,闰,初一,该日期不在可返回区间，请重新选择," + "日历,返回今天,确认,阳历,开始日期,结束日期,日,一,二,三,四,五,六,月,1月,2月,3月,4月,5月,6月,7月,8月,9月,10月,11月,12月," + "提示信息！,确定,取消";
        //将str中元素去重
        String[] split = str.split(",");
        Set<String> set = new HashSet<>(Arrays.asList(split));
        for (String s : set) {
            String sql = "insert into ftm_language_lable (id, cnlable)" + " select (select nextval('ftm_language_lable_id')), '" + s + "'" + " where not exists (select 1 from ftm_language_lable where cnlable = '" + s + "');";
            batchsql.add(sql);
        }
        System.out.println(batchsql);
    }

    @Test
    public void test37() throws Exception {
//        String str = "FROZEN BONELESS BEEF ROBBED FORE AND HIND QUARTERS ROBBED FORE AND HIND QUARTERS 85CL";
        String str = "JBS_KELEXIANGCHANGJBS_KELEXIANGCHANGJBS_KELEXIANGCHANGJBS_KELEXIANGCHANGJBS_KELEXIANGCHANGJBS_KELEXIANGCHANG";
        int length = str.length();
        System.out.println("length = " + length);
    }

    @Test
    public void test38() throws Exception {
        //[{"code":"bug","value":"修复"}]
        String str = "[{\"code\":\"bug\",\"value\":\"修复\"}]";

    }

    @Test
    public void test39() throws Exception {
        //总分值
        String totalScore = "3.33";
        //拆分个数
        int detailsize = 2;


        //期待结果 1.67, 1.66

    }

    @Test
    public void test40() throws Exception {
        // 总分值
        String totalScoreStr = "5.59";
        // 拆分个数
        int detailSize = 3;

        // 将字符串转换为 BigDecimal 以确保精度
        BigDecimal totalScore = new BigDecimal(totalScoreStr);
        // 计算每个部分的值
        BigDecimal partValue = totalScore.divide(BigDecimal.valueOf(detailSize), 2, RoundingMode.HALF_UP);

        // 输出结果
        for (int i = 0; i < detailSize - 1; i++) {
            System.err.println(partValue.toString());
        }
        // 最后一部分可能需要调整以确保总和不变
        BigDecimal lastPart = totalScore.subtract(partValue.multiply(BigDecimal.valueOf(detailSize - 1)));
        System.out.println(lastPart.toString());

        // 期待结果输出：1.67, 1.66（取决于四舍五入）
    }

    @Test
    public void test41() throws Exception {
        // 假设你已经有了一个 resultMap 并且从中获取了 itemlist
//        List<Map<String, Object>> itemlist = resultMap.get(itemid);

        ObjectMapper objectMapper = new ObjectMapper();
        String str = "[{\"groupName\":\"客户服务\",\"score\":-1,\"scoredesc\":\"工作日未回复(-1.00)\",\"itemid\":\"7\",\"itemlistid\":\"24\",\"finalscore\":-1,\"ismultiple\":\"false\"},{\"groupName\":\"重大事故\",\"score\":-10,\"scoredesc\":\"较轻(-10.00)\",\"itemid\":\"6\",\"itemlistid\":\"20\",\"finalscore\":-10,\"ismultiple\":\"false\"},{\"groupName\":\"工作纪律\",\"score\":-1,\"scoredesc\":\"违反日常工作制度(-1.00)\",\"itemid\":\"9\",\"itemlistid\":\"27\",\"finalscore\":3.33,\"ismultiple\":\"true\"},{\"groupName\":\"工作纪律\",\"score\":-1,\"scoredesc\":\"违反劳动纪律(-1.00)\",\"itemid\":\"9\",\"itemlistid\":\"28\",\"finalscore\":3.33,\"ismultiple\":\"true\"},{\"groupName\":\"数据安全\",\"score\":-1,\"scoredesc\":\"未经授权转授他人(-1.00)\",\"itemid\":\"8\",\"itemlistid\":\"26\",\"finalscore\":-1,\"ismultiple\":\"true\"}]";
        List<Map<String, Object>> itemlist = objectMapper.readValue(str, List.class);
        // 使用Stream流转换
        Map<String, String> result = itemlist.stream().collect(Collectors.toMap(
                // 提取 'itemid' 作为键
                map -> (String) map.get("itemid").toString(),
                // 提取 'finalscore' 作为值，并确保其类型为String
                map -> map.get("finalscore") != null ? map.get("finalscore").toString() : null,
                // 解决键冲突的问题，这里假设遇到相同的键时保留第一个出现的值
                (existing, replacement) -> existing));

        Map<String, String> scoreMap = itemlist.stream().collect(Collectors.toMap(
                item -> String.valueOf(item.get("itemid")),
                item -> String.valueOf(item.get("finalscore")),
                (existing, replacement) -> existing));

        System.out.println("result = " + JsonUtil.toJson(result));
        System.out.println("scoreMap = " + JsonUtil.toJson(scoreMap));
    }

    @Test
    public void test42() throws Exception {
        //http://jskj.zgzhsw.net/Login/CheckLogin
        String url = "http://jskj.zgzhsw.net/Login/CheckLogin";
        Map<String, String> params = new HashMap<>();
        params.put("username", "zhanglishang");
        params.put("password", "123456");
        params.put("code", "kbmd");
        params.put("ck", "false");
        String post = HttpUtil.post(url, params.toString());
        System.out.println("post = " + post);

    }

    @Test
    public void test43() throws Exception {
        String usercodes = "'hbwcs','zht','hbwcs2','wyk','hmd','zmz','zyf','xyy','gmj','lyf','kfry'";

        // 转换为 Map，其中键为元素值，值为某个默认值（例如元素本身或null）
        Map<String, String> userMap = Arrays.stream(usercodes.split(","))
                .map(code -> code.replace("'", ""))
                .collect(Collectors.toMap(code -> code, code -> code));

        // 输出结果
        System.out.println(userMap);
    }

    @Test
    public void test44() throws Exception {
//        int aa = 1 / 0;
//        String operator = null;
//        boolean isPosApiCall = operator == null;
//        System.out.println("isPosApiCall = " + isPosApiCall);
        Map<String, String> map = new HashMap<>();
        map.put("language", "");
        String language = String.valueOf(map.get("language"));
        language = language.equals("null") || language.equals("") ? "" : language;
        System.out.println("language = " + language);
    }

    @Test
    public void test45() throws Exception {
        String startmonth = "2000-01-01";
        String endmonth = "2025-01-01";
        //计算startmonth到endmonth之间的月份数,包含startmonth和endmonth如果月份数大于120，则抛出异常
        try {
            long monthCount = DateUtil.betweenMonth(DateUtil.parseDate(startmonth), DateUtil.parseDate(endmonth), true) + 1l;
            System.err.println("月份数：" + monthCount);
            if (monthCount > 120) {
                throw new Exception("月份数大于120");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test46() throws Exception {
        String startmonth = "2015-01-01";
        String endmonth = "2025-01-01";

        // 定义日期格式化器
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            // 将字符串转换为LocalDate
            LocalDate startDate = LocalDate.parse(startmonth, formatter);
            LocalDate endDate = LocalDate.parse(endmonth, formatter);

            // 计算startDate到endDate之间的月份数，包含startDate和endDate
            long monthCount = ChronoUnit.MONTHS.between(startDate, endDate) + 1;

            System.err.println("月份数：" + monthCount);

            // 如果月份数大于120则抛出异常
            if (monthCount > 120) {
                throw new Exception("月份数大于120");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test47() throws Exception {
        String startmonth = "2015-01";
        String endmonth = "2025-01";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        long monthCount = ChronoUnit.MONTHS.between(
                LocalDate.parse(startmonth + "-01", formatter),
                LocalDate.parse(endmonth + "-01", formatter).plusMonths(1)  // 结束月份加一个月，以确保包含结束月
        );
        System.err.println("月份区间跨度: " + monthCount);
        // 如果月份数大于120则抛出异常
        if (monthCount > 120) {
            throw new Exception("月份区间跨度超出限制,请调整月份区间,<br>限制120月内");
        }

    }

    @Test
    public void test48() throws Exception {
        List<Map<String, String>> allItemnameList = allItemnameList();

        List<Map<String, Object>> userCollectList = userCollectList();

        List<Map<String, Object>> userScoreList = userScoreList();

        List<Map<String, Object>> result = userCollectList.stream()
                .map(user -> {
                    Map<String, Object> newUser = new HashMap<>(user);
                    allItemnameList.forEach(item -> newUser.put(item.get("itemname"), ""));
                    return newUser;
                })
                .collect(Collectors.toList());

        Map<String, List<Map<String, Object>>> resultMap = result.stream()
                .collect(Collectors.groupingBy(user -> (String) user.get("usercode")));

        Map<String, List<Map<String, Object>>> userScoreMap = userScoreList.stream()
                .collect(Collectors.groupingBy(score -> (String) score.get("usercode")));


        System.out.println("resultMap = " + resultMap);
        //遍历resultMap,将userScoreMap中用户对应的分值赋值给resultMap中对应用户的itemname
        resultMap.forEach((usercode, userList) -> {
            List<Map<String, Object>> scores = userScoreMap.getOrDefault(usercode, Collections.emptyList());

            // 遍历该用户的评分项
            scores.forEach(score -> {
                String itemname = (String) score.get("itemname");
                Double scoreValue = (Double) score.get("scorevalue");

                // 遍历 resultMap 里的用户列表（可能是多个）
                userList.forEach(user -> user.put(itemname, scoreValue));
            });
        });

        System.out.println("结果: " + JSONUtil.toJsonStr(resultMap));

        List<Map<String, Object>> resultList = resultMap.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        System.out.println("resultList = " + resultList);

    }

    private static List<Map<String, Object>> userScoreList() {
        List<Map<String, Object>> userScoreList = Arrays.asList(
                createScore("kfry", -10.0, "重大事故"),
                createScore("zyt", -23.0, "重大事故"),
                createScore("kfry", -1.0, "工作纪律"),
                createScore("kfry", -1.0, "客户服务"),
                createScore("zht", 5.0, "任务工期"),
                createScore("zht", 20.0, "改进性建议"),
                createScore("zht", 0.0, "代码质量-bug数"),
                createScore("zyt", -2.0, "客户服务"),
                createScore("zht", -2.4, "代码规范"),
                createScore("kfry", -0.2, "代码规范"),
                createScore("zht", 45.6, "代码质量-难度系数"),
                createScore("kfry", -1.0, "数据安全"),
                createScore("zht", -2.0, "工作纪律"),
                createScore("zyt", 0.0, "任务工期"),
                createScore("kfry", 0.0, "代码质量-bug数"),
                createScore("zht", -3.0, "代码质量-返工次数"),
                createScore("zyt", -3.0, "工作纪律"),
                createScore("kfry", 5.0, "代码质量-难度系数"),
                createScore("kfry", 1.0, "任务工期"),
                createScore("kfry", 0.0, "代码质量-返工次数"),
                createScore("zyt", -1.5, "代码规范"),
                createScore("zyt", 0.0, "代码质量-bug数"),
                createScore("zht", -30.0, "重大事故"),
                createScore("zyt", 6.0, "代码质量-难度系数"),
                createScore("zyt", 0.0, "代码质量-返工次数"),
                createScore("zht", -111.0, "客户服务")
        );
        return userScoreList;
    }

    private static List<Map<String, String>> allItemnameList() {
        List<Map<String, String>> allItemnameList = Arrays.asList(
                createMap("itemname", "代码规范"),
                createMap("itemname", "代码质量-bug数"),
                createMap("itemname", "代码质量-返工次数"),
                createMap("itemname", "代码质量-难度系数"),
                createMap("itemname", "任务工期"),
                createMap("itemname", "客户服务"),
                createMap("itemname", "工作纪律"),
                createMap("itemname", "改进性建议"),
                createMap("itemname", "数据安全"),
                createMap("itemname", "测试质量-发现bug"),
                createMap("itemname", "测试质量-漏测bug"),
                createMap("itemname", "重大事故")
        );
        return allItemnameList;
    }

    private static List<Map<String, Object>> userCollectList() {
        List<Map<String, Object>> userCollectList = Arrays.asList(
                createUser("zht", "张恒通", 100, 22.2),
                createUser("zyt", "张云涛", 100, 76.5),
                createUser("kfry", "开发1", 100, 92.8)
        );
        return userCollectList;
    }

    private static Map<String, String> createMap(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    private static Map<String, Object> createUser(String usercode, String userdesc, int scorebegin, double scoreend) {
        Map<String, Object> map = new HashMap<>();
        map.put("usercode", usercode);
        map.put("userdesc", userdesc);
        map.put("scorebegin", scorebegin);
        map.put("scoreend", scoreend);
        return map;
    }

    private static Map<String, Object> createScore(String usercode, double scorevalue, String itemname) {
        Map<String, Object> map = new HashMap<>();
        map.put("usercode", usercode);
        map.put("scorevalue", scorevalue);
        map.put("itemname", itemname);
        return map;
    }

    public static void main(String[] args) {
        int a = 99;
        for (int i = 0; i < a; i++) {
            int i1 = (i % 7) + 2;
            System.err.println("i1 = " + i1);
        }
    }

    @Test
    public void test49() {
        DateTimeFormatter ymFormatter = DateTimeFormatter.ofPattern("yyyyMM");
        String endStr = "202512";
        endStr = String.valueOf(YearMonth.parse(endStr, ymFormatter).plusMonths(1)).replace("-", "");
        System.out.println("endStr = " + endStr);
    }

    @Test
    public void test50() {
        String receipttime = "2025-10-24 12:36:53";
        String handletime = "2025-10-24 22:18:43";
        String replyWorkTime = getReplyWorkTime(receipttime, handletime);
        System.out.println("replyWorkTime = " + replyWorkTime);
    }
    
    @Test
    public void test51() {
        Map<String, Map<String, String>> displayMap = new HashMap<>();
        Map<String, String> map1 = new HashMap<>();
        map1.put("displayScope", "task_xm");
        map1.put("displayDimension", "dimension_fbpc");
        displayMap.put("task", map1);
        Map<String, String> map2 = new HashMap<>();
        map2.put("displayScope", "task_xm");
        displayMap.put("request", map2);
        System.out.println("displayMap = " + displayMap);
        System.out.println("displayMap = " + displayMap);
    }

    public static String getReplyWorkTime(String receipttime, String handletime) {
        // 定义时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 解析接收时间和处理时间
        LocalDateTime receiptDateTime = LocalDateTime.parse(receipttime, formatter);
        LocalDateTime handleDateTime = LocalDateTime.parse(handletime, formatter);

        // 工作日时间段
        LocalTime workStartTime = LocalTime.of(9, 0);   // 上午9点
        LocalTime workEndTime = LocalTime.of(18, 0);    // 下午18点
        LocalTime lunchStartTime = LocalTime.of(12, 0); // 中午12点
        LocalTime lunchEndTime = LocalTime.of(13, 0);   // 中午13点

        // 初始化总分钟数
        BigDecimal totalMinutes = BigDecimal.ZERO;

        // 判断是否需要跳过周末
        boolean skipWeekends = includesWholeWeekend(receiptDateTime, handleDateTime);

        // 计算两个时间点之间的分钟数（排除午餐时间段和周末）
        LocalDateTime currentDateTime = receiptDateTime;
        while (currentDateTime.isBefore(handleDateTime)) {
            // 当前时间的时分秒
            LocalTime currentTime = currentDateTime.toLocalTime();
            DayOfWeek currentDayOfWeek = currentDateTime.getDayOfWeek();

            // 判断当前时间是否在工作日内且不在午餐时间段内
            if ((currentDayOfWeek != DayOfWeek.SATURDAY && currentDayOfWeek != DayOfWeek.SUNDAY) ||
                    (currentDayOfWeek == DayOfWeek.SATURDAY && !skipWeekends) ||
                    (currentDayOfWeek == DayOfWeek.SUNDAY && !skipWeekends)) {
                if ((currentTime.equals(workStartTime) || currentTime.isAfter(workStartTime)) &&
                        currentTime.isBefore(workEndTime) &&
                        !(currentTime.equals(lunchStartTime) ||
                                (currentTime.isAfter(lunchStartTime) && currentTime.isBefore(lunchEndTime)))) {
                    totalMinutes = totalMinutes.add(BigDecimal.ONE);
                }
            }

            // 当前时间加一分钟
            currentDateTime = currentDateTime.plusMinutes(1);
        }

        // 将分钟数转换为工时并保留三位小数
        BigDecimal totalHours = totalMinutes.divide(BigDecimal.valueOf(60), 3, RoundingMode.HALF_UP); // 分钟数转换为小时
        BigDecimal replyWorkHours = totalHours.divide(BigDecimal.valueOf(8), 3, RoundingMode.HALF_UP); // 小时数除以每天工作8小时
        return replyWorkHours.setScale(3, RoundingMode.HALF_UP).toString();
    }

    private static boolean includesWholeWeekend(LocalDateTime start, LocalDateTime end) {
        // 如果开始时间或结束时间为周六或周日，则返回 false
        if (start.getDayOfWeek() == DayOfWeek.SATURDAY || start.getDayOfWeek() == DayOfWeek.SUNDAY ||
                end.getDayOfWeek() == DayOfWeek.SATURDAY || end.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return false;
        }

        // 检查时间区间内是否包含周六和周日
        LocalDateTime temp = start;
        boolean containsSaturday = false;
        boolean containsSunday = false;

        while (temp.isBefore(end)) {
            if (temp.getDayOfWeek() == DayOfWeek.SATURDAY) {
                containsSaturday = true;
            }
            if (temp.getDayOfWeek() == DayOfWeek.SUNDAY) {
                containsSunday = true;
            }
            temp = temp.plusDays(1);
        }

        // 如果时间区间包含周六和周日，返回 true，否则返回 false
        return containsSaturday && containsSunday;
    }
    
    /*
    * 提交
    * */
}
