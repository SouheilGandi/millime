package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.TypeOpSwitchEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;


public interface TypeOpSwitchRepository extends JpaRepository<TypeOpSwitchEntity,Long> {
// public interface TypeOpSwitchRepository extends PagingAndSortingRepository <TypeOpSwitchEntity, Long> {
  // List<TypeOpSwitchEntity> findByTypeOpSwitchCode(String Code);
  List <TypeOpSwitchEntity> findByTypeOpSwitchPaiClearingCode(String code);
    List <TypeOpSwitchEntity> findByTypeOpSwitchPaiCode(String code);



    @Transactional
   @Modifying
   @Query("delete from TypeOpSwitchEntity u where u.typeOpSwitchId in ?1")
   void deleteTypeOpSwitchByIds(List<Long> ids);
}