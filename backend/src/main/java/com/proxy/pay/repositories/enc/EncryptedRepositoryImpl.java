package com.proxy.pay.repositories.enc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;

import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import com.proxy.pay.exception.EncryptionException;

public class EncryptedRepositoryImpl<T, ID> extends SimpleJpaRepository<T, ID>
        implements EncryptedRepository<T, ID> {

    private final EncryptionService encryptionService;

    public EncryptedRepositoryImpl(JpaEntityInformation<T, ?> entityInformation,
            EntityManager entityManager,
            EncryptionService encryptionService) {
        super(entityInformation, entityManager);
        this.encryptionService = encryptionService;
    }

    @Override
    public <S extends T> S save(S entity) {
        encryptEntityFields(entity);
        return super.save(entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        Optional<T> entity = super.findById(id);
        entity.ifPresent(this::decryptEntityFields);
        return entity;
    }

    @Override
    public List<T> findAll() {
        List<T> entities = super.findAll();
        entities.forEach(this::decryptEntityFields);
        return entities;
    }

    // Additional method overrides (e.g., saveAll, delete, etc.) as needed

    private void encryptEntityFields(T entity) {
        Arrays.stream(entity.getClass().getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Encrypted.class))
                .forEach(field -> {
                    field.setAccessible(true);
                    try {
                        Object value = field.get(entity);
                        if (value != null) {
                            // Get the maxLength from the @Encrypted annotation
                            Encrypted encryptedAnnotation = field.getAnnotation(Encrypted.class);
                            int maxLength = encryptedAnnotation.maxLength();

                            // Encrypt the value with maxLength
                            String encryptedValue = encryptionService.encrypt(value.toString(), maxLength);

                            // Set the encrypted value to the field
                            field.set(entity, encryptedValue);
                        }
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("Failed to access field for encryption", e);
                    } catch (EncryptionException e) {
                        throw new RuntimeException("Failed to encrypt field: " + e.getMessage(), e);
                    }
                });
    }

    private void decryptEntityFields(T entity) {
        Arrays.stream(entity.getClass().getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Encrypted.class))
                .forEach(field -> {
                    field.setAccessible(true);
                    try {
                        Object value = field.get(entity);
                        if (value != null) {
                            field.set(entity, encryptionService.decrypt(value.toString()));
                        }
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("IllegalAccessException in field decrypt ", e);
                    } catch (EncryptionException e) {
                        throw new RuntimeException("Failed to decrypt field", e);
                    }
                });
    }
}
