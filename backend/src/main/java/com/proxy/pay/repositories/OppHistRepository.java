package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.OppHistEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface OppHistRepository extends JpaRepository<OppHistEntity,Long> {

   @Transactional
   @Modifying
   @Query("delete from OppHistEntity u where u.oppHistId in ?1")
   void deleteOppHistByIds(List<Long> ids);
}