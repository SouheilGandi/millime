package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.TypeInsFinEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface TypeInsFinRepository extends JpaRepository<TypeInsFinEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<TypeInsFinEntity> findByTypeInsFinCode(String Code);

   
   @Transactional
   @Modifying
   @Query("delete from TypeInsFinEntity u where u.typeInsFinId in ?1")
   void deleteTypeInsFinByIds(List<Long> ids);
}