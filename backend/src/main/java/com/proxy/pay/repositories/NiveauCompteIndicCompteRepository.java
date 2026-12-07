package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import com.proxy.pay.entities.IndicCompteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;

public interface NiveauCompteIndicCompteRepository  extends JpaRepository<NiveauCompteIndicCompteEntity,Long>{
    

   @Transactional
   @Modifying
   @Query("delete from NiveauCompteIndicCompteEntity u where u.niveauCompteIndicCompteId in ?1")
   void deleteNiveauCompteIndicCompteByIds(List<Long> ids);
   
   List<NiveauCompteIndicCompteEntity> findByNiveauCompte (NiveauCompteEntity niveauCompte);
   /**
    * Find the configuration for a specific niveau and indicator
    * This is the key method to get limits from x_niveau_indic_auto table
    */
   Optional<NiveauCompteIndicCompteEntity> findByNiveauCompteAndIndicCompte(
           NiveauCompteEntity niveauCompte,
           IndicCompteEntity indicCompte
   );

   /**
    * Find all indicator configurations for a niveau
    */

   /**
    * Find all niveau configurations for an indicator
    */
   List<NiveauCompteIndicCompteEntity> findByIndicCompte(IndicCompteEntity indicCompte);

   NiveauCompteIndicCompteEntity findFirstByNiveauCompteAndIndicCompte_IndicCompteCode (NiveauCompteEntity niveauCompte,
   String  indicCompteCode);

}
