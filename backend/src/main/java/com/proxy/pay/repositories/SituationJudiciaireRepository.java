package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.SituationJudiciaireEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface SituationJudiciaireRepository extends JpaRepository<SituationJudiciaireEntity,Long> {

   List<SituationJudiciaireEntity> findBySituationJudiciaireCode(String code);
  



   @Transactional
   @Modifying
   @Query("delete from SituationJudiciaireEntity u where u.situationJudiciaireId in ?1")
   void deleteSituationJudiciaireByIds(List<Long> ids);
}