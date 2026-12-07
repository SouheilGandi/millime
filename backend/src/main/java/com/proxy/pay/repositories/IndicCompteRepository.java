package com.proxy.pay.repositories;
import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.IndicCompteEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.*;





public interface IndicCompteRepository extends JpaRepository<IndicCompteEntity,Long> {
// public interface IndicCompteRepository extends PagingAndSortingRepository <IndicCompteEntity, Long> {
   Optional<IndicCompteEntity> findByIndicCompteCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from IndicCompteEntity u where u.indicCompteId in ?1")
   void deleteIndicCompteByIds(List<Long> ids);

   // NEW: Find master indicators only
   @Query("SELECT i FROM IndicCompteEntity i WHERE i.indicCompteBoolMaitreDetail = 'M' AND i.deleted = false")
   List<IndicCompteEntity> findMasterIndicators();

   // NEW: Find detail indicators by master ID
   @Query("SELECT i FROM IndicCompteEntity i WHERE i.masterIndicator.indicCompteId = :masterId AND i.deleted = false")
   List<IndicCompteEntity> findDetailIndicatorsByMasterId(@Param("masterId") Long masterId);

   // NEW: Check if indicator is referenced as master
   @Query("SELECT COUNT(i) > 0 FROM IndicCompteEntity i WHERE i.masterIndicator.indicCompteId = :masterId AND i.deleted = false")
   boolean existsAsMasterReference(@Param("masterId") Long masterId);

   // NEW: Find by master/detail type
   List<IndicCompteEntity> findByIndicCompteBoolMaitreDetail(Character type);

   // UPDATE: Add includeDeleted parameter to existing findById
   @Query("SELECT i FROM IndicCompteEntity i WHERE i.indicCompteId = :id AND i.deleted = false")
   Optional<IndicCompteEntity> findActiveById(@Param("id") Long id);

   // NEW: Find including deleted
   @Query("SELECT i FROM IndicCompteEntity i WHERE i.indicCompteId = :id")
   Optional<IndicCompteEntity> findByIdIncludingDeleted(@Param("id") Long id);
   @Query("SELECT DISTINCT i FROM IndicCompteEntity i " +
           "LEFT JOIN FETCH i.masterIndicator " +
           "LEFT JOIN FETCH i.statutIndicCompte " +
           "WHERE i.deleted = false")
   List<IndicCompteEntity> findAllWithRelations();


}
