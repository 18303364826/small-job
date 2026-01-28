package cn.split.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 年度日历生成工具类
 * 入参：年份，出参：指定格式的日历JSON字符串
 */
public class CalendarGenerator {

    // 日期格式化器
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    // JSON序列化器
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // 二十四节气（按阳历日期，简化版）
    private static final Map<String, String> SOLAR_TERMS = new HashMap<>();
    // 农历节日映射（阳历日期）
    private static final Map<String, String> LUNAR_FESTIVALS = new HashMap<>();
    // 公历节日映射（阳历日期）
    private static final Map<String, String> SOLAR_FESTIVALS = new HashMap<>();

    static {
        // 初始化二十四节气
        initSolarTerms();
        // 初始化农历节日
        initLunarFestivals();
        // 初始化公历节日
        initSolarFestivals();
    }

    /**
     * 核心方法：根据年份生成全年日历信息
     *
     * @param year 目标年份
     * @return 符合指定格式的JSON字符串
     * @throws JsonProcessingException JSON序列化异常
     */
    public String generateYearCalendar(int year) throws JsonProcessingException {
        // 构建返回结果的根对象
        CalendarRoot root = new CalendarRoot();
        root.setCode(0);
        root.setYear(String.valueOf(year));

        // 获取全年天数
        LocalDate lastDay = LocalDate.of(year, 12, 31);
        int daysOfYear = lastDay.getDayOfYear();
        root.setCount(daysOfYear);

        // 生成每日数据
        List<CalendarDay> dayList = new ArrayList<>();
        LocalDate currentDate = LocalDate.of(year, 1, 1);

        // 1. 先计算当年所有节假日和调休信息
        Map<LocalDate, HolidayInfo> holidayMap = calculateHolidays(year);

        // 2. 遍历全年每一天
        for (int i = 0; i < daysOfYear; i++) {
            CalendarDay day = new CalendarDay();

            // 基础日期信息
            String dateStr = currentDate.format(DATE_FORMATTER);
            day.setDate(dateStr);

            // 星期计算（1=周一，7=周日）
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();
            int weekNum = dayOfWeek.getValue() == 7 ? 7 : dayOfWeek.getValue();
            day.setWeek(weekNum);

            // 节假日/调休信息
            HolidayInfo holidayInfo = holidayMap.getOrDefault(currentDate, new HolidayInfo());
            day.setType(holidayInfo.getType());
            day.setIs_holiday(holidayInfo.isHoliday() ? 1 : 0);
            day.setName(holidayInfo.getName());
            day.setWage(holidayInfo.getWage());
            day.setAfter(holidayInfo.getAfter());
            day.setTarget(holidayInfo.getTarget());

            // 农历信息（简化版，如需精准需集成农历库）
            day.setLunar(getLunarDate(currentDate));

            // 额外信息（节气+节日）
            String extraInfo = getExtraInfo(currentDate);
            day.setExtra_info(extraInfo);

            dayList.add(day);
            currentDate = currentDate.plusDays(1);
        }

        root.setData(dayList);
        // 序列化为JSON字符串
        return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(root);
    }

    /**
     * 计算指定年份的所有节假日和调休信息
     *
     * @param year 目标年份
     * @return 日期->节假日信息的映射
     */
    private Map<LocalDate, HolidayInfo> calculateHolidays(int year) {
        Map<LocalDate, HolidayInfo> holidayMap = new HashMap<>();

        // 1. 元旦（1月1日-3日，调休补班）
        calculateNewYearHoliday(year, holidayMap);

        // 2. 春节（农历正月初一，通常休7天，调休补班）
        calculateSpringFestivalHoliday(year, holidayMap);

        // 3. 清明节（4月4-6日，按实际放假调整）
        calculateQingMingHoliday(year, holidayMap);

        // 4. 劳动节（5月1日-5日，调休补班）
        calculateLaborDayHoliday(year, holidayMap);

        // 5. 端午节（农历五月初五，休3天）
        calculateDragonBoatFestivalHoliday(year, holidayMap);

        // 6. 中秋节（农历八月十五，休3天）
        calculateMidAutumnFestivalHoliday(year, holidayMap);

        // 7. 国庆节（10月1日-7日，调休补班）
        calculateNationalDayHoliday(year, holidayMap);

        // 8. 周末（周六周日）
        calculateWeekendHoliday(year, holidayMap);

        return holidayMap;
    }

    // ------------------------ 各节假日计算方法 ------------------------
    private void calculateNewYearHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        LocalDate newYear = LocalDate.of(year, 1, 1);
        // 元旦放假3天（1.1-1.3）
        for (int i = 0; i < 3; i++) {
            LocalDate date = newYear.plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("元旦节（休）");
            info.setWage(i == 0 ? 3 : 2); // 1.1是3倍工资，其余2倍
            info.setTarget("元旦节");
            holidayMap.put(date, info);
        }
        // 调休补班（1.4）
        LocalDate makeUpWork = LocalDate.of(year, 1, 4);
        HolidayInfo makeUpInfo = new HolidayInfo();
        makeUpInfo.setType(4);
        makeUpInfo.setHoliday(false);
        makeUpInfo.setName("元旦节（班）");
        makeUpInfo.setWage(1);
        makeUpInfo.setAfter(1);
        makeUpInfo.setTarget("元旦节");
        holidayMap.put(makeUpWork, makeUpInfo);
    }

    private void calculateSpringFestivalHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        // 2026年春节示例（如需通用需集成农历转换库）
        if (year == 2026) {
            // 春节放假：2.15-2.23
            LocalDate start = LocalDate.of(2026, 2, 15);
            for (int i = 0; i < 9; i++) {
                LocalDate date = start.plusDays(i);
                HolidayInfo info = new HolidayInfo();
                info.setType(2);
                info.setHoliday(true);
                info.setName("春节（休）");
                // 除夕、初一、初二、初三是3倍工资
                info.setWage(i <= 3 ? 3 : 2);
                info.setTarget("春节");
                holidayMap.put(date, info);
            }
            // 调休补班：2.14、2.28
            LocalDate makeUp1 = LocalDate.of(2026, 2, 14);
            HolidayInfo makeUpInfo1 = new HolidayInfo();
            makeUpInfo1.setType(4);
            makeUpInfo1.setHoliday(false);
            makeUpInfo1.setName("春节（班）");
            makeUpInfo1.setWage(1);
            makeUpInfo1.setAfter(0);
            makeUpInfo1.setTarget("春节");
            holidayMap.put(makeUp1, makeUpInfo1);

            LocalDate makeUp2 = LocalDate.of(2026, 2, 28);
            HolidayInfo makeUpInfo2 = new HolidayInfo();
            makeUpInfo2.setType(4);
            makeUpInfo2.setHoliday(false);
            makeUpInfo2.setName("春节（班）");
            makeUpInfo2.setWage(1);
            makeUpInfo2.setAfter(1);
            makeUpInfo2.setTarget("春节");
            holidayMap.put(makeUp2, makeUpInfo2);
        } else {
            // 其他年份可扩展农历转换逻辑
            LocalDate springFestival = LocalDate.of(year, 2, 10); // 示例日期
            // 此处省略通用春节计算逻辑
        }
    }

    private void calculateQingMingHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        LocalDate qingMing = LocalDate.of(year, 4, 5);
        // 清明节放假3天（4.4-4.6）
        for (int i = -1; i <= 1; i++) {
            LocalDate date = qingMing.plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("清明（休）");
            info.setWage(i == 0 ? 3 : 2); // 清明当天3倍工资
            info.setTarget("清明");
            holidayMap.put(date, info);
        }
    }

    private void calculateLaborDayHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        // 劳动节放假5天（5.1-5.5）
        for (int i = 0; i < 5; i++) {
            LocalDate date = LocalDate.of(year, 5, 1).plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("劳动节（休）");
            info.setWage(i <= 1 ? 3 : 2); // 5.1-5.2是3倍工资
            info.setTarget("劳动节");
            holidayMap.put(date, info);
        }
        // 调休补班（5.9）
        LocalDate makeUp = LocalDate.of(year, 5, 9);
        HolidayInfo makeUpInfo = new HolidayInfo();
        makeUpInfo.setType(4);
        makeUpInfo.setHoliday(false);
        makeUpInfo.setName("劳动节（班）");
        makeUpInfo.setWage(1);
        makeUpInfo.setAfter(1);
        makeUpInfo.setTarget("劳动节（班）");
        holidayMap.put(makeUp, makeUpInfo);
    }

    private void calculateDragonBoatFestivalHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        LocalDate dragonBoat = LocalDate.of(year, 6, 19); // 2026年端午示例
        // 端午节放假3天
        for (int i = 0; i < 3; i++) {
            LocalDate date = dragonBoat.plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("端午节（休）");
            info.setWage(i == 0 ? 3 : 2); // 端午当天3倍工资
            info.setTarget("端午节");
            holidayMap.put(date, info);
        }
    }

    private void calculateMidAutumnFestivalHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        LocalDate midAutumn = LocalDate.of(year, 9, 25); // 2026年中秋示例
        // 中秋节放假3天
        for (int i = 0; i < 3; i++) {
            LocalDate date = midAutumn.plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("中秋节（休）");
            info.setWage(i == 0 ? 3 : 2); // 中秋当天3倍工资
            info.setTarget("中秋节");
            holidayMap.put(date, info);
        }
    }

    private void calculateNationalDayHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        // 国庆节放假7天（10.1-10.7）
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.of(year, 10, 1).plusDays(i);
            HolidayInfo info = new HolidayInfo();
            info.setType(2);
            info.setHoliday(true);
            info.setName("国庆节（休）");
            info.setWage(i <= 2 ? 3 : 2); // 10.1-10.3是3倍工资
            info.setTarget("国庆节");
            holidayMap.put(date, info);
        }
        // 调休补班（9.20、10.10）
        LocalDate makeUp1 = LocalDate.of(year, 9, 20);
        HolidayInfo makeUpInfo1 = new HolidayInfo();
        makeUpInfo1.setType(4);
        makeUpInfo1.setHoliday(false);
        makeUpInfo1.setName("国庆节（班）");
        makeUpInfo1.setWage(1);
        makeUpInfo1.setAfter(0);
        makeUpInfo1.setTarget("国庆节");
        holidayMap.put(makeUp1, makeUpInfo1);

        LocalDate makeUp2 = LocalDate.of(year, 10, 10);
        HolidayInfo makeUpInfo2 = new HolidayInfo();
        makeUpInfo2.setType(4);
        makeUpInfo2.setHoliday(false);
        makeUpInfo2.setName("国庆节（班）");
        makeUpInfo2.setWage(1);
        makeUpInfo2.setAfter(1);
        makeUpInfo2.setTarget("国庆节");
        holidayMap.put(makeUp2, makeUpInfo2);
    }

    private void calculateWeekendHoliday(int year, Map<LocalDate, HolidayInfo> holidayMap) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        while (!start.isAfter(end)) {
            DayOfWeek dayOfWeek = start.getDayOfWeek();
            // 周六或周日，且未被标记为节假日/调休
            if ((dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY)
                    && !holidayMap.containsKey(start)) {
                HolidayInfo info = new HolidayInfo();
                info.setType(1);
                info.setHoliday(true);
                info.setName(dayOfWeek == DayOfWeek.SATURDAY ? "周六" : "周日");
                info.setWage(2);
                info.setTarget("");
                holidayMap.put(start, info);
            }
            // 工作日，且未被标记为节假日/调休
            else if (!holidayMap.containsKey(start)) {
                HolidayInfo info = new HolidayInfo();
                info.setType(0);
                info.setHoliday(false);
                info.setName(getWeekDayName(start.getDayOfWeek()));
                info.setWage(1);
                info.setTarget("");
                holidayMap.put(start, info);
            }
            start = start.plusDays(1);
        }
    }

    // ------------------------ 辅助方法 ------------------------
    private String getWeekDayName(DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY:
                return "周一";
            case TUESDAY:
                return "周二";
            case WEDNESDAY:
                return "周三";
            case THURSDAY:
                return "周四";
            case FRIDAY:
                return "周五";
            case SATURDAY:
                return "周六";
            case SUNDAY:
                return "周日";
            default:
                return "";
        }
    }

    private String getLunarDate(LocalDate date) {
        // 简化版农历日期（如需精准需集成农历库，如lunar-java）
        // 此处返回示例格式，实际使用需替换为真实农历转换逻辑
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();
        String[] lunarMonths = {"", "正月", "二月", "三月", "四月", "五月", "六月",
                "七月", "八月", "九月", "十月", "冬月", "腊月"};
        String[] lunarDays = {"", "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
                "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
                "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"};
        return lunarMonths[month] + lunarDays[day];
    }

    private String getExtraInfo(LocalDate date) {
        String monthDay = String.format("%02d-%02d", date.getMonthValue(), date.getDayOfMonth());
        StringBuilder extraInfo = new StringBuilder();

        // 添加节气
        if (SOLAR_TERMS.containsKey(monthDay)) {
            extraInfo.append(SOLAR_TERMS.get(monthDay));
        }

        // 添加农历节日
        if (LUNAR_FESTIVALS.containsKey(monthDay)) {
            if (extraInfo.length() > 0) {
                extraInfo.append("，");
            }
            extraInfo.append(LUNAR_FESTIVALS.get(monthDay));
        }

        // 添加公历节日
        if (SOLAR_FESTIVALS.containsKey(monthDay)) {
            if (extraInfo.length() > 0) {
                extraInfo.append("，");
            }
            extraInfo.append(SOLAR_FESTIVALS.get(monthDay));
        }

        return extraInfo.toString();
    }

    // 初始化二十四节气
    private static void initSolarTerms() {
        SOLAR_TERMS.put("01-05", "小寒");
        SOLAR_TERMS.put("01-20", "大寒");
        SOLAR_TERMS.put("02-04", "立春");
        SOLAR_TERMS.put("02-18", "雨水");
        SOLAR_TERMS.put("03-05", "惊蛰");
        SOLAR_TERMS.put("03-20", "春分");
        SOLAR_TERMS.put("04-04", "清明");
        SOLAR_TERMS.put("04-20", "谷雨");
        SOLAR_TERMS.put("05-05", "立夏");
        SOLAR_TERMS.put("05-21", "小满");
        SOLAR_TERMS.put("06-05", "芒种");
        SOLAR_TERMS.put("06-21", "夏至");
        SOLAR_TERMS.put("07-07", "小暑");
        SOLAR_TERMS.put("07-23", "大暑");
        SOLAR_TERMS.put("08-07", "立秋");
        SOLAR_TERMS.put("08-23", "处暑");
        SOLAR_TERMS.put("09-07", "白露");
        SOLAR_TERMS.put("09-23", "秋分");
        SOLAR_TERMS.put("10-08", "寒露");
        SOLAR_TERMS.put("10-23", "霜降");
        SOLAR_TERMS.put("11-07", "立冬");
        SOLAR_TERMS.put("11-22", "小雪");
        SOLAR_TERMS.put("12-07", "大雪");
        SOLAR_TERMS.put("12-22", "冬至");
    }

    // 初始化农历节日
    private static void initLunarFestivals() {
        LUNAR_FESTIVALS.put("01-01", "元旦节");
        LUNAR_FESTIVALS.put("01-08", "腊八节");
        LUNAR_FESTIVALS.put("02-14", "情人节");
        LUNAR_FESTIVALS.put("02-10", "北小年");
        LUNAR_FESTIVALS.put("02-11", "南小年");
        LUNAR_FESTIVALS.put("03-03", "元宵节");
        LUNAR_FESTIVALS.put("04-19", "上巳节");
        LUNAR_FESTIVALS.put("06-19", "端午节");
        LUNAR_FESTIVALS.put("08-19", "七夕节");
        LUNAR_FESTIVALS.put("08-27", "中元节");
        LUNAR_FESTIVALS.put("09-18", "中秋节");
        LUNAR_FESTIVALS.put("10-18", "重阳节");
        LUNAR_FESTIVALS.put("11-09", "寒衣节");
        LUNAR_FESTIVALS.put("11-23", "下元节");
    }

    // 初始化公历节日
    private static void initSolarFestivals() {
        SOLAR_FESTIVALS.put("01-01", "元旦节");
        SOLAR_FESTIVALS.put("02-02", "湿地日");
        SOLAR_FESTIVALS.put("03-07", "女生节");
        SOLAR_FESTIVALS.put("03-08", "妇女节");
        SOLAR_FESTIVALS.put("03-12", "植树节");
        SOLAR_FESTIVALS.put("04-01", "愚人节");
        SOLAR_FESTIVALS.put("04-22", "地球日");
        SOLAR_FESTIVALS.put("05-04", "青年节");
        SOLAR_FESTIVALS.put("05-10", "母亲节");
        SOLAR_FESTIVALS.put("05-12", "护士节");
        SOLAR_FESTIVALS.put("06-01", "儿童节");
        SOLAR_FESTIVALS.put("06-21", "父亲节");
        SOLAR_FESTIVALS.put("07-01", "建党节");
        SOLAR_FESTIVALS.put("08-01", "建军节");
        SOLAR_FESTIVALS.put("08-06", "火把节");
        SOLAR_FESTIVALS.put("09-10", "教师节");
        SOLAR_FESTIVALS.put("10-01", "国庆节");
        SOLAR_FESTIVALS.put("10-31", "万圣夜");
        SOLAR_FESTIVALS.put("11-01", "万圣节");
        SOLAR_FESTIVALS.put("11-08", "记者节");
        SOLAR_FESTIVALS.put("11-17", "学生日");
        SOLAR_FESTIVALS.put("11-26", "感恩节");
        SOLAR_FESTIVALS.put("12-04", "宪法日");
        SOLAR_FESTIVALS.put("12-24", "平安夜");
        SOLAR_FESTIVALS.put("12-25", "圣诞节");
    }

    // ------------------------ 数据模型类 ------------------------
    static class CalendarRoot {
        private int code;
        private String year;
        private int count;
        private List<CalendarDay> data;

        // Getters and Setters
        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getYear() {
            return year;
        }

        public void setYear(String year) {
            this.year = year;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public List<CalendarDay> getData() {
            return data;
        }

        public void setData(List<CalendarDay> data) {
            this.data = data;
        }
    }

    static class CalendarDay {
        private String date;
        private int type;
        private int is_holiday;
        private String name;
        private int wage;
        private Integer after;
        private int week;
        private String target;
        private String lunar;
        private String extra_info;

        // Getters and Setters
        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getIs_holiday() {
            return is_holiday;
        }

        public void setIs_holiday(int is_holiday) {
            this.is_holiday = is_holiday;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getWage() {
            return wage;
        }

        public void setWage(int wage) {
            this.wage = wage;
        }

        public Integer getAfter() {
            return after;
        }

        public void setAfter(Integer after) {
            this.after = after;
        }

        public int getWeek() {
            return week;
        }

        public void setWeek(int week) {
            this.week = week;
        }

        public String getTarget() {
            return target;
        }

        public void setTarget(String target) {
            this.target = target;
        }

        public String getLunar() {
            return lunar;
        }

        public void setLunar(String lunar) {
            this.lunar = lunar;
        }

        public String getExtra_info() {
            return extra_info;
        }

        public void setExtra_info(String extra_info) {
            this.extra_info = extra_info;
        }
    }

    static class HolidayInfo {
        private int type; // 0=工作日，1=周末，2=节假日，4=调休补班
        private boolean isHoliday;
        private String name;
        private int wage; // 1=正常工资，2=2倍，3=3倍
        private Integer after; // 调休标记
        private String target; // 关联节日

        // Getters and Setters
        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public boolean isHoliday() {
            return isHoliday;
        }

        public void setHoliday(boolean holiday) {
            isHoliday = holiday;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getWage() {
            return wage;
        }

        public void setWage(int wage) {
            this.wage = wage;
        }

        public Integer getAfter() {
            return after;
        }

        public void setAfter(Integer after) {
            this.after = after;
        }

        public String getTarget() {
            return target;
        }

        public void setTarget(String target) {
            this.target = target;
        }
    }

    // ------------------------ 测试方法 ------------------------
    public static void main(String[] args) {
        CalendarGenerator generator = new CalendarGenerator();
        try {
            // 生成2026年日历
            String calendarJson = generator.generateYearCalendar(2026);
            System.out.println(calendarJson);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}