package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.StatutTransEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutTransRepository extends JpaRepository<StatutTransEntity,Long> {
// public interface StatutTransRepository extends PagingAndSortingRepository <StatutTransEntity, Long> {
   List<StatutTransEntity> findByStatutTransCode(String Code);
   StatutTransEntity findFirstByStatutTransCode(String Code);




   @Transactional
   @Modifying
   @Query("delete from StatutTransEntity u where u.statutTransId in ?1")
   void deleteStatutTransByIds(List<Long> ids);
}