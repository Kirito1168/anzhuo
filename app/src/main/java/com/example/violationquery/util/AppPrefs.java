package com.example.violationquery.util;

import android.content.Context;
import android.content.SharedPreferences;

/** 本地偏好设置：提醒开关、扣分阈值、登录态、违章预警订阅 */
public final class AppPrefs {

    private static final String NAME = "violation_settings";
    private static final String KEY_REMIND = "remind_enabled";
    private static final String KEY_THRESHOLD = "point_threshold";

    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_USER_ID = "current_user_id";
    private static final String KEY_USER_NAME = "current_username";
    private static final String KEY_USER_NICK = "current_nickname";
    private static final String KEY_REMEMBER = "remember_login";

    private static final String KEY_ALERT_ENABLED = "alert_enabled";
    private static final String KEY_ALERT_POINTS = "alert_points";
    private static final String KEY_ALERT_FINE = "alert_fine";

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

    // ---------------- 登录态 ----------------

    public static boolean isLoggedIn(Context context) {
        return sp(context).getBoolean(KEY_LOGGED_IN, false);
    }

    public static void setLoggedIn(Context context, int userId, String username, String nickname) {
        sp(context).edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, username)
                .putString(KEY_USER_NICK, nickname)
                .apply();
    }

    public static void logout(Context context) {
        sp(context).edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_NICK)
                .apply();
    }

    public static int currentUserId(Context context) {
        return sp(context).getInt(KEY_USER_ID, 0);
    }

    public static String currentUsername(Context context) {
        return sp(context).getString(KEY_USER_NAME, "");
    }

    public static String currentNickname(Context context) {
        return sp(context).getString(KEY_USER_NICK, "");
    }

    public static boolean rememberLogin(Context context) {
        return sp(context).getBoolean(KEY_REMEMBER, true);
    }

    public static void setRememberLogin(Context context, boolean remember) {
        sp(context).edit().putBoolean(KEY_REMEMBER, remember).apply();
    }

    // ---------------- 违章预警订阅 ----------------

    public static boolean alertEnabled(Context context) {
        return sp(context).getBoolean(KEY_ALERT_ENABLED, true);
    }

    public static void setAlertEnabled(Context context, boolean enabled) {
        sp(context).edit().putBoolean(KEY_ALERT_ENABLED, enabled).apply();
    }

    /** 触发预警的累计扣分阈值 */
    public static int alertPoints(Context context) {
        return sp(context).getInt(KEY_ALERT_POINTS, 9);
    }

    public static void setAlertPoints(Context context, int points) {
        sp(context).edit().putInt(KEY_ALERT_POINTS, points).apply();
    }

    /** 触发预警的罚款金额阈值（元） */
    public static int alertFine(Context context) {
        return sp(context).getInt(KEY_ALERT_FINE, 500);
    }

    public static void setAlertFine(Context context, int fine) {
        sp(context).edit().putInt(KEY_ALERT_FINE, fine).apply();
    }
}
