package com.secmon.secmonnotice.utils.phone;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;

public class PhoneValidator {

    // 中国大陆手机号正则（11位，1开头）
    private static final String CHINA_MOBILE_REGEX = "^1[3-9]\\d{9}$";

    // 国际号码正则（支持 + 前缀，如 +8613812345678）
    private static final String INTERNATIONAL_REGEX = "^\\+?[0-9]{10,15}$";

    /**
     * 校验中国大陆手机号
     */
    public static boolean isValidChinaMobile(String phone) {
        return Pattern.matches(CHINA_MOBILE_REGEX, phone);
    }

    /**
     * 校验国际号码（宽松校验）
     */
    public static boolean isValidInternational(String phone) {
        return Pattern.matches(INTERNATIONAL_REGEX, phone);
    }

    /**
     * 格式化中国大陆手机号（13812345678 → 138-1234-5678）
     */
    public static String formatChinaMobile(String phone) {
        if (isValidChinaMobile(phone)) {
            return phone.substring(0, 3) + "-" + phone.substring(3, 7) + "-" + phone.substring(7);
        }
        return phone; // 不合法则返回原字符串
    }

    public static byte[] get16Byte(String phone){
        byte[] phoneBytes = phone.getBytes(StandardCharsets.UTF_8); // 11字节（UTF-8兼容ASCII）

        // 创建16字节的数组（128位）
        byte[] paddedBytes = new byte[16];

        // 填充前11字节（电话号码）
        System.arraycopy(phoneBytes, 0, paddedBytes, 0, phoneBytes.length);

        // 剩余5字节填充0（或其他值，如空格或特定标记）
        Arrays.fill(paddedBytes, phoneBytes.length, paddedBytes.length, (byte) 0);
        return paddedBytes;
    }

    // 辅助方法：字节数组转十六进制字符串
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }
    public static void main(String[] args) {
        String phone1 = "13812345678";
        String phone2 = "+8613812345678";
        String phone3 = "12345678901"; // 错误号码

        System.out.println(phone1 + " 是中国大陆手机号？ " + isValidChinaMobile(phone1));
        System.out.println(phone2 + " 是国际号码？ " + isValidInternational(phone2));
        System.out.println(phone3 + " 是中国大陆手机号？ " + isValidChinaMobile(phone3));

        System.out.println("格式化后：" + formatChinaMobile(phone1));
    }
}
