package com.proxy.pay.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proxy.pay.entities.StatutIndicCompteEntity;

@Repository
public interface StatutIndicCompteRepository
        extends JpaRepository<StatutIndicCompteEntity, Long> {

    boolean existsByStatutIndicCompteCode(String statutIndicCompteCode);
}
