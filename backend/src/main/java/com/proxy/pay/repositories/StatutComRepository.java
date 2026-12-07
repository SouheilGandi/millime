package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutComEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;




public interface StatutComRepository extends JpaRepository<StatutComEntity,Long> {
// public interface StatutComRepository extends PagingAndSortingRepository <StatutComEntity, Long> {
   List<StatutComEntity> findByStatutComCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from StatutComEntity u where u.statutComId in ?1")
   void deleteStatutComByIds(List<Long> ids);
}