package com.proxy.pay.helpers;


import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

public class AESEncryptionUtility {

    private static final String ALGORITHM = "AES";
    private static final String KEY_FILE_PATH = "secretKey.txt";

    // Method to load or generate a secret key
    public static SecretKey getSecretKey() throws Exception {
        if (Files.exists(Paths.get(KEY_FILE_PATH))) {
            return loadSecretKey(KEY_FILE_PATH);
        } else {
            SecretKey secretKey = generateSecretKey();
            saveSecretKey(secretKey, KEY_FILE_PATH);
            return secretKey;
        }
    }

    // Method to generate a new AES secret key
    private static SecretKey generateSecretKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(128); // AES key size
        return keyGen.generateKey();
    }

    // Method to save the secret key to a file
    private static void saveSecretKey(SecretKey secretKey, String filePath) throws IOException {
        String encodedKey = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(encodedKey.getBytes());
        }
    }

    // Method to load the secret key from a file
    private static SecretKey loadSecretKey(String filePath) throws IOException {
        byte[] encodedKey = Files.readAllBytes(Paths.get(filePath));
        byte[] decodedKey = Base64.getDecoder().decode(new String(encodedKey));
        return new SecretKeySpec(decodedKey, 0, decodedKey.length, ALGORITHM);
    }

    // Method to encrypt a string
    public static String encrypt(String plainText) throws Exception {
        SecretKey secretKey = getSecretKey();
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // Method to decrypt a string
    public static String decrypt(String encryptedText) throws Exception {
        SecretKey secretKey = getSecretKey();
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
        return new String(decryptedBytes);
    }

    // Example usage
    public static void main(String[] args) {
        try {
            String originalText = "Hello, World!";
            System.out.println("Original Text: " + originalText);

            String encryptedText = encrypt(originalText);
            System.out.println("Encrypted Text: " + encryptedText);

            String decryptedText = decrypt(encryptedText);
            System.out.println("Decrypted Text: " + decryptedText);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
