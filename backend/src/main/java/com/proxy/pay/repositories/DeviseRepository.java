package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.DeviseEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DeviseRepository extends JpaRepository<DeviseEntity,Long> {
// public interface DeviseRepository extends PagingAndSortingRepository <DeviseEntity, Long> {
   List<DeviseEntity> findByDeviseCodeNum(String CodeNum);
   List<DeviseEntity> findByDeviseCodeAlpha(String CodeAlphaNum); 

   
   List<DeviseEntity> findByDeviseBoolPaiTrue(); 
   DeviseEntity findFirstByDeviseBoolPaiTrue(); 

   DeviseEntity findFirstByDeviseBoolPaiTrueAndDeviseLangue(String deviseLangue);
   DeviseEntity findByDeviseCodeNumAndDeviseLangue(String CodeNum,String deviseLangue );
   DeviseEntity findByDeviseCodeAlphaAndDeviseLangue(String CodeAlphaNum,String deviseLangue); 



   DeviseEntity findFirstByDeviseCodeAlpha(String CodeAlphaNum); 

   @Transactional
   @Modifying
   @Query("delete from DeviseEntity u where u.deviseId in ?1")
   void deleteDeviseByIds(List<Long> ids);


}