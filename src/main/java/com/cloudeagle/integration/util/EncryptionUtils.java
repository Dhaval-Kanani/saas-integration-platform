package com.cloudeagle.integration.util;

import org.jasypt.util.text.BasicTextEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EncryptionUtils {

    private final BasicTextEncryptor encryptor;

    public EncryptionUtils(@Value("${encryption.secret-key}") String secretKey) {
        this.encryptor = new BasicTextEncryptor();
        this.encryptor.setPassword(secretKey);
    }

    public String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        return encryptor.encrypt(plainText);
    }

    public String decrypt(String encryptedText) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return encryptedText;
        }
        return encryptor.decrypt(encryptedText);
    }
}
