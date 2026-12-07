package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.BlackListEntity;


import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface BlackListRepository extends JpaRepository<BlackListEntity,Long> {



   List<BlackListEntity> findByBlackListPieceIdentiteNo  (String num);
   BlackListEntity findFirstByPieceIdentite_PieceIdentiteCodeAndBlackListPieceIdentiteNo  (String code,String num);


   List<BlackListEntity> findByPieceIdentite_PieceIdentiteCodeAndBlackListPieceIdentiteNo(String pieceIdentiteCode, String blackListPieceIdentiteNo);



   @Transactional
   @Modifying
   @Query("delete from BlackListEntity u where u.blackListId in ?1")
   void deleteBlackListByIds(List<Long> ids);
}