package com.proxy.pay.repositories.enc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.proxy.pay.exception.EncryptionException;
import com.proxy.pay.helpers.AESEncryptionUtility;

import lombok.Data;
@Data
@Component
public class EncryptionService {

    @Value("${encryption.type:BASE64}") // Default to BASE64 if not defined in application.properties
    private String encryptionType;

    
    public EncryptionService() {
        if (encryptionType == null || encryptionType.isEmpty()) {
            encryptionType = "CLAIR"; // Explicitly set a fallback value
        }
    }

    public String encrypt(String value, int maxLength) throws EncryptionException {
        String encryptedValue=value;

        switch (encryptionType.toUpperCase()) {
            case "BASE64":
                encryptedValue = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
                break;

            case "AES":
                try {
                    encryptedValue = AESEncryptionUtility.encrypt(value);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                break;

            case "CLAIR": // 'CLAIR' or plaintext, simply return the input value
            case "PLAIN": // Equivalent term if 'CLAIR' was meant to be plaintext
                encryptedValue = value;
                break;

            default:
                throw new EncryptionException("Unsupported encryption type: " + encryptionType);
        }

        // Check if the encrypted value exceeds the maxLength
        if (maxLength > 0 && encryptedValue.length() > maxLength) {
            throw new EncryptionException("Encrypted value exceeds maximum length of " + maxLength);
        }

        return encryptedValue;
    }

    public String decrypt(String encryptedValue) throws EncryptionException {
        switch (encryptionType.toUpperCase()) {
            case "BASE64":
                return new String(Base64.getDecoder().decode(encryptedValue));

            case "AES":
                try {
                    return AESEncryptionUtility.decrypt(encryptedValue);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

            case "CLAIR": // 'CLAIR' or plaintext, simply return the input value
            case "PLAIN":
                return encryptedValue;

            default:
                throw new EncryptionException("Unsupported encryption type: " + encryptionType);
        }
    }
    // public String encrypt(String value, int maxLength) throws EncryptionException {
    //     // Perform the encryption (mocked here as Base64 encoding for simplicity)
    //     String encryptedValue = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));    
    //     // Check if the encrypted value exceeds the maxLength
    //     if (maxLength > 0 && encryptedValue.length() > maxLength) {
    //         throw new EncryptionException("Encrypted value exceeds maximum length of " + maxLength);
    //     }

    //     return encryptedValue;
    // }

    // public String decrypt(String encryptedValue) {
    //     // Implement decryption logic
    //     return new String(Base64.getDecoder().decode(encryptedValue));
    // }

    public boolean isEncrypted(String string) {
        // TODO Auto-generated method stub

        return !isNumber(string) && isBase64(string) ;
    }



    // Regex to match Base64-encoded strings
    private static final Pattern BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9+/=]+$");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("^[0-9]+$");

    public static boolean isNumber(String str) {
        // Check if string is a number
        if (NUMBER_PATTERN.matcher(str).matches()) {
            return true;
        }
        return false;
    }

    /**
     * Checks if a string is Base64 encoded.
     * 
     * @param str the string to check
     * @return true if the string is Base64 encoded, false otherwise
     */
    public static boolean isBase64(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }

        // Check if length is a multiple of 4
        if (str.length() % 4 != 0) {
            return false;
        }

        // Check if string matches the Base64 character set
        if (!BASE64_PATTERN.matcher(str).matches()) {
            return false;
        }

        // Try to decode the string, catch any decoding errors
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(str);

            // Attempt to convert to UTF-8; this ensures it's not random binary data
            new String(decodedBytes, StandardCharsets.UTF_8);

            return true;  // Successfully decoded, so it is valid Base64
        } catch (IllegalArgumentException e) {
            return false; // Invalid Base64 string
        }
    }
}



