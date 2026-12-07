package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jayway.jsonpath.Option;
import com.proxy.pay.entities.MessageErreurEntity;

import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;

public interface MessageErreurRepository extends JpaRepository<MessageErreurEntity, Long>{
   // List<MessageErreurEntity> findByMessageErreurCode(String Code);

   List<MessageErreurEntity> findByMessageErreurFamilleAndMessageErreurNoOrdre(String famille,Integer noOrdre);

   Optional<MessageErreurEntity> findFirstByMessageErreurFamilleAndMessageErreurNoOrdreAndMessageErreurLangue(String famille, Integer noOrdre, String lg );

   
    @Transactional
    @Modifying
    @Query("delete from MessageErreurEntity u where u.messageErreurId in ?1")
    void deleteMessageErreurByIds(List<Long> ids);
    
}
