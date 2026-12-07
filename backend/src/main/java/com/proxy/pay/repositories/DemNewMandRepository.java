package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.DemNewMandEntity;




public interface DemNewMandRepository extends JpaRepository<DemNewMandEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    // List<DocInYEntity> findByCompteIntitule(@Param("nom") String name);

    // DemNewMandEntity findFirstByTituPpTelMobileNo( String tel);
    
    // DemNewMandEntity findFirstByTituPpPieceIdentiteNo ( String numPiece);
    // DemNewMandEntity findFirstByTituPmPieceIdentiteNo ( String numPiece);


    DemNewMandEntity findFirstByCompte_CompteRib(String rib);



    // @Transactional
    // @Modifying
    // @Query("delete from DemNewMandEntity u where u.demOuvCompteMandId in ?1")
    // void deleteDemNewMandIds(List<Long> ids);
}