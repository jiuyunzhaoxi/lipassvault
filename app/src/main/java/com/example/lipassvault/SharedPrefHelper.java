package com.example.lipassvault;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class SharedPrefHelper {
    private static final String PREFS_NAME = "lipass_prefs";
    private static final String KEY_MASTER_PASSWORD = "master_password";
    private static final int PBKDF2_ITERATIONS = 10000;
    private static final int PBKDF2_KEY_LENGTH = 256;

    private final SharedPreferences sharedPreferences;

    public SharedPrefHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // 使用PBKDF2增强密码存储安全性
    public void saveMasterPassword(String password) {
        try {
            String salt = generateSalt();
            String hash = hashPassword(password, salt);
            String combined = salt + ":" + hash;

            sharedPreferences.edit()
                    .putString(KEY_MASTER_PASSWORD, combined)
                    .apply();
            Log.d("SharedPrefHelper", "主密码已安全保存");
        } catch (Exception e) {
            Log.e("SharedPrefHelper", "保存密码失败", e);
            // 回退到简单hash
            sharedPreferences.edit()
                    .putString(KEY_MASTER_PASSWORD, String.valueOf(password.hashCode()))
                    .apply();
        }
    }

    public boolean verifyMasterPassword(String password) {
        try {
            String stored = sharedPreferences.getString(KEY_MASTER_PASSWORD, "");

            if (stored == null || stored.isEmpty()) {
                return false;
            }

            if (stored.contains(":")) {
                // 新版本PBKDF2验证
                String[] parts = stored.split(":");
                if (parts.length == 2) {
                    String salt = parts[0];
                    String storedHash = parts[1];
                    String inputHash = hashPassword(password, salt);
                    return storedHash != null && storedHash.equals(inputHash);
                }
            }

            // 旧版本hashCode验证（兼容性）
            return stored.equals(String.valueOf(password.hashCode()));
        } catch (Exception e) {
            Log.e("SharedPrefHelper", "验证密码失败", e);
            return false;
        }
    }

    public boolean hasMasterPassword() {
        return sharedPreferences.contains(KEY_MASTER_PASSWORD);
    }

    public void saveSetting(String key, String value) {
        sharedPreferences.edit().putString(key, value).apply();
    }

    public String getSetting(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    private String generateSalt() {
        byte[] salt = new byte[16];
        for (int i = 0; i < salt.length; i++) {
            salt[i] = (byte) (Math.random() * 256);
        }
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    private String hashPassword(String password, String salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] saltBytes = Base64.decode(salt, Base64.NO_WRAP);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                saltBytes,
                PBKDF2_ITERATIONS,
                PBKDF2_KEY_LENGTH
        );

        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = skf.generateSecret(spec).getEncoded();

        return Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    // 清除所有数据（用于退出登录）
    public void clearAll() {
        sharedPreferences.edit().clear().apply();
    }
}