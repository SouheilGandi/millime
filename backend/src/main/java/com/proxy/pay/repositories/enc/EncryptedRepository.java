package com.proxy.pay.repositories.enc;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface EncryptedRepository<T, ID> extends JpaRepository<T, ID> {
    // No new methods required; use existing JpaRepository methods
}
