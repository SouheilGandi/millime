package com.proxy.pay.repositories.enc;


import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import com.proxy.pay.exception.EncryptionException;

import java.lang.reflect.Field;

// public class EncryptionEntityListener {

//     private final EncryptionService encryptionService;

//     public EncryptionEntityListener(EncryptionService encryptionService) {
//         this.encryptionService = encryptionService;
//     }

//     @PrePersist
//     @PreUpdate
//     public void encryptFields(Object entity) throws IllegalAccessException, EncryptionException {
//         Class<?> entityClass = entity.getClass();
//         Field[] fields = entityClass.getDeclaredFields();

//         for (Field field : fields) {
//             Encrypted encryptedAnnotation = field.getAnnotation(Encrypted.class);
//             if (encryptedAnnotation != null) {
//                 field.setAccessible(true);
//                 Object value = field.get(entity);

//                 if (value != null) {
//                     String encryptedValue = encryptionService.encrypt(value.toString(), encryptedAnnotation.maxLength());
//                     field.set(entity, encryptedValue);
//                 }
//             }
//         }
//     }
  
    
// }

import java.util.Arrays;
import java.util.List;

public class EncryptionEntityListener {

    private final EncryptionService encryptionService = new EncryptionService();

    @PrePersist
    @PreUpdate
    public void encryptEntity(Object entity) {
        processFields(entity, true);
    }

    @PostLoad
    public void decryptEntity(Object entity) {
        processFields(entity, false);
    }

    private void processFields(Object entity, boolean encrypt) {


            // Check if encryption is disabled (plaintext mode)
    if ("CLAIR".equalsIgnoreCase(encryptionService.getEncryptionType()) || 
        "PLAIN".equalsIgnoreCase(encryptionService.getEncryptionType())) {
        return; // Skip processing for plaintext
    }
        // Get fields from the centralized configuration
        List<String> centralizedFields = EncryptionConfig.getEncryptedFields(entity.getClass());
    
        Arrays.stream(entity.getClass().getDeclaredFields())
              .filter(field -> field.isAnnotationPresent(Encrypted.class) || centralizedFields.contains(field.getName()))
              .forEach(field -> {
                  field.setAccessible(true);
    
                  Encrypted encryptedAnnotation = field.getAnnotation(Encrypted.class);
                  int maxLength = encryptedAnnotation != null ? encryptedAnnotation.maxLength() : Integer.MAX_VALUE;
    
                  try {
                      Object value = field.get(entity);
                      if (value != null) {
                          if (encrypt) {
                              // Encrypt if not already encrypted
                              if (!encryptionService.isEncrypted(value.toString())) {
                                  field.set(entity, encryptionService.encrypt(value.toString(), maxLength));
                              }
                          } else {
                              // Decrypt if encrypted
                              if (encryptionService.isEncrypted(value.toString())) {
                                  field.set(entity, encryptionService.decrypt(value.toString()));
                              }
                          }
                      }
                  } catch (IllegalAccessException | IllegalArgumentException | EncryptionException e) {
                      throw new RuntimeException("Failed to process field: " + field.getName(), e);
                  }
              });
    }
   
}


































