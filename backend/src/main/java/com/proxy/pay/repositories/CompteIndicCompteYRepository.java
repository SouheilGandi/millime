package com.proxy.pay.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.CompteIndicCompteYEntity;

public interface CompteIndicCompteYRepository extends JpaRepository<CompteIndicCompteYEntity, Long>,
        JpaSpecificationExecutor<CompteIndicCompteYEntity> {

    /**
     * Find first by wallet and indic compte code
     */
    CompteIndicCompteYEntity findFirstByWalletAndIndicCompte_IndicCompteCode(WalletEntity wallet, String indicCompteCode);

    /**
     * Find indicator entry by wallet and indicator
     */
    Optional<CompteIndicCompteYEntity> findByWalletAndIndicCompte(WalletEntity wallet, IndicCompteEntity indicCompte);

    /**
     * Find all indicators for a wallet
     */
    List<CompteIndicCompteYEntity> findByWallet(WalletEntity wallet);

    /**
     * Find all entries for a specific indicator
     */
    List<CompteIndicCompteYEntity> findByIndicCompte(IndicCompteEntity indicCompte);

    /**
     * Delete multiple by IDs
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM CompteIndicCompteYEntity u WHERE u.compteIndicCompteYId IN :ids")
    void deleteCompteIndicCompteYByIds(@Param("ids") List<Long> ids);

    /**
     * Find by wallet and master indicator
     */
    List<CompteIndicCompteYEntity> findByWalletAndIndicCompte_MasterIndicator(WalletEntity wallet, IndicCompteEntity masterIndicator);

    /**
     * Find by wallet and master indicator code
     */
    CompteIndicCompteYEntity findByWalletAndIndicCompte_MasterIndicator_IndicCompteCode(WalletEntity wallet, String masterIndicatorCode);

    /**
     * NEW: Find by wallet phone number
     */
    @Query("SELECT c FROM CompteIndicCompteYEntity c WHERE c.wallet.walletNoTelGestion = :phoneNumber ORDER BY c.compteIndicCompteDate DESC")
    List<CompteIndicCompteYEntity> findByWalletPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * NEW: Get count by phone number
     */
    @Query("SELECT COUNT(c) FROM CompteIndicCompteYEntity c WHERE c.wallet.walletNoTelGestion = :phoneNumber")
    Long countByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * NEW: Get total value by phone number
     */
    @Query("SELECT COALESCE(SUM(c.compteIndicCompteValeur), 0) FROM CompteIndicCompteYEntity c WHERE c.wallet.walletNoTelGestion = :phoneNumber")
    BigDecimal sumValeurByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * NEW: Find by phone number with date range
     */
    @Query("SELECT c FROM CompteIndicCompteYEntity c WHERE c.wallet.walletNoTelGestion = :phoneNumber " +
            "AND c.compteIndicCompteDate BETWEEN :startDate AND :endDate ORDER BY c.compteIndicCompteDate DESC")
    List<CompteIndicCompteYEntity> findByPhoneNumberAndDateRange(
            @Param("phoneNumber") String phoneNumber,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * NEW: Find by wallet ID
     */
    @Query("SELECT c FROM CompteIndicCompteYEntity c WHERE c.wallet.walletId = :walletId ORDER BY c.compteIndicCompteDate DESC")
    List<CompteIndicCompteYEntity> findByWalletId(@Param("walletId") Long walletId);

    /**
     * NEW: Get by indicator code for a phone number
     */
    @Query("SELECT c FROM CompteIndicCompteYEntity c WHERE c.wallet.walletNoTelGestion = :phoneNumber " +
            "AND c.indicCompte.indicCompteCode = :indicCompteCode ORDER BY c.compteIndicCompteDate DESC")
    List<CompteIndicCompteYEntity> findByPhoneNumberAndIndicCompteCode(
            @Param("phoneNumber") String phoneNumber,
            @Param("indicCompteCode") String indicCompteCode);
}