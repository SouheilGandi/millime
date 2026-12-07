package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutOperationEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutOperationRepository extends JpaRepository<StatutOperationEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<StatutOperationEntity> findByStatutOperationCode(String code);
  



   @Transactional
   @Modifying
   @Query("delete from StatutOperationEntity u where u.statutOperationId in ?1")
   void deleteStatutOperationByIds(List<Long> ids);
}