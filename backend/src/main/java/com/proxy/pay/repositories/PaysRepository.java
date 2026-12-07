package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.PaysEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface PaysRepository extends JpaRepository<PaysEntity,Long> {
// public interface PaysRepository extends PagingAndSortingRepository <PaysEntity, Long> {
   List<PaysEntity> findByPaysCode2(String Code);
   List<PaysEntity> findByPaysCode3(String Code);

   //Optional<PaysEntity> findById(Long id);



   @Transactional
   @Modifying
   @Query("delete from PaysEntity u where u.paysId in ?1")
   void deletePaysByIds(List<Long> ids);
}