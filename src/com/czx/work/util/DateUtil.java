package com.czx.work.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
    // 日期格式化（yyyy-MM-dd HH:mm:ss）
    public static String format(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }

    // 计算两个日期的天数差
    public static long getDaysBetween(Date startDate, Date endDate) {
        long diff = endDate.getTime() - startDate.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }
}
