package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.FormeJuridiqueEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface FormeJuridiqueRepository extends JpaRepository<FormeJuridiqueEntity,Long> {
// public interface FormeJuridiqueRepository extends PagingAndSortingRepository <FormeJuridiqueEntity, Long> {
   List<FormeJuridiqueEntity> findByFormeJuridiqueCode(String CodeAlphaNum); 



   @Transactional
   @Modifying
   @Query("delete from FormeJuridiqueEntity u where u.formeJuridiqueId in ?1")
   void deleteFormeJuridiqueByIds(List<Long> ids);
}