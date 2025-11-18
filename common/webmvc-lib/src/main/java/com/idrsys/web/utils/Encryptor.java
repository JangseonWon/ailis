package com.idrsys.web.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Encryptor {
    private byte[] secretKey;

    public Encryptor(String secretKey) {
        if (secretKey == null || secretKey.length() != 32) {
            throw new IllegalArgumentException("암호화 key가 유효하지 않습니다.");
        }
        this.secretKey = secretKey.getBytes(StandardCharsets.UTF_8);
    }

    public String encryptCBC(String source) {
        IvParameterSpec iv = new IvParameterSpec(secretKey, 0, 16);
        SecretKeySpec key = new SecretKeySpec(secretKey, "AES");

        byte[] encodedByte = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key, iv);

            byte[] crypted = cipher.doFinal(source.getBytes(StandardCharsets.UTF_8));
            encodedByte = Base64.getEncoder().encode(crypted);
        } catch(Exception ex) {
            throw new IllegalStateException("암호화에 실패하였습니다.", ex);
        }

        if (encodedByte == null) {
            throw new IllegalStateException("암호화에 실패하였습니다.");
        }
        return new String(encodedByte, StandardCharsets.UTF_8);
    }

    public String decryptCBC(String encryptedSrc) {
        IvParameterSpec iv = new IvParameterSpec(secretKey, 0, 16);
        SecretKeySpec key = new SecretKeySpec(secretKey, "AES");

        byte[] byteResult = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, iv);

            byte[] decodedByte = Base64.getDecoder().decode(encryptedSrc.getBytes(StandardCharsets.UTF_8));
            byteResult = cipher.doFinal(decodedByte);
        } catch (Exception ex) {
            throw new IllegalStateException("암호 해제에 실패하였습니다.", ex);
        }

        if (byteResult == null) {
            throw new IllegalStateException("암호 해제에 실패하였습니다.");
        }
        return new String(byteResult, StandardCharsets.UTF_8);
    }
}
