package com.proxy.pay.repositories;
import java.util.List;

import com.proxy.pay.entities.InsFinEntity;


// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.*;





public interface InsFinRepository extends JpaRepository<InsFinEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<InsFinEntity> findByInsFinCode(String Code);
   InsFinEntity findFirstByInsFinCode(String Code);

  List<InsFinEntity> findByInsFinCodeAlpha(String Code);


   InsFinEntity findFirstByInsFinBoolMillimePayTrue();

   List<InsFinEntity> findByInsFinBoolMillimePayTrue();


    @Query("SELECT COUNT(i) FROM InsFinEntity i WHERE i.typeInsFin.typeInsFinId = :typeInsFinId")
    long countByTypeInsFinId(@Param("typeInsFinId") Long typeInsFinId);



   @Transactional
   @Modifying
   @Query("delete from InsFinEntity u where u.insFinId in ?1")
   void deleteInsFinByIds(List<Long> ids);
}
