package cn.zht;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TimestampConverter {

    public static String convertTimestampToDate(String timestamp, String format) {
        // 关键：将String类型时间戳转为long
        long time = Long.parseLong(timestamp);
        Date date = new Date(time);
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(date);
    }

    public static void main(String[] args) {
        String xxxx = "数字化管理中心1,数字化研发中心";
        if (xxxx.contains("数字化管理中心")) {
            System.out.println("xxxx = " + xxxx);
        } else {
            System.out.println("ssss");
        }
    }
    
}