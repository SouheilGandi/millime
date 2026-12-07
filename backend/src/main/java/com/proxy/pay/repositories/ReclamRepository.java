package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ReclamEntity;


import org.springframework.data.jpa.repository.*;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.*;





public interface ReclamRepository extends JpaRepository<ReclamEntity,Long> {
  
   List<ReclamEntity> findByWallet_WalletNoTelGestion(String telGestion);


   @Transactional
   @Modifying
   @Query("delete from ReclamEntity u where u.reclamId in ?1")
   void deleteReclamByIds(List<Long> ids);
   @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM ReclamEntity r " +
           "WHERE r.transRef = :transRef AND r.statutReclam.statutReclamCode = :statusCode")
   boolean existsByTransRefAndStatutReclamStatutReclamCode(@Param("transRef") String transRef,
                                                           @Param("statusCode") String statusCode);
}
