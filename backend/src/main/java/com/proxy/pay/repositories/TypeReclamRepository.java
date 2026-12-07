package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.TypeReclamEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface TypeReclamRepository extends JpaRepository<TypeReclamEntity,Long> {
   List<TypeReclamEntity> findByTypeReclamCode(String Code);

   Optional<TypeReclamEntity> findById(Long id);




   @Transactional
   @Modifying
   @Query("delete from TypeReclamEntity u where u.typeReclamId in ?1")
   void deleteTypeReclamByIds(List<Long> ids);
}