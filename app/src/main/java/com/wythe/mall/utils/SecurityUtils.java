package com.wythe.mall.utils;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.mindrot.jbcrypt.BCrypt;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;
import java.util.Base64;

/**
 * 安全加密工具类
 * 融合BCrypt双重加盐与国密SM4二次加密
 */
public class SecurityUtils {

    static {
        // 注册BouncyCastle提供SM4算法支持
        Security.addProvider(new BouncyCastleProvider());
    }

    // SM4算法名称
    private static final String SM4_ALGORITHM = "SM4";
    // SM4算法模式和填充方式
    private static final String SM4_TRANSFORMATION = "SM4/ECB/PKCS5Padding";
    // SM4密钥长度
    private static final int SM4_KEY_SIZE = 128;

    /**
     * BCrypt双重加盐加密
     * @param password 原始密码
     * @return 加密后的密码
     */
    public static String bcryptDoubleSaltEncrypt(String password) {
        // 第一次加盐加密
        String firstHash = BCrypt.hashpw(password, BCrypt.gensalt());
        // 第二次加盐加密
        return BCrypt.hashpw(firstHash, BCrypt.gensalt());
    }

    /**
     * BCrypt双重加盐验证
     * @param password 原始密码
     * @param hashedPassword 加密后的密码
     * @return 是否验证通过
     */
    public static boolean bcryptDoubleSaltVerify(String password, String hashedPassword) {
        // 第一次验证
        if (!BCrypt.checkpw(password, hashedPassword)) {
            return false;
        }
        // 第二次验证
        String firstHash = BCrypt.hashpw(password, BCrypt.gensalt());
        return BCrypt.checkpw(firstHash, hashedPassword);
    }

    /**
     * 生成SM4密钥
     * @return SM4密钥
     * @throws Exception 异常
     */
    public static String generateSM4Key() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(SM4_ALGORITHM, "BC");
        keyGenerator.init(SM4_KEY_SIZE);
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * SM4加密
     * @param data 待加密数据
     * @param key SM4密钥
     * @return 加密后的数据
     * @throws Exception 异常
     */
    public static String sm4Encrypt(String data, String key) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(Base64.getDecoder().decode(key), SM4_ALGORITHM);
        Cipher cipher = Cipher.getInstance(SM4_TRANSFORMATION, "BC");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        byte[] encrypted = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * SM4解密
     * @param encryptedData 加密后的数据
     * @param key SM4密钥
     * @return 解密后的数据
     * @throws Exception 异常
     */
    public static String sm4Decrypt(String encryptedData, String key) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(Base64.getDecoder().decode(key), SM4_ALGORITHM);
        Cipher cipher = Cipher.getInstance(SM4_TRANSFORMATION, "BC");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        return new String(decrypted);
    }

    /**
     * 双重加密：BCrypt双重加盐 + SM4二次加密
     * @param password 原始密码
     * @param sm4Key SM4密钥
     * @return 双重加密后的密码
     * @throws Exception 异常
     */
    public static String doubleEncrypt(String password, String sm4Key) throws Exception {
        // 先进行BCrypt双重加盐加密
        String bcryptHash = bcryptDoubleSaltEncrypt(password);
        // 再进行SM4加密
        return sm4Encrypt(bcryptHash, sm4Key);
    }

    /**
     * 双重验证：SM4解密 + BCrypt双重加盐验证
     * @param password 原始密码
     * @param encryptedPassword 双重加密后的密码
     * @param sm4Key SM4密钥
     * @return 是否验证通过
     * @throws Exception 异常
     */
    public static boolean doubleVerify(String password, String encryptedPassword, String sm4Key) throws Exception {
        // 先进行SM4解密
        String bcryptHash = sm4Decrypt(encryptedPassword, sm4Key);
        // 再进行BCrypt双重加盐验证
        return bcryptDoubleSaltVerify(password, bcryptHash);
    }

    /**
     * 生成硬件级密钥存储
     * @return 硬件级密钥
     */
    public static String generateHardwareKey() {
        // 这里可以结合Android Keystore系统实现硬件级密钥存储
        // 暂时使用UUID生成一个模拟的硬件密钥
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 检查密码强度
     * @param password 密码
     * @return 密码强度等级（1-弱，2-中，3-强）
     */
    public static int checkPasswordStrength(String password) {
        if (password.length() < 8) {
            return 1; // 弱
        }
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\d.*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\|,.<>\\/?].*");

        if (hasLetter && hasDigit && hasSpecial) {
            return 3; // 强
        } else if ((hasLetter && hasDigit) || (hasLetter && hasSpecial) || (hasDigit && hasSpecial)) {
            return 2; // 中
        } else {
            return 1; // 弱
        }
    }
}