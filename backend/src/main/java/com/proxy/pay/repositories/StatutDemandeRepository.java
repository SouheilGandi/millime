package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.StatutDemandeEntity;


import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface StatutDemandeRepository extends JpaRepository<StatutDemandeEntity,Long> {

   List<StatutDemandeEntity> findByStatutDemandeCode(String code);

   StatutDemandeEntity findFirstByStatutDemandeCode(String code);
  



   @Transactional
   @Modifying
   @Query("delete from StatutDemandeEntity u where u.statutDemandeId in ?1")
   void deleteStatutDemandeByIds(List<Long> ids);
}