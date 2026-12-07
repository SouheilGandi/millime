package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.StatutWalletEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutWalletRepository extends JpaRepository<StatutWalletEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<StatutWalletEntity> findByStatutWalletCode(String code);


   StatutWalletEntity findFirstByStatutWalletCode(String code);

  



   @Transactional
   @Modifying
   @Query("delete from StatutWalletEntity u where u.statutWalletId in ?1")
   void deleteStatutWalletByIds(List<Long> ids);
}