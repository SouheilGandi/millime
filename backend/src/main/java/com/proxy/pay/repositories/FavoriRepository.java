package com.proxy.pay.repositories;
import java.util.List;

import com.proxy.pay.entities.FavoriEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;




public interface FavoriRepository extends JpaRepository<FavoriEntity,Long> {
   List<FavoriEntity> findByFavoriNom(String nom);


   List<FavoriEntity> findByFacturierCritere_Facturier_FacturierAgregateurCodeAndCompte_CompteRib (String facturierAgregateurCode,String rib);




   @Transactional
   @Modifying
   @Query("delete from FavoriEntity u where u.favoriNom in ?1")
   void deleteFavoriByIds(List<Long> ids);
}