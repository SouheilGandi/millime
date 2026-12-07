package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.MotifCloCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface MotifCloCompteRepository extends JpaRepository<MotifCloCompteEntity,Long> {

   List<MotifCloCompteEntity> findByMotifCloCompteCode(String code);
  



   @Transactional
   @Modifying
   @Query("delete from MotifCloCompteEntity u where u.motifCloCompteId in ?1")
   void deleteMotifCloCompteByIds(List<Long> ids);
}