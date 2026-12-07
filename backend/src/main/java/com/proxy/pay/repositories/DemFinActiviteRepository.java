package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.DemFinActiviteEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;



public interface DemFinActiviteRepository extends JpaRepository<DemFinActiviteEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    // List<DocInYEntity> findByCompteIntitule(@Param("nom") String name);

    // DemFinActiviteEntity findFirstByTituPpTelMobileNo( String tel);
    


    // DemFinActiviteEntity findFirstByTituPpPieceIdentiteNo ( String numPiece);
    // DemFinActiviteEntity findFirstByTituPmPieceIdentiteNo ( String numPiece);



    @Transactional
    @Modifying
    @Query("delete from DemFinActiviteEntity u where u.demFinActiviteId in ?1")
    void deleteDemFinActiviteIds(List<Long> ids);


    DemFinActiviteEntity findFirstByPersonnem(PMEntity personnem);
    DemFinActiviteEntity findFirstByPersonnep(PPEntity personnep);


}