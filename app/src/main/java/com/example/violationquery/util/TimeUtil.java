package com.example.violationquery.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** 日期与时间工具：统一数据库中的时间字符串格式 */
public final class TimeUtil {

    private static final SimpleDateFormat DATE_TIME =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
    private static final SimpleDateFormat DATE =
            new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    private TimeUtil() {
    }

    /** 当前时间，格式 yyyy-MM-dd HH:mm */
    public static synchronized String now() {
        return DATE_TIME.format(new Date());
    }

    /** 今天的日期，格式 yyyy-MM-dd */
    public static synchronized String today() {
        return DATE.format(new Date());
    }

    /** 在给定日期上加 days 天 */
    public static synchronized String addDays(String date, int days) {
        try {
            Calendar c = Calendar.getInstance();
            c.setTime(DATE.parse(date));
            c.add(Calendar.DAY_OF_MONTH, days);
            return DATE.format(c.getTime());
        } catch (Exception e) {
            return date;
        }
    }

    /** 计算 from 到 to 相差天数，to 早于 from 时返回负数 */
    public static synchronized int daysBetween(String from, String to) {
        try {
            long diff = DATE.parse(to).getTime() - DATE.parse(from).getTime();
            return (int) (diff / (24L * 60 * 60 * 1000));
        } catch (Exception e) {
            return 0;
        }
    }

    /** 违章到期提示文案 */
    public static String deadlineText(String deadline) {
        if (deadline == null || deadline.length() < 10) {
            return "未设置截止日期";
        }
        int days = daysBetween(today(), deadline.substring(0, 10));
        if (days < 0) {
            return "已逾期 " + (-days) + " 天";
        }
        if (days == 0) {
            return "今天到期";
        }
        return "还有 " + days + " 天到期";
    }

    /** 解析 yyyy-MM-dd 字符串为 Date，格式非法时抛出异常由调用方处理 */
    public static synchronized Date parseDate(String date) throws Exception {
        return DATE.parse(date);
    }

    /** 生成交易流水号，形如 20261209143025631 */
    public static synchronized String tradeNo() {
        return new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.CHINA).format(new Date());
    }

    /** 金额格式化为两位小数 */
    public static String money(double value) {
        return String.format(Locale.CHINA, "%.2f", value);
    }
}
