package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ActiviteEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ActiviteRepository extends JpaRepository<ActiviteEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<ActiviteEntity> findByActiviteCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from ActiviteEntity u where u.activiteId in ?1")
   void deleteActiviteByIds(List<Long> ids);
}