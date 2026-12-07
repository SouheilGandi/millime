package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutCaisseEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutCaisseRepository extends JpaRepository<StatutCaisseEntity,Long> {
// public interface StatutCaisseRepository extends PagingAndSortingRepository <StatutCaisseEntity, Long> {
   List<StatutCaisseEntity> findByStatutCaisseCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from StatutCaisseEntity u where u.statutCaisseId in ?1")
   void deleteStatutCaisseByIds(List<Long> ids);
}