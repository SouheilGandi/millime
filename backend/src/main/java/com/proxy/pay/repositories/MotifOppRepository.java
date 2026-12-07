package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.MotifOppEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface MotifOppRepository extends JpaRepository<MotifOppEntity,Long> {
// public interface MotifOppRepository extends PagingAndSortingRepository <MotifOppEntity, Long> {
   List<MotifOppEntity> findByMotifOppCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from MotifOppEntity u where u.motifOppId in ?1")
   void deleteMotifOppByIds(List<Long> ids);
}