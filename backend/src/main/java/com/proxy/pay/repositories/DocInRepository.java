package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.DocInEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface DocInRepository extends JpaRepository<DocInEntity,Long> {
   List<DocInEntity> findByDocInCode(String Code); 
   DocInEntity findFirstByDocInCode(String Code);  
   

   @Transactional
   @Modifying
   @Query("delete from DocInEntity u where u.docInId in ?1")
   void deleteDocInByIds(List<Long> ids);
}