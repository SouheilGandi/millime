package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.ModeOuvCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ModeOuvCompteRepository extends JpaRepository<ModeOuvCompteEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<ModeOuvCompteEntity> findByModeOuvCompteCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from ModeOuvCompteEntity u where u.modeOuvCompteId in ?1")
   void deleteModeOuvCompteByIds(List<Long> ids);
}