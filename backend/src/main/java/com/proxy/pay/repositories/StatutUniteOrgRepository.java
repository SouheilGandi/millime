package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutUniteOrgEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutUniteOrgRepository extends JpaRepository<StatutUniteOrgEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<StatutUniteOrgEntity> findByStatutUniteOrgCode(String code);



   // Or if you want a single result, use findFirst
   StatutUniteOrgEntity findFirstByStatutUniteOrgCode(String statutUniteOrgCode);

   // Or use Optional for single result
   Optional<StatutUniteOrgEntity> findOneByStatutUniteOrgCode(String statutUniteOrgCode);

   @Transactional
   @Modifying
   @Query("delete from StatutUniteOrgEntity u where u.statutUniteOrgId in ?1")
   void deleteStatutUniteOrgByIds(List<Long> ids);
}