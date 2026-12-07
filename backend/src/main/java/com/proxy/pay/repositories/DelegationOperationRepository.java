package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.DelegationOperationEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.TypeOpEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DelegationOperationRepository extends JpaRepository<DelegationOperationEntity,Long> {
// public interface DelegationOperationRepository extends PagingAndSortingRepository <DelegationOperationEntity, Long> {



   DelegationOperationEntity findFirstByNiveauCompteAndCategorieAgentPaiAndTypeOperation (NiveauCompteEntity niveauCompte,
   CategorieAgentPaiEntity categ,TypeOpEntity typeOperation );

   DelegationOperationEntity findFirstByCategorieAgentPaiAndTypeOperation (  CategorieAgentPaiEntity categ,TypeOpEntity typeOperation );

   

   

   @Transactional
   @Modifying
   @Query("delete from DelegationOperationEntity u where u.delegationOperationId in ?1")
   void deleteDelegationOperationByIds(List<Long> ids);
}