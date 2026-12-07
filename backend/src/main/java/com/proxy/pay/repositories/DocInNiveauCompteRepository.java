package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.DocInNiveauCompteEntity;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DocInNiveauCompteRepository extends JpaRepository<DocInNiveauCompteEntity,Long> {

   //@Query("SELECT u FROM User u WHERE u.status = ?1 and u.name = ?2")


   @Query("select d from DocInNiveauCompteEntity d where d.docIn.docInCode=?1 and d.niveauCompte.niveauCompteCode=?2")
   DocInNiveauCompteEntity findByDocInCodeAndNiveauCompte(String docInCode, String niveauCompteCode);

   @Query("select d from DocInNiveauCompteEntity d where d.operation.operationCode=?1 and d.docIn.docInCode=?2 and d.niveauCompte.niveauCompteCode=?3")
   DocInNiveauCompteEntity findByDocInCodeAndNiveauCompte(String opCode,String docInCode, String niveauCompteCode);


   @Transactional
   @Modifying
   @Query("delete from DocInNiveauCompteEntity u where u.docInNiveauCompteId in ?1")
   void deleteDocInNiveauCompteByIds(List<Long> ids);
}


