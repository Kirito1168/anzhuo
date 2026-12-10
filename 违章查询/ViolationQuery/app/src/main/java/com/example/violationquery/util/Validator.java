package com.example.violationquery.util;

import android.text.TextUtils;

import java.util.regex.Pattern;

/** 输入校验：车牌号、车架号、发动机号 */
public final class Validator {

    /** 普通民用车牌：省份汉字 + 发牌机关字母 + 5~6 位序号 */
    private static final Pattern PLATE =
            Pattern.compile("^[\\u4e00-\\u9fa5][A-Z][A-Z0-9]{5,6}$");
    /** 车架号 VIN：17 位，不含 I、O、Q */
    private static final Pattern VIN =
            Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");
    /** 发动机号：6~20 位字母或数字 */
    private static final Pattern ENGINE =
            Pattern.compile("^[A-Z0-9]{6,20}$");

    private Validator() {
    }

    public static String normalizePlate(String plate) {
        return plate == null ? "" : plate.trim().toUpperCase();
    }

    public static boolean isPlate(String plate) {
        return !TextUtils.isEmpty(plate) && PLATE.matcher(normalizePlate(plate)).matches();
    }

    public static boolean isVin(String vin) {
        return !TextUtils.isEmpty(vin)
                && VIN.matcher(vin.trim().toUpperCase()).matches();
    }

    public static boolean isEngine(String engine) {
        return !TextUtils.isEmpty(engine)
                && ENGINE.matcher(engine.trim().toUpperCase()).matches();
    }

    /** 根据查询类型校验输入，返回 null 表示合法 */
    public static String checkQueryKey(String key, String type) {
        if (TextUtils.isEmpty(key)) {
            return "请输入查询信息";
        }
        if ("vin".equals(type)) {
            return isVin(key) ? null : "车架号应为 17 位字母或数字（不含 I、O、Q）";
        }
        if ("engine".equals(type)) {
            return isEngine(key) ? null : "发动机号应为 6~20 位字母或数字";
        }
        return isPlate(key) ? null : "车牌号格式不正确，例如：苏A12345";
    }
}
