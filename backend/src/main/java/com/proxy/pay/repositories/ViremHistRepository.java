package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ViremHistEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ViremHistRepository extends JpaRepository<ViremHistEntity,Long> {
// public interface ViremRepository extends PagingAndSortingRepository <ViremEntity, Long> {
//   List<ViremEntity> findByViremCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from ViremHistEntity u where u.viremHistId in ?1")
   void deleteViremByIds(List<Long> ids);
}