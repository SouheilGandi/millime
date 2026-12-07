package com.proxy.pay.repositories.enc;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EncryptionConfig {

    private static final Map<Class<?>, List<String>> encryptedFields = new HashMap<>();

    public static void registerEncryptedFields(Class<?> entityClass, List<String> fields) {
        encryptedFields.put(entityClass, fields);
    }

    public static List<String> getEncryptedFields(Class<?> entityClass) {
        return encryptedFields.getOrDefault(entityClass, List.of());
    }
}
