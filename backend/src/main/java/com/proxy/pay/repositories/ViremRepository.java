package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ViremEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;
import java.time.LocalDate;






public interface ViremRepository extends JpaRepository<ViremEntity,Long> {
// public interface ViremRepository extends PagingAndSortingRepository <ViremEntity, Long> {
//   List<ViremEntity> findByViremCode(String Code);

   List<ViremEntity> findByViremCreationDate(LocalDate viremCreationDate);
   List<ViremEntity> findByViremEcheance(LocalDate viremEcheance);

   Optional<ViremEntity> findByViremNo(String viremNo);




   @Transactional
   @Modifying
   @Query("delete from ViremEntity u where u.viremId in ?1")
   void deleteViremByIds(List<Long> ids);
}