package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.FacturierCritereEntity;
import com.proxy.pay.entities.PMEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface FacturierCritereRepository extends JpaRepository<FacturierCritereEntity,Long> {


   Optional< FacturierCritereEntity> findFirstByFacturier_FacturierAgregateurCodeAndCritere_critereCode
   (String codeFacturierAgregateur,String critereCode);


// facturierAgregateurCode
// critereCode
   @Transactional
   @Modifying
   @Query("delete from FacturierCritereEntity u where u.facturierCritereId in ?1")
   void deleteFacturierCritereByIds(List<Long> ids);
}