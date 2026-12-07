package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.CategorieAgentPaiEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface CategorieAgentPaiRepository extends JpaRepository<CategorieAgentPaiEntity,Long> {
// public interface CategorieAgentPaiRepository extends PagingAndSortingRepository <CategorieAgentPaiEntity, Long> {
   List<CategorieAgentPaiEntity> findByCategorieAgentPaiCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from CategorieAgentPaiEntity u where u.categorieAgentPaiId in ?1")
   void deleteCategorieAgentPaiByIds(List<Long> ids);
}