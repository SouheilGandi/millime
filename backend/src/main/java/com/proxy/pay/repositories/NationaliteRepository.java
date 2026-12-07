package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.NationaliteEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface NationaliteRepository extends JpaRepository<NationaliteEntity,Long> {
// public interface NationaliteRepository extends PagingAndSortingRepository <NationaliteEntity, Long> {
   List<NationaliteEntity> findByNationaliteCodeNum(String CodeNum);
   List<NationaliteEntity> findByNationaliteCodeAlpha(String CodeAlphaNum); 



   @Transactional
   @Modifying
   @Query("delete from NationaliteEntity u where u.nationaliteId in ?1")
   void deleteNationaliteByIds(List<Long> ids);
}