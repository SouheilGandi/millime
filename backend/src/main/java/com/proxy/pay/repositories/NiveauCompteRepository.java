package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.NiveauCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface NiveauCompteRepository extends JpaRepository<NiveauCompteEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<NiveauCompteEntity> findByNiveauCompteCode(String code);

   NiveauCompteEntity findFirstByNiveauCompteCode(String Code);  

  



   @Transactional
   @Modifying
   @Query("delete from NiveauCompteEntity u where u.niveauCompteId in ?1")
   void deleteNiveauCompteByIds(List<Long> ids);
}