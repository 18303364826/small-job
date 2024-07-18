package cn.zht;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class WorkTimeCalculator {

    /**
     * 根据接收时间和处理时间获取应答工时
     *
     * @param receipttime 接收时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param handletime  处理时间（格式：yyyy-MM-dd HH:mm:ss）
     * @return 应答工时（保留三位小数）
     */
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

    /**
     * 检查接收时间和处理时间之间是否包含整个周末
     *
     * @param start 接收时间
     * @param end   处理时间
     * @return 如果包含整个周末，返回 true，否则返回 false
     */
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

    public static void main(String[] args) {
        // 测试函数
        String receipttime1 = "2024-07-19 09:00:00";
        String handletime1 = "2024-07-22 18:00:00"; // 包含周六和周日
        System.out.println(getReplyWorkTime(receipttime1, handletime1)); // 应该输出1.500

        String receipttime2 = "2024-07-19 09:00:00";
        String handletime2 = "2024-07-20 14:00:00"; // 计算周六
        System.out.println(getReplyWorkTime(receipttime2, handletime2)); // 应该输出1.500

        String receipttime3 = "2024-07-19 09:00:00";
        String handletime3 = "2024-07-21 18:00:00"; // 计算周六和周日
        System.out.println(getReplyWorkTime(receipttime3, handletime3)); // 应该输出1.500

        String receipttime4 = "2024-07-20 09:00:00";
        String handletime4 = "2024-07-21 14:00:00"; // 计算周六和周日
        System.out.println(getReplyWorkTime(receipttime4, handletime4)); // 应该输出1.500

        String receipttime5 = "2024-07-21 09:00:00";
        String handletime5 = "2024-07-22 14:00:00"; // 计算周日
        System.out.println(getReplyWorkTime(receipttime5, handletime5)); // 应该输出1.500
    }
}
