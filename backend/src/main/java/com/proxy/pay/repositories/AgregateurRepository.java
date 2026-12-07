package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.AgregateurEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface AgregateurRepository extends JpaRepository<AgregateurEntity,Long> {

   List<AgregateurEntity> findByAgregateurCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from AgregateurEntity u where u.agregateurId in ?1")
   void deleteAgregateurByIds(List<Long> ids);
}