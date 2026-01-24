package com.example.baidu.promotion.util;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

/**
 * 优惠券码生成器工具类
 */
public class CouponCodeGenerator {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int DEFAULT_LENGTH = 12;
    private static final SecureRandom random = new SecureRandom();
    
    private static final Set<String> generatedCodes = new HashSet<>();

    /**
     * 生成唯一优惠券码
     */
    public static String generateUniqueCode() {
        return generateUniqueCode(DEFAULT_LENGTH);
    }

    /**
     * 生成指定长度的唯一优惠券码
     */
    public static String generateUniqueCode(int length) {
        String code;
        do {
            code = generateRandomCode(length);
        } while (generatedCodes.contains(code));
        
        generatedCodes.add(code);
        return code;
    }

    /**
     * 批量生成唯一优惠券码
     */
    public static Set<String> generateBatchCodes(int quantity) {
        return generateBatchCodes(quantity, DEFAULT_LENGTH);
    }

    /**
     * 批量生成指定长度的唯一优惠券码
     */
    public static Set<String> generateBatchCodes(int quantity, int length) {
        Set<String> codes = new HashSet<>();
        while (codes.size() < quantity) {
            String code = generateUniqueCode(length);
            codes.add(code);
        }
        return codes;
    }

    /**
     * 生成随机优惠券码
     */
    private static String generateRandomCode(int length) {
        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }
        return code.toString();
    }

    /**
     * 验证优惠券码格式
     */
    public static boolean isValidCodeFormat(String code) {
        if (code == null || code.length() != DEFAULT_LENGTH) {
            return false;
        }
        return code.matches("[A-Z0-9]+");
    }

    /**
     * 清除生成的代码缓存（用于测试）
     */
    public static void clearCache() {
        generatedCodes.clear();
    }

    /**
     * 获取已生成的代码数量
     */
    public static int getGeneratedCount() {
        return generatedCodes.size();
    }
}