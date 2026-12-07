package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.NationalitePaysEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface NationalitePaysRepository extends JpaRepository<NationalitePaysEntity,Long> {



   @Transactional
   @Modifying
   @Query("delete from NationalitePaysEntity u where u.nationalitePaysId in ?1")
   void deleteNationalitePaysByIds(List<Long> ids);
}