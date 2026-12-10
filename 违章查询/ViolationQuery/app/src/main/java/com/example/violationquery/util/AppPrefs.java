package com.example.violationquery.util;

import android.content.Context;
import android.content.SharedPreferences;

/** 系统设置：用 SharedPreferences 保存提醒开关与扣分预警阈值 */
public final class AppPrefs {

    private static final String NAME = "violation_settings";
    private static final String KEY_REMIND = "remind_enabled";
    private static final String KEY_THRESHOLD = "point_threshold";

    private AppPrefs() {
    }

    private static SharedPreferences sp(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static boolean remindEnabled(Context context) {
        return sp(context).getBoolean(KEY_REMIND, true);
    }

    public static void setRemindEnabled(Context context, boolean enabled) {
        sp(context).edit().putBoolean(KEY_REMIND, enabled).apply();
    }

    public static int pointThreshold(Context context) {
        return sp(context).getInt(KEY_THRESHOLD, 9);
    }

    public static void setPointThreshold(Context context, int threshold) {
        sp(context).edit().putInt(KEY_THRESHOLD, threshold).apply();
    }
}
