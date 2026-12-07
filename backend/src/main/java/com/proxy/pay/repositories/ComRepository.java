package com.proxy.pay.repositories;

import java.util.List;

import org.springframework.data.repository.query.Param;

import com.proxy.pay.entities.ComEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;

public interface ComRepository extends JpaRepository<ComEntity, Long> {

   ComEntity findFirstByTypeOp_OperationCodeAndTypeWallet_TypeWalletCodeAndTypeCom_TypeComCode(String typeOpCode,
         String TypeWalletCode, String TypeComCode);

   List<ComEntity> findByTypeOp_OperationCodeAndTypeWallet_TypeWalletCode(String typeOpCode, String TypeWalletCode);

   List<ComEntity> findByTypeOp_OperationCodeAndTypeWallet_TypeWalletCodeAndComNatureTrans(String typeOpCode,
         String TypeWalletCode, String comNatureTrans);

   List<ComEntity> findByTypeOp_OperationCodeAndTypeWallet_TypeWalletCodeAndComNatureTransAndComCanal(String typeOpCode,
         String TypeWalletCode, String comNatureTrans, String comCanal);

   @Query(

   "SELECT c FROM ComEntity c WHERE 1=1 "
         + " AND  c.typeOp.operationCode=:typeOpCode"
         + " AND  c.typeWallet.typeWalletCode=:typeWalletCode"
         + " AND  c.comNatureTrans=:comNatureTrans"
         + " AND  c.statutCom=:comNatureTrans"
         + " AND  SUBSTRING(c.comCanal,:position, 1) = '1'")
   List<ComEntity> findCommissions(

         @Param("typeOpCode") String typeOpCode,
         @Param("typeWalletCode") String typeWalletCode,
         @Param("comNatureTrans") String comNatureTrans,
         @Param("position") int comCanal

   );

   @Query("SELECT c FROM ComEntity c WHERE 1=1 "
         + " AND  c.typeOp.operationCode=:typeOpCode"
         + " AND  c.typeWallet.typeWalletCode=:typeWalletCode"
         + " AND  c.comNatureTrans=:comNatureTrans"
         + " AND  c.statutCom.statutComCode=:statutComCode"
         + " AND  SUBSTRING(c.comCanal,:position, 1) = '1'")
   List<ComEntity> findCommissions_statutCom(
         @Param("typeOpCode") String typeOpCode,
         @Param("typeWalletCode") String typeWalletCode,
         @Param("comNatureTrans") String comNatureTrans,
         @Param("position") int comCanal,
         @Param("statutComCode") String statutComCode);

   @Query("SELECT c FROM ComEntity c WHERE 1=1 "
         + " AND  c.typeOp.operationCode=:typeOpCode"
         + " AND  c.typeWallet.typeWalletCode=:typeWalletCode"
       //  + " AND  c.comNatureTrans=:comNatureTrans"
         + " AND  (c.comNatureTrans=:comNatureTrans OR c.comNatureTrans <> :comNatureTrans)"
         + " AND  c.statutCom.statutComCode=:statutComCode"
         + " AND  SUBSTRING(c.comCanal,:position, 1) = '1'"
         + " AND  (c.comEffetDate IS NULL OR c.comEffetDate < CURRENT_DATE) " 
         + " AND  (c.comExpireDate IS NULL OR c.comExpireDate > CURRENT_DATE)"        
         )
   List<ComEntity> findCommissions_statutCom_indaterange(
         @Param("typeOpCode") String typeOpCode,
         @Param("typeWalletCode") String typeWalletCode,
         @Param("comNatureTrans") String comNatureTrans,
         @Param("position") int comCanal,
         @Param("statutComCode") String statutComCode);


	// //@NonNull
	// @Column(name = "xComEffetDate")
	// private LocalDate comEffetDate;

	// @Column(name = "xComExpireDate")
	// private LocalDate comExpireDate;




   @Transactional
   @Modifying
   @Query("delete from ComEntity u where u.comId in ?1")
   void deleteComByIds(List<Long> ids);
}