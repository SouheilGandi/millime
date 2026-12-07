package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ReclamHistEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface ReclamHistRepository extends JpaRepository<ReclamHistEntity,Long> {


   @Transactional
   @Modifying
   @Query("delete from ReclamHistEntity u where u.reclamHistId in ?1")
   void deleteReclamHistByIds(List<Long> ids);
}