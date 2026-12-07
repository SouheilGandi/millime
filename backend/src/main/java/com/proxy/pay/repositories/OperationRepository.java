package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.TypeOpEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface OperationRepository extends JpaRepository<TypeOpEntity,Long> {
   List<TypeOpEntity> findByOperationCode(String Code); 

   TypeOpEntity findFirstByOperationCode(String Code); 


   
   

   @Transactional
   @Modifying
   @Query("delete from TypeOpEntity u where u.operationId in ?1")
   void deleteOperationByIds(List<Long> ids);
}