package com.proxy.pay.repositories.enc;

import jakarta.persistence.EntityManager;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactoryBean;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;



public class EncryptedRepositoryFactoryBean<R extends JpaRepository<T, ID>, T, ID>
        extends JpaRepositoryFactoryBean<R, T, ID> {

    public EncryptedRepositoryFactoryBean(Class<? extends R> repositoryInterface) {
        super(repositoryInterface);
    }

    @Override
    protected RepositoryFactorySupport createRepositoryFactory(EntityManager entityManager) {
        return new EncryptedRepositoryFactory<>(entityManager);
    }
}


class EncryptedRepositoryFactory<T, ID> extends JpaRepositoryFactory {
    private final EntityManager entityManager;

    public EncryptedRepositoryFactory(EntityManager entityManager) {
        super(entityManager);
        this.entityManager = entityManager;
    }

    @Override
    protected SimpleJpaRepository<?, ?> getTargetRepository(RepositoryInformation information, 
                                                            EntityManager entityManager) {
        JpaEntityInformation<?, ?> entityInformation = getEntityInformation(information.getDomainType());
        return new EncryptedRepositoryImpl<>(entityInformation, entityManager, new EncryptionService());
    }

    @Override
    protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
        return EncryptedRepositoryImpl.class;
    }
}


