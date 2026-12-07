package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.TypeWalletEntity;


import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface TypeWalletRepository extends JpaRepository<TypeWalletEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<TypeWalletEntity> findByTypeWalletCode(String code);
  
   TypeWalletEntity findFirstByTypeWalletCode(String code);



   @Transactional
   @Modifying
   @Query("delete from TypeWalletEntity u where u.typeWalletId in ?1")
   void deleteTypeWalletByIds(List<Long> ids);




}