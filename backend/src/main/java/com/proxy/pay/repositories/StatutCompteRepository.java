package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutCompteRepository extends JpaRepository<StatutCompteEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<StatutCompteEntity> findByStatutCompteCode(String code);

   StatutCompteEntity findFirstByStatutCompteCode(String code);

  



   @Transactional
   @Modifying
   @Query("delete from StatutCompteEntity u where u.statutCompteId in ?1")
   void deleteStatutCompteByIds(List<Long> ids);
}