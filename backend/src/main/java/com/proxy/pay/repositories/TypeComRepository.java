package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.TypeComEntity;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface TypeComRepository extends JpaRepository<TypeComEntity,Long> {
// public interface TypeComRepository extends PagingAndSortingRepository <TypeComEntity, Long> {
   List<TypeComEntity> findByTypeComCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from TypeComEntity u where u.typeComId in ?1")
   void deleteTypeComByIds(List<Long> ids);
}