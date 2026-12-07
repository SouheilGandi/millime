package com.proxy.pay.repositories;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.UniteGestionEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.*;





public interface TransactionRepository extends JpaRepository<TransactionEntity,Long> {
// public interface TransactionRepository extends PagingAndSortingRepository <TransactionEntity, Long> {
   /**
    * Find by transaction reference
    */
   Optional<TransactionEntity> findByTransRef(String transRef);

   /**
    * Find by switch transaction reference (D12 = zTransTypeOpRef)
    * This is the PRIMARY matching field for clearing
    */
   List<TransactionEntity> findByTransTypeOpRef(String transTypeOpRef);

   /**
    * Find by switch reference AND amount (for matching)
    */
   @Query("SELECT t FROM TransactionEntity t WHERE t.transTypeOpRef = :switchRef " +
           "AND ABS(t.transMontNominal - :amount) < 1")
   List<TransactionEntity> findByTransTypeOpRefAndAmount(
           @Param("switchRef") String switchRef,
           @Param("amount") BigDecimal amount);

   /**
    * Find by switch reference AND transaction date
    */
   @Query("SELECT t FROM TransactionEntity t WHERE t.transTypeOpRef = :switchRef " +
           "AND t.transSwitchPaiTransDate = :transDate")
   List<TransactionEntity> findByTransTypeOpRefAndDate(
           @Param("switchRef") String switchRef,
           @Param("transDate") LocalDate transDate);

   /**
    * Find by issuer mobile number (DO client mobile)
    */
   List<TransactionEntity> findByTransDoClientTelMobileno(String mobileNo);

   /**
    * Find by receiver mobile number (BEN client mobile)
    */
   List<TransactionEntity> findByTransBenClientTelMobileNo(String mobileNo);
   List<TransactionEntity> findByTransSwitchPaiTransNo(String transNo);
   List<TransactionEntity> findByTransRefStartingWith(String prefix);
   /**
    * Find by transaction type code
    */

   /**
    * Find uncleared transactions waiting for clearing
    */
   @Query("SELECT t FROM TransactionEntity t WHERE t.transClearingDate IS NULL " +
           "AND t.transSwitchPaiTransDate >= :fromDate")
   List<TransactionEntity> findUncleared(@Param("fromDate") LocalDate fromDate);

   /**
    * Find by clearing file name
    */
   List<TransactionEntity> findByTransClearingFileName(String fileName);

   /**
    * Complex exact match query for clearing reconciliation
    */
   @Query("SELECT t FROM TransactionEntity t WHERE " +
           "t.transTypeOpRef = :switchRef " +
           "AND ABS(t.transMontNominal - :amount) < 0.01 " +
           "AND t.typeOpSwitchPaiSmtApiCode = :typeCode " +
           "AND t.transSwitchPaiTransDate = :transDate")
   Optional<TransactionEntity> findExactMatch(
           @Param("switchRef") String switchRef,
           @Param("amount") BigDecimal amount,
           @Param("typeCode") String typeCode,
           @Param("transDate") LocalDate transDate);

   /**
    * Relaxed match query (switch ref + amount + type only)
    */
   @Query("SELECT t FROM TransactionEntity t WHERE " +
           "t.transTypeOpRef = :switchRef " +
           "AND ABS(t.transMontNominal - :amount) < 0.10 " +
           "AND t.typeOpSwitchPaiSmtApiCode = :typeCode")
   List<TransactionEntity> findRelaxedMatch(
           @Param("switchRef") String switchRef,
           @Param("amount") BigDecimal amount,
           @Param("typeCode") String typeCode);

   /**
    * Find transactions by institution codes (for clearing filter)
    */
   @Query("SELECT t FROM TransactionEntity t WHERE " +
           "t.insFinProviderCodeNum = :institutionCode " +
           "OR t.insFinReceiverCodeNum = :institutionCode")
   List<TransactionEntity> findByInstitutionCode(@Param("institutionCode") String institutionCode);

   /**
    * Find transactions by processing date range
    */
   @Query("SELECT t FROM TransactionEntity t WHERE " +
           "t.transSwitchPaiTransDate BETWEEN :startDate AND :endDate " +
           "AND t.switchPaiCode = :switchCode")
   List<TransactionEntity> findBySwitchAndDateRange(
           @Param("switchCode") String switchCode,
           @Param("startDate") LocalDate startDate,
           @Param("endDate") LocalDate endDate);

   /**
    * Count uncleared transactions
    */
   @Query("SELECT COUNT(t) FROM TransactionEntity t WHERE t.transClearingDate IS NULL")
   Long countUncleared();

   /**
    * Find by provider institution and date (for daily clearing)
    */
   @Query("SELECT t FROM TransactionEntity t WHERE " +
           "t.insFinProviderCodeNum = :institutionCode " +
           "AND t.transSwitchPaiTransDate = :transDate " +
           "AND t.transClearingDate IS NULL")
   List<TransactionEntity> findUnclearedByInstitutionAndDate(
           @Param("institutionCode") String institutionCode,
           @Param("transDate") LocalDate transDate);


   TransactionEntity findFirstByTransRef(String Code);
   List <TransactionEntity> findByUniteGestionProvider(UniteGestionEntity uniteProvider);

   List <TransactionEntity> findByAgentPaiProvider(AgentEntity agentPaiProvider);

   List <TransactionEntity> findByTransDoClientTelMobilenoOrTransBenClientTelMobileNo ( String ben, String don  );

   List <TransactionEntity> findByTransDoClientTelMobilenoOrTransBenClientTelMobileNoOrderByTransDateAsc ( String ben, String don  );

}