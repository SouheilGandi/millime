package com.proxy.pay.repositories;


import com.proxy.pay.entities.MClearingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MClearingRepository extends JpaRepository<MClearingEntity, Long> {


    /**
     * Find matched records
     */
    List<MClearingEntity> findByMatchedTrue();

    /**
     * Find unmatched records
     */
    List<MClearingEntity> findByMatchedFalse();



    @Query("SELECT m FROM MClearingEntity m WHERE m.xInsFinDestinataireCode = :code")
    List<MClearingEntity> findByXInsFinDestinataireCode(@Param("code") String institutionCode);

    /**
     * Count matched vs unmatched
     */
    @Query("SELECT COUNT(m) FROM MClearingEntity m WHERE m.matched = :matched")
    Long countByMatched(@Param("matched") Boolean matched);

    /**
     * Get total debit for a file
     */
    @Query("SELECT SUM(m.mClearingP06Debit) FROM MClearingEntity m WHERE m.mClearingFileName = :fileName")
    BigDecimal sumDebitByFileName(@Param("fileName") String fileName);

    /**
     * Get total credit for a file
     */
    @Query("SELECT SUM(m.mClearingP07Credit) FROM MClearingEntity m WHERE m.mClearingFileName = :fileName")
    BigDecimal sumCreditByFileName(@Param("fileName") String fileName);

    /**
     * Find records with errors (currency not 788, end marker not X, etc.)
     */
    @Query("SELECT m FROM MClearingEntity m WHERE m.xDeviseCodeNum != '788' OR m.mClearingEnrDetailEndFlag != 'X'")
    List<MClearingEntity> findRecordsWithErrors();

    /**
     * Get unmatched records by processing date
     */
    @Query("SELECT m FROM MClearingEntity m WHERE m.matched = false AND m.mClearingProcessingDate = :processingDate")
    List<MClearingEntity> findUnmatchedByProcessingDate(@Param("processingDate") String processingDate);
    @Query("SELECT m FROM MClearingEntity m WHERE m.mClearingFileName = :fileName")
    List<MClearingEntity> findByMClearingFileName(@Param("fileName") String fileName);

    @Query("SELECT m FROM MClearingEntity m WHERE m.mClearingProcessingDate = :processingDate")
    List<MClearingEntity> findByMClearingProcessingDate(@Param("processingDate") String processingDate);

    @Query("SELECT m FROM MClearingEntity m WHERE m.mClearingTransSwitchRef = :switchRef")
    Optional<MClearingEntity> findByMClearingTransSwitchRef(@Param("switchRef") String switchRef);
}