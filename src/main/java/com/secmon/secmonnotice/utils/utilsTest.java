package com.secmon.secmonnotice.utils;

import com.secmon.secmonnotice.utils.hash.AES128Util;
import com.secmon.secmonnotice.utils.phone.PhoneValidator;

import java.util.Base64;

public class utilsTest {

    public static void main(String[] args) {
        try {
            // 1. 生成密钥
//            byte[] key = AES128Util.generateKey();
            byte[] key = PhoneValidator.get16Byte("17726698363");
            System.out.println("密钥: " + Base64.getEncoder().encodeToString(key));

            // 2. 加密
            String plaintext = "敏感数据123";
            String ciphertext = AES128Util.encrypt(plaintext, key);
            System.out.println("加密结果: " + ciphertext);

            // 3. 解密
            String decrypted = AES128Util.decrypt(ciphertext, key);
            System.out.println("解密结果: " + decrypted);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
