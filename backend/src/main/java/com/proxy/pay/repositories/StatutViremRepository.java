package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import com.proxy.pay.entities.StatutViremEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutViremRepository extends JpaRepository<StatutViremEntity,Long> {
// public interface StatutViremRepository extends PagingAndSortingRepository <StatutViremEntity, Long> {
   List<StatutViremEntity> findByStatutViremCode(String Code);


   Optional<StatutViremEntity> findFirstByStatutViremCode(String code);

   @Transactional
   @Modifying
   @Query("delete from StatutViremEntity u where u.statutViremId in ?1")
   void deleteStatutViremByIds(List<Long> ids);
}