package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.PieceIdentiteEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface PieceIdentiteRepository extends JpaRepository<PieceIdentiteEntity,Long> {
   
   List<PieceIdentiteEntity> findByPieceIdentiteCode(String Code); 
   PieceIdentiteEntity findFirstByPieceIdentiteCode (String Code); 

   

   @Transactional
   @Modifying
   @Query("delete from PieceIdentiteEntity u where u.pieceIdentiteId in ?1")
   void deletePieceIdentiteByIds(List<Long> ids);
}