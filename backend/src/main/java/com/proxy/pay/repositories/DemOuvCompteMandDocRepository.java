package com.proxy.pay.repositories;

import com.proxy.pay.entities.DemOuvCompteMandDocEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DemOuvCompteMandDocRepository extends JpaRepository<DemOuvCompteMandDocEntity,Long> {





    DemOuvCompteMandDocEntity findFirstByDocInTituPpPieceIdentiteNo(String numPiece);
    DemOuvCompteMandDocEntity findFirstByDocInTituPmPieceIdentiteNo(String numPiece);
    DemOuvCompteMandDocEntity findFirstByDocInMandPpPieceIdentiteNo(String numPiece);

    // docInTituPpPieceIdentiteCode;
    // docInTituPpPieceIdentiteNo;
   
    // docInTituPmPieceIdentiteCode;
    // docInTituPmPieceIdentiteNo;

    // docInMandPpPieceIdentiteCode;        
    // docInMandPpPieceIdentiteNo;

}
