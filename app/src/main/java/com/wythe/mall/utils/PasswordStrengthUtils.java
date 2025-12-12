package com.wythe.mall.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 密码强度检查工具类
 * 实现密码强度检查功能
 */
public class PasswordStrengthUtils {

    // 密码强度等级
    public static final int STRENGTH_WEAK = 1;
    public static final int STRENGTH_MEDIUM = 2;
    public static final int STRENGTH_STRONG = 3;

    /**
     * 检查密码强度
     * @param password 密码
     * @return 密码强度等级（1-弱，2-中，3-强）
     */
    public static int checkPasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            return STRENGTH_WEAK;
        }

        int strength = 0;

        // 检查是否包含数字
        if (containsDigit(password)) {
            strength++;
        }

        // 检查是否包含小写字母
        if (containsLowerCase(password)) {
            strength++;
        }

        // 检查是否包含大写字母
        if (containsUpperCase(password)) {
            strength++;
        }

        // 检查是否包含特殊字符
        if (containsSpecialCharacter(password)) {
            strength++;
        }

        // 检查密码长度
        if (password.length() >= 10) {
            strength++;
        }

        // 确定密码强度等级
        if (strength <= 2) {
            return STRENGTH_WEAK;
        } else if (strength <= 4) {
            return STRENGTH_MEDIUM;
        } else {
            return STRENGTH_STRONG;
        }
    }

    /**
     * 检查密码是否包含数字
     * @param password 密码
     * @return 是否包含数字
     */
    private static boolean containsDigit(String password) {
        Pattern pattern = Pattern.compile("[0-9]");
        Matcher matcher = pattern.matcher(password);
        return matcher.find();
    }

    /**
     * 检查密码是否包含小写字母
     * @param password 密码
     * @return 是否包含小写字母
     */
    private static boolean containsLowerCase(String password) {
        Pattern pattern = Pattern.compile("[a-z]");
        Matcher matcher = pattern.matcher(password);
        return matcher.find();
    }

    /**
     * 检查密码是否包含大写字母
     * @param password 密码
     * @return 是否包含大写字母
     */
    private static boolean containsUpperCase(String password) {
        Pattern pattern = Pattern.compile("[A-Z]");
        Matcher matcher = pattern.matcher(password);
        return matcher.find();
    }

    /**
     * 检查密码是否包含特殊字符
     * @param password 密码
     * @return 是否包含特殊字符
     */
    private static boolean containsSpecialCharacter(String password) {
        Pattern pattern = Pattern.compile("[^a-zA-Z0-9]");
        Matcher matcher = pattern.matcher(password);
        return matcher.find();
    }

    /**
     * 检查密码是否为弱密码
     * @param password 密码
     * @return 是否为弱密码
     */
    public static boolean isWeakPassword(String password) {
        return checkPasswordStrength(password) == STRENGTH_WEAK;
    }

    /**
     * 检查密码是否为中强度密码
     * @param password 密码
     * @return 是否为中强度密码
     */
    public static boolean isMediumPassword(String password) {
        return checkPasswordStrength(password) == STRENGTH_MEDIUM;
    }

    /**
     * 检查密码是否为强密码
     * @param password 密码
     * @return 是否为强密码
     */
    public static boolean isStrongPassword(String password) {
        return checkPasswordStrength(password) == STRENGTH_STRONG;
    }

    /**
     * 获取密码强度描述
     * @param password 密码
     * @return 密码强度描述
     */
    public static String getPasswordStrengthDescription(String password) {
        int strength = checkPasswordStrength(password);
        switch (strength) {
            case STRENGTH_WEAK:
                return "弱密码";
            case STRENGTH_MEDIUM:
                return "中强度密码";
            case STRENGTH_STRONG:
                return "强密码";
            default:
                return "未知";
        }
    }
}
