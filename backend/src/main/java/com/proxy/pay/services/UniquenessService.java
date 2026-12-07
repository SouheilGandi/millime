package com.proxy.pay.services;


import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;

public interface UniquenessService<E, R extends JpaRepository<E, Long>> {

    default void validateUniqueFields(E entity, R repository, Map<String, String> fieldRepositoryMethods, String entityName) throws Exception {
        for (Map.Entry<String, String> entry : fieldRepositoryMethods.entrySet()) {
            String fieldName = entry.getKey();
            String repositoryMethod = entry.getValue();

            // Use reflection to get the unique field value
            Method getter = entity.getClass().getMethod("get" + capitalize(fieldName));
            Object fieldValue = getter.invoke(entity);

            // Call the repository method dynamically
            Method repoMethod = repository.getClass().getMethod(repositoryMethod, fieldValue.getClass());
            List<?> existingEntities = (List<?>) repoMethod.invoke(repository, fieldValue);

            if (existingEntities!=null && !existingEntities.isEmpty()) {
                throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, 
                    entityName, 
                    fieldName + "=" + fieldValue
                );
            }
        }
    }


    default void validateUniqueFieldsOnUpdate(Long id, E entity, R repository, Map<String, String> fieldRepositoryMethods, String entityName) throws Exception {
        
        //Optional<E> existingEntityOpt = (Optional<E>) repository.getClass().getMethod("findById", Long.class).invoke(repository, id);
        Optional<E> existingEntityOpt = ((JpaRepository<E, Long>) repository).findById(id);

        if (!existingEntityOpt.isPresent()) {
            throw new MimException("CRUD",
                ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                entityName, 
                id.toString()
            );
        }

        E existingEntity = existingEntityOpt.get();

        for (Map.Entry<String, String> entry : fieldRepositoryMethods.entrySet()) {
            String fieldName = entry.getKey();
            String repositoryMethod = entry.getValue();

            Method getter = entity.getClass().getMethod("get" + capitalize(fieldName));
            Object newValue = getter.invoke(entity);
            Object oldValue = getter.invoke(existingEntity);

            if (!oldValue.equals(newValue)) {
                Method repoMethod = repository.getClass().getMethod(repositoryMethod, newValue.getClass());
                List<?> existingEntities = (List<?>) repoMethod.invoke(repository, newValue);

                if (!existingEntities.isEmpty()) {
                    throw new MimException("CRUD",
                        ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, 
                        entityName, 
                        fieldName + "=" + newValue
                    );
                }
            }
        }
    }

    default void validateEntityExists(Long id, R repository, String entityName) throws Exception {
        Optional<E> existingEntityOpt = ((JpaRepository<E, Long>) repository).findById(id);
        if (!existingEntityOpt.isPresent()) {
            throw new MimException("CRUD", 
                ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                entityName, 
                id.toString()
            );
        }
    }


    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
