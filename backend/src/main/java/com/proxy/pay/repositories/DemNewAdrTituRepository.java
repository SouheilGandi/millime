package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.DemNewAdrTituEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DemNewAdrTituRepository extends JpaRepository<DemNewAdrTituEntity,Long> {
// public interface DemNewAdrTituRepository extends PagingAndSortingRepository <DemNewAdrTituEntity, Long> {
 //  List<DemNewAdrTituEntity> findByDemNewAdrTituCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from DemNewAdrTituEntity u where u.demNewAdrTituId in ?1")
   void deleteDemNewAdrTituByIds(List<Long> ids);
}