package com.proxy.pay.repositories;
import java.util.List;

import com.proxy.pay.entities.FacturierEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface FacturierRepository extends JpaRepository<FacturierEntity,Long> {
// public interface FacturierRepository extends PagingAndSortingRepository <FacturierEntity, Long> {
   List<FacturierEntity> findByFacturierInsFinCode(String Code);
   List<FacturierEntity> findByFacturierAgregateurCode(String Code);
   

   


   @Transactional
   @Modifying
   @Query("delete from FacturierEntity u where u.facturierId in ?1")
   void deleteFacturierByIds(List<Long> ids);
}