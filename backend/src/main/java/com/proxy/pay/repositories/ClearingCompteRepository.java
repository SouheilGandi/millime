package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ClearingCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ClearingCompteRepository extends JpaRepository<ClearingCompteEntity,Long> {
   List<ClearingCompteEntity> findByClearingCompteNo(String Code);

   Optional <ClearingCompteEntity> findFirstByClearingCompteNo(String Code);
   ClearingCompteEntity findByClearingCompteNoAndClearingCompteBoolInOut(String clearingNo, String direction);


   @Transactional
   @Modifying
   @Query("delete from ClearingCompteEntity u where u.clearingCompteId in ?1")
   void deleteClearingCompteByIds(List<Long> ids);
}