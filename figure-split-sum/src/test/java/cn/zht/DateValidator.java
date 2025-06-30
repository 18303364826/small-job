package cn.zht;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateValidator {

    /**
     * 校验日期字符串是否符合'yyyy-mm-dd'格式且有效
     *
     * @param dateStr 待校验的日期字符串，格式应为'yyyy-mm-dd'
     * @Exception 如果日期字符串格式错误或无效，则抛出异常
     */
    public static void checkDateFormat(String dateStr) throws Exception {
        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        try {
            // 尝试解析日期字符串 
            LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            // 处理格式错误或日期无效的情况
            throw new Exception(dateStr + ": 日期格式不合法，请填写有效的日期，格式:yyyy-mm-dd");
        }
    }

    // 使用示例
    public static void main(String[] args) throws Exception {
        String date = "2025-06-31";
        checkDateFormat(date);
    }
}    