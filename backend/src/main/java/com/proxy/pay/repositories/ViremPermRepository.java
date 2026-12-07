package com.proxy.pay.repositories;

import java.util.List;

import com.proxy.pay.entities.ViremPermEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;

public interface ViremPermRepository extends JpaRepository<ViremPermEntity, Long> {
   // public interface ViremRepository extends PagingAndSortingRepository
   // <ViremEntity, Long> {
   // List<ViremEntity> findByViremCode(String Code);

   @Query("SELECT e.viremPermNo FROM ViremPermEntity e ORDER BY e.viremPermNo DESC")
   List<String> findSortedAlphaNumericNumbers();

   @Transactional
   @Modifying
   @Query("delete from ViremPermEntity u where u.viremPermId in ?1")
   void deleteViremPermByIds(List<Long> ids);
}