package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;





public interface DocInYRepository extends JpaRepository<DocInYEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    // List<DocInYEntity> findByCompteIntitule(@Param("nom") String name);


    DocInYEntity findFirstByPersonnepTituAndPersonnemTituAndPersonnepMandAndDocinAndComptey
    (PPEntity ppTitu, PMEntity pmTitu,PPEntity ppMand, DocInEntity  docinx,CompteEntity cp);

    DocInYEntity findFirstByPersonnepMandAndDocin(PPEntity pp, DocInEntity  docinx);
    DocInYEntity findFirstByPersonnepTituAndDocin(PPEntity pp, DocInEntity  docinx);
    DocInYEntity findFirstByPersonnemTitu(PMEntity pm);

    DocInYEntity findFirstByCompteyAndPersonnepMandNot(CompteEntity cp,PPEntity pp);
    DocInYEntity findFirstByCompteyAndPersonnepTituNot(CompteEntity cp,PPEntity pp);
    DocInYEntity findFirstByCompteyAndPersonnemTituNot(CompteEntity cp,PMEntity pp);

    List<DocInYEntity> findByComptey(CompteEntity cp);
    Optional <List<DocInYEntity>> findAllByCompteyAndComptey_StatutCompte_StatutCompteCodeNot(CompteEntity cp,String
    StatutCompteCode);

    List<DocInYEntity> findByPersonnepMand(PPEntity pp);
    List<DocInYEntity> findByPersonnepTitu(PPEntity pp);
    List<DocInYEntity> findByPersonnemTitu(PMEntity pm);

//ppmand
    DocInYEntity findFirstByPersonnepMandAndComptey_StatutCompte_StatutCompteCodeNot(PPEntity ppMand,String
    StatutCompteCode );
 
    DocInYEntity findFirstByPersonnepMandAndComptey_StatutCompte_StatutCompteCode(PPEntity ppMand,String
    StatutCompteCode );  

    Optional <List< DocInYEntity>> findByPersonnepMandAndComptey_StatutCompte_StatutCompteCodeNot(PPEntity ppMand,String
    StatutCompteCode );

/// pptitu   
    DocInYEntity findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(PPEntity ppTitu,String
    StatutCompteCode );
 
    DocInYEntity findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCode(PPEntity ppTitu,String
    StatutCompteCode );
//pmtitu
    DocInYEntity findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(PMEntity pmTitu,String
    StatutCompteCode );
 
    DocInYEntity findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCode(PMEntity pmTitu,String
    StatutCompteCode );



    @Transactional
    @Modifying
    @Query("delete from DocInYEntity u where u.docInId in ?1")
    void deleteDocInYByIds(List<Long> ids);

    Optional <List< DocInYEntity>> findAllByComptey_CompteRib(String rib);
}