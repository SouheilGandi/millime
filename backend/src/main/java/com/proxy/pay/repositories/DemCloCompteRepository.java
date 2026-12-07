package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.DemCloCompteEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DemCloCompteRepository extends JpaRepository<DemCloCompteEntity,Long> {
   // public interface DemCloCompteRepository extends PagingAndSortingRepository <DemCloCompteEntity, Long> {
   // List<DemCloCompteEntity> findByDemCloCompteCode(String Code);


   DemCloCompteEntity findFirstByComptey_CompteRib(String rib);


   @Transactional
   @Modifying
   @Query("delete from DemCloCompteEntity u where u.demCloCompteId in ?1")
   void deleteDemCloCompteByIds(List<Long> ids);
}