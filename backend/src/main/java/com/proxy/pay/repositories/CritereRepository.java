package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.CritereEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface CritereRepository extends JpaRepository<CritereEntity,Long> {
// public interface CritereRepository extends PagingAndSortingRepository <CritereEntity, Long> {
   List<CritereEntity> findByCritereCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from CritereEntity u where u.critereId in ?1")
   void deleteCritereByIds(List<Long> ids);
}