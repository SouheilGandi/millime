package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.SwitchEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface SwitchRepository extends JpaRepository<SwitchEntity,Long> {
// public interface SwitchRepository extends PagingAndSortingRepository <SwitchEntity, Long> {
   List<SwitchEntity> findBySwitchPaiCode(String Code);

   SwitchEntity findFirstBySwitchPaiCode(String Code);




   @Transactional
   @Modifying
   @Query("delete from SwitchEntity u where u.switchPaiId in ?1")
   void deleteSwitchByIds(List<Long> ids);

   SwitchEntity findFirstBySwitchPaiBoolMobileTrue();

}