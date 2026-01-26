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
    public void test9() throws Exception {
        String starttime = "2024-01-01 00:00:00";
        String endtime = "2024-08-31 23:59:59";
        String sqlShow = "select distinct b.usercode, b.userdesc, ";
        /**
         * select distinct b.usercode, b.userdesc,
         *                 round(sum(case when a.workdate >= '2022-09-01 00:00:00' and a.workdate <= '2022-09-30 23:59:59' then a.worktime else 0 end), 3) as "2022-09",
         *                 round(sum(case when a.workdate >= '2022-10-01 00:00:00' and a.workdate <= '2022-10-31 23:59:59' then a.worktime else 0 end), 3) as "2022-10",
         *                 round(sum(case when a.workdate >= '2022-11-01 00:00:00' and a.workdate <= '2022-11-30 23:59:59' then a.worktime else 0 end), 3) as "2022-11",
         *                 round(sum(case when a.workdate >= '2022-12-01 00:00:00' and a.workdate <= '2022-12-31 23:59:59' then a.worktime else 0 end), 3) as "2022-12",
         *                 round(sum(case when a.workdate >= '2023-01-01 00:00:00' and a.workdate <= '2023-01-31 23:59:59' then a.worktime else 0 end), 3) as "2023-01",
         *                 -- 添加所有其他月份，记得处理不同月份的天数
         *                 round(sum(case when a.workdate >= '2024-02-01 00:00:00' and a.workdate <= '2024-02-29 23:59:59' then a.worktime else 0 end), 3) as "2024-02",
         *                 round(sum(case when a.workdate >= '2024-07-01 00:00:00' and a.workdate <= '2024-07-31 23:59:59' then a.worktime else 0 end), 3) as "2024-07"
         */
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar startCal = Calendar.getInstance();
        Calendar endCal = Calendar.getInstance();
        startCal.setTime(sdf.parse(starttime));
        endCal.setTime(sdf.parse(endtime));

        StringBuilder sqlBuilder = new StringBuilder("SELECT DISTINCT b.usercode, b.userdesc, ");

        while (startCal.before(endCal) || startCal.equals(endCal)) {
            String startOfMonth = sdf.format(startCal.getTime());
            // 计算当前月份的最后一天
            startCal.add(Calendar.MONTH, 1);
            startCal.add(Calendar.DATE, -1); // 设置为上个月的最后一天
            String endOfMonth = sdf.format(startCal.getTime());

            String monthLabel = startCal.get(Calendar.YEAR) + "-" + (startCal.get(Calendar.MONTH) + 1) + "";
            sqlBuilder.append("ROUND(SUM(CASE WHEN a.workdate >= '").append(startOfMonth).append("' AND a.workdate <= '").append(endOfMonth).append("' THEN a.worktime ELSE 0 END), 3) AS \"").append(monthLabel).append("\", ");

            // 移动到下个月的第一天
            startCal.add(Calendar.DATE, 1);
        }

        // 移除最后一个多余的逗号和空格
        if (sqlBuilder.length() > 0) {
            sqlBuilder.deleteCharAt(sqlBuilder.length() - 1).append(" ");
        }

        logger.info("sqlBuilder = {}", sqlBuilder);

        /*sqlBuilder.append(" FROM your_table_name a JOIN your_user_table b ON a.usercode = b.usercode WHERE a.workdate BETWEEN '")
                .append(starttime)
                .append("' AND '")
                .append(endtime)
                .append("' GROUP BY b.usercode, b.userdesc;");*/

    }

    @Test
    public void test10() {
        HashMap<Object, Object> map = new HashMap<>();
        map.put("a", "a");
        if (CollectionUtils.isEmpty(map)) {
            System.out.println("map为空");
        } else {
            System.out.println("map不为空");
        }
    }

    @Test
    public void test11() {
        String salInvInterface = "1";
        String sql = " from set_pur_order_head h,set_pur_order_detail a " + " INNER JOIN set_plt_item b ON a.itemid=b.id " + " LEFT JOIN set_plt_item_unit c ON a.unitid=c.id " + " LEFT JOIN set_plt_item_unit e ON b.assistunitid=e.id " + "  where a.headid = h.id ";
        String querysql = "select a.id,a.headid,b.itemcode,b.itemname,a.itemid,b.itemspec,a.qty,a.price,c.unitdesc unitname,a.itemamt,a.remark," + "b.isdoubleunit,a.assistqty,e.unitdesc assistunitname,round(a.qty*a.invunitrate*b.itemweight,2) itemweight  ";

        if (salInvInterface.equals("1")) {
            querysql += ",round(a.shipqty, 3)";
        }
        sql = querysql + sql;
        System.out.println("sql = " + sql);
    }

    @Test
    public void test12() throws Exception {
        //[{detailid=4347, itemcode=00001, shipprice=16.0000}, {detailid=4348, itemcode=00001, shipprice=99.0000}]
        //{4347}
        HashMap<String, Object> fumap = new HashMap<>();
        HashMap<String, Object> zimap1 = new HashMap<>();
        zimap1.put("itemcode", "00001");
        zimap1.put("shipprice", "16.0000");
        HashMap<String, Object> zimap2 = new HashMap<>();
        zimap2.put("itemcode", "00001");
        zimap2.put("shipprice", "99.0000");
        fumap.put("4347", zimap1);
        fumap.put("4348", zimap2);
        System.err.println("fumap = " + fumap);
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(new HashMap<String, Object>() {{
            put("detailid", "4347");
            put("itemcode", "00001");
            put("shipprice", "16.0000");
        }});
        list.add(new HashMap<String, Object>() {{
            put("detailid", "4348");
            put("itemcode", "00001");
            put("shipprice", "99.0000");
        }});
        Map<String, Map<String, Object>> resultMap = list.stream().collect(Collectors.toMap(item -> String.valueOf(item.get("detailid")), item -> new HashMap<String, Object>() {{
            put("itemcode", item.get("itemcode"));
            put("shipprice", item.get("shipprice"));
        }}, (map1, map2) -> map1));
        System.out.println("resultMap = " + resultMap);
    }

    @Test
    public void test13() throws Exception {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("a", null);
        //将null值转换为""
        hashMap.replaceAll((key, value) -> value == null ? "" : value);
        System.out.println("hashMap = " + hashMap);
    }

}
