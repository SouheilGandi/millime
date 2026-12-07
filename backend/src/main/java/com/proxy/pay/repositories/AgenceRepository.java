package com.proxy.pay.repositories;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.AgenceEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.*;





public interface AgenceRepository extends JpaRepository<AgenceEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
List<AgenceEntity> findByAgenceCodeRegulateur(String Code);
   AgenceEntity findFirstByAgenceCodeRegulateur(String Code);

   @Transactional
   @Modifying
   @Query("delete from AgenceEntity u where u.agenceId in ?1")
   void deleteAgenceByIds(List<Long> ids);
}