package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ProfessionEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ProfessionRepository extends JpaRepository<ProfessionEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<ProfessionEntity> findByProfessionCode(String code);
  



   @Transactional
   @Modifying
   @Query("delete from ProfessionEntity u where u.professionId in ?1")
   void deleteProfessionByIds(List<Long> ids);
}