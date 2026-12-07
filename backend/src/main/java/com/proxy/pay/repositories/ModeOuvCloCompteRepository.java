package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ModeOuvCloCompteRepository extends JpaRepository<ModeOuvCloCompteEntity,Long> {


   List<ModeOuvCloCompteEntity> findByModeOuvCompte_ModeOuvCompteCode (String modeOuvCompteCode );


   ModeOuvCloCompteEntity findFirstByNiveauCompteAndModeOuvCompteAndModeCloCompte (NiveauCompteEntity niv,
   ModeOuvCompteEntity modeOuv, ModeCloCompteEntity modeClo );



   @Transactional
   @Modifying
   @Query("delete from ModeOuvCloCompteEntity u where u.modeOuvCloCompteId in ?1")
   void deleteModeOuvCloCompteByIds(List<Long> ids);

   //return all 

    //return distinct 
    //List<ModeOuvCloCompteEntity> findDistinctByModeOuvCompte_ModeOuvCompteCode (String modeOuvCompteCode );

   @Query("SELECT DISTINCT mode.niveauCompte  FROM ModeOuvCloCompteEntity mode WHERE mode.modeOuvCompte.modeOuvCompteCode=?1")
   List<NiveauCompteEntity> findNiveauByModeOuverture(String modeOuvCompteCode);
   
   

}
   

  
