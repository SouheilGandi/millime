package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.ModeCloCompteEntity;


import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ModeCloCompteRepository extends JpaRepository<ModeCloCompteEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<ModeCloCompteEntity> findByModeCloCompteCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from ModeCloCompteEntity u where u.modeCloCompteId in ?1")
   void deleteModeCloCompteByIds(List<Long> ids);
}