package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.OppEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface OppRepository extends JpaRepository<OppEntity,Long> {

   @Transactional
   @Modifying
   @Query("delete from OppEntity u where u.oppId in ?1")
   void deleteOppByIds(List<Long> ids);
}