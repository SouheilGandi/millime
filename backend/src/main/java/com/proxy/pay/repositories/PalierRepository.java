package com.proxy.pay.repositories;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.PalierEntity;

import org.apache.commons.beanutils.converters.FloatArrayConverter;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface PalierRepository extends JpaRepository<PalierEntity,Long> {

   
    List <PalierEntity> findByCom (ComEntity com );  

    PalierEntity findFirstByComAndComPalierBorneInfLessThanAndComPalierBorneSupGreaterThan(ComEntity com,BigDecimal montant1,BigDecimal montant2  );  

    PalierEntity findFirstByComPalierBorneInfLessThan(float montant1  ); 
    
    List <PalierEntity> findByComOrderByComPalierNo (ComEntity com );  


    //find AllBy StartDate LessThan Equal And EndDate Greater Than Equal


   @Transactional
   @Modifying
   @Query("delete from PalierEntity u where u.comPalierId in ?1")
   void deletePalierByIds(List<Long> ids);
}