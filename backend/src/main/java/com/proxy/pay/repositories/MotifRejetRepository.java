package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.MotifRejetEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface MotifRejetRepository extends JpaRepository<MotifRejetEntity,Long> {
// public interface MotifRejetRepository extends PagingAndSortingRepository <MotifRejetEntity, Long> {
   List<MotifRejetEntity> findByMotifRejetCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from MotifRejetEntity u where u.motifRejetId in ?1")
   void deleteMotifRejetByIds(List<Long> ids);
}