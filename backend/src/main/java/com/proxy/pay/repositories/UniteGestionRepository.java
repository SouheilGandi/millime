package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.UniteGestionEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface UniteGestionRepository extends JpaRepository<UniteGestionEntity,Long> {

   List<UniteGestionEntity> findByUniteGestionCode(String code);

   UniteGestionEntity findFirstByUniteGestionCode(String code);

  



   @Transactional
   @Modifying
   @Query("delete from UniteGestionEntity u where u.uniteGestionId in ?1")
   void deleteUniteGestionByIds(List<Long> ids);
}