package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import com.proxy.pay.entities.CompteEntity;

import com.proxy.pay.entities.WalletEntity;

import org.springframework.data.repository.query.Param;



public interface CompteRepository extends JpaRepository<CompteEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    List<CompteEntity> findByCompteIntitule(@Param("nom") String name);
    
    CompteEntity findFirstByCompteRib(String compteRib);

    @Query("SELECT c FROM CompteEntity c WHERE c.compteRib = :compteRib")
    Optional<CompteEntity> findFirstByCompteRib2(String compteRib);

    @Transactional
    @Modifying
    @Query("delete from CompteEntity u where u.compteId in ?1")
    void deleteCompteByIds(List<Long> ids);
    @Query("SELECT MAX(CAST(SUBSTRING(c.compteRib, 8, 8) AS long)) FROM CompteEntity c WHERE c.compteRib IS NOT NULL")
    Long getMaxRibSequence();
}
