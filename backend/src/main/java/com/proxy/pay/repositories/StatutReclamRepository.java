package com.proxy.pay.repositories;


import com.proxy.pay.entities.StatutReclamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StatutReclamRepository extends JpaRepository<StatutReclamEntity, Long> {
    Optional<StatutReclamEntity> findByStatutReclamCode(String code);
}
