package com.secmon.secmonnotice.utils.hash;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class AES128Util {

    // 算法参数配置
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding"; // AES-128-CBC 模式
    private static final int KEY_SIZE = 16; // 128位 = 16字节
    private static final int IV_SIZE = 16;  // CBC模式需要16字节IV

    /**
     * 生成随机AES-128密钥
     */
    public static byte[] generateKey() {
        byte[] key = new byte[KEY_SIZE];
        new SecureRandom().nextBytes(key); // 使用安全随机数
        return key;
    }

    /**
     * 加密方法
     * @param plaintext 明文数据
     * @param key 128位密钥（16字节）
     * @return 加密结果（格式：IV + 密文，Base64编码）
     */
    public static String encrypt(String plaintext, byte[] key) throws Exception {
        // 参数校验
        if (key.length != KEY_SIZE) {
            throw new IllegalArgumentException("密钥长度必须为128位（16字节）");
        }

        // 生成随机IV（初始化向量）
        byte[] iv = new byte[IV_SIZE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);

        // 初始化加密器
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

        // 执行加密
        byte[] encrypted = cipher.doFinal(plaintext.getBytes("UTF-8"));

        // 组合IV和密文（IV不需要保密，但需要唯一性）
        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }



    /**
     * 解密方法
     * @param ciphertext 加密后的Base64字符串
     * @param key 128位密钥（16字节）
     * @return 解密后的明文
     */
    public static String decrypt(String ciphertext, byte[] key) throws Exception {
        // 参数校验
        if (key.length != KEY_SIZE) {
            throw new IllegalArgumentException("密钥长度必须为128位（16字节）");
        }

        // 解码Base64
        byte[] combined = Base64.getDecoder().decode(ciphertext);

        // 拆分IV和密文
        byte[] iv = new byte[IV_SIZE];
        byte[] encrypted = new byte[combined.length - IV_SIZE];
        System.arraycopy(combined, 0, iv, 0, IV_SIZE);
        System.arraycopy(combined, IV_SIZE, encrypted, 0, encrypted.length);

        // 初始化解密器
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        // 执行解密
        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, "UTF-8");
    }
}
