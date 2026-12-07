package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.CaisseEntity;



public interface CaisseRepository extends JpaRepository<CaisseEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    List<CaisseEntity >findByCaisseCode(String Code);

   // CaisseEntity findFirstByCaisseCode(String Code);

    Optional <CaisseEntity> findFirstByCaisseCode(String Code);

    
    @Transactional
    @Modifying
    @Query("delete from CaisseEntity u where u.caisseId in ?1")
    void deleteCaisseByIds(List<Long> ids);
}