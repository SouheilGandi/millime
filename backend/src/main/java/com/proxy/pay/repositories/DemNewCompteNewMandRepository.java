package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.DemNewCompteEntity;




public interface DemNewCompteNewMandRepository extends JpaRepository<DemNewCompteEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    // List<DocInYEntity> findByCompteIntitule(@Param("nom") String name);

    DemNewCompteEntity findFirstByTituPpTelMobileNo( String tel);
    


    DemNewCompteEntity findFirstByTituPpPieceIdentiteNo ( String numPiece);
    DemNewCompteEntity findFirstByTituPmPieceIdentiteNo ( String numPiece);



    @Transactional
    @Modifying
    @Query("delete from DemNewCompteEntity u where u.demOuvCompteMandId in ?1")
    void deleteDemNewCompteNewMandIds(List<Long> ids);
}