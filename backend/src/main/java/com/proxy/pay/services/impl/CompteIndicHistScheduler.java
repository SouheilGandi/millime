package com.proxy.pay.services.impl;


import com.proxy.pay.entities.CompteCantonEntity;
import com.proxy.pay.entities.CompteIndicCompteYEntity;
import com.proxy.pay.entities.CompteIndicHistEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.repositories.CompteCantonRepository;
import com.proxy.pay.repositories.CompteIndicCompteYRepository;
import com.proxy.pay.repositories.CompteIndicHistRepository;
import com.proxy.pay.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompteIndicHistScheduler {

    private final CompteIndicCompteYRepository compteIndicCompteYRepository;
    private final CompteIndicHistRepository compteIndicHistRepository;
    private final WalletRepository walletRepository;
    private final CompteCantonRepository compteCantonRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String STATIC_RIB = "00000000000000000000";

    /**
     * Scheduled task that runs every day at 00:00:00
     * 1. Updates yCompteIndicCompteDate to today's date at 00:00
     * 2. Creates historical records for yesterday's data
     * 3. Resets all indicators to 0 EXCEPT SOLDE_CLI
     * 4. Validates count consistency between tables
     */
    @Scheduled(cron = "0 41 21 ? * SAT")
    @Transactional
    public void processDailyHistoricalData() {
        log.info("Starting daily historical data processing at {}", LocalDateTime.now());

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        String todayString = today.format(DateTimeFormatter.BASIC_ISO_DATE);
        String yesterdayString = yesterday.format(DateTimeFormatter.BASIC_ISO_DATE);

        log.info("Processing data for: Today={}, Yesterday={}", todayString, yesterdayString);

        // Get all current data
        List<CompteIndicCompteYEntity> allCurrentData = compteIndicCompteYRepository.findAll();
        long initialCount = allCurrentData.size();
        log.info("Found {} records to process", initialCount);

        int historicalCount = 0;
        int resetCount = 0;

        for (CompteIndicCompteYEntity current : allCurrentData) {
            try {
                // Step 1: Update the date field to today's date (00:00)
                current.setCompteIndicCompteDate(today);
                current.setSysDate(today);

                // Step 2: Get required data for historical record
                String rib = current.getCompteRib();
                String indicCode = current.getIndicCompteCode();
                String deviseCode = current.getDeviseCodeNum();
                BigDecimal valeur = current.getCompteIndicCompteValeur();

                // Validate required fields
                if (rib == null || indicCode == null || valeur == null) {
                    log.warn("Skipping record {} - Missing required fields", current.getCompteIndicCompteYId());
                    continue;
                }

                // Step 3: Check if historical record already exists for yesterday
                boolean alreadyExists = compteIndicHistRepository
                        .existsByCompteIndicHistDateAndCompteRibAndIndicCompteCode(
                                yesterdayString, rib, indicCode);

                if (alreadyExists) {
                    log.debug("Historical record already exists for {}/{}/{}", yesterdayString, rib, indicCode);
                    continue;
                }

                // Step 4: Create historical record for yesterday's data
                CompteIndicHistEntity historique = CompteIndicHistEntity.builder()
                        .compteIndicUtil(current)
                        .compteIndicHistDate(yesterdayString)
                        .compteRib(rib)
                        .indicCompteCode(indicCode)
                        .compteIndicHistMont(valeur)  // ✅ Save the ACTUAL current value
                        .deviseCodeNum(deviseCode)
                        .sysDateTime(LocalDateTime.now())
                        .build();

                compteIndicHistRepository.save(historique);
                historicalCount++;
                log.debug("Saved historical record: {}/{} = {}", rib, indicCode, valeur);

                // Step 5: NOW reset in CompteIndicCompteY (except SOLDE_CLI)
                if (!"SOLDE_CLI".equalsIgnoreCase(indicCode)) {
                    current.setCompteIndicCompteValeur(BigDecimal.ZERO);
                    resetCount++;
                    log.debug("Reset indicator {} for RIB {} to 0", indicCode, rib);
                } else {
                    log.debug("Kept SOLDE_CLI for RIB {} at value {}", rib, valeur);
                }

            } catch (Exception e) {
                log.error("Error processing record {}: {}", current.getCompteIndicCompteYId(), e.getMessage(), e);
            }
        }

        // Save all updated current records (with resets applied)
        compteIndicCompteYRepository.saveAll(allCurrentData);

        // Step 6: Validate count consistency
        long actualHistoricalCount = compteIndicHistRepository.countByCompteIndicHistDate(yesterdayString);

        log.info("Count validation - Initial: {}, Historical created: {}, Historical actual: {}",
                initialCount, historicalCount, actualHistoricalCount);

        if (initialCount != actualHistoricalCount) {
            log.warn("COUNT MISMATCH! Expected {} historical records for date {}, but found {}",
                    initialCount, yesterdayString, actualHistoricalCount);
        }

        log.info("Daily processing completed: {} records processed, {} indicators reset (except SOLDE_CLI), {} historical records created",
                allCurrentData.size(), resetCount, historicalCount);
    }
    /**
     * Daily job to create canton record with running balance
     * Runs at 12:29 every day (1 minute after historical data processing)
     */
    @Scheduled(cron = "0 42 21 * * ?") //
    @Transactional
    public void createDailyCantonRecord() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate dayBeforeYesterday = today.minusDays(2);

        String yesterdayStr = yesterday.format(DATE_FORMATTER);
        String dayBeforeYesterdayStr = dayBeforeYesterday.format(DATE_FORMATTER);

        log.info("[CANTON] Starting daily canton record creation at {}", LocalDateTime.now());
        log.info("[CANTON] Creating canton record for date: {}", yesterdayStr);

        // Calculate total SOLDE_CLI for yesterday from historical records
        BigDecimal totalSoldeCli = calculateTotalSoldeCli(yesterdayStr);
        log.info("[CANTON] Total SOLDE_CLI for date {}: {}", yesterdayStr, totalSoldeCli);

        // Get soldeAvant from the day BEFORE yesterday's canton record
        BigDecimal soldeAvant = compteCantonRepository
                .findByCompteCantonRibAndCompteCantonDate(STATIC_RIB, dayBeforeYesterdayStr)
                .map(CompteCantonEntity::getSoldeApres)
                .orElse(BigDecimal.ZERO);

        if (soldeAvant.compareTo(BigDecimal.ZERO) == 0) {
            log.info("[CANTON] No previous canton record found for {}, soldeAvant = 0", dayBeforeYesterdayStr);
        } else {
            log.info("[CANTON] Found previous record for {}, soldeAvres = {}", dayBeforeYesterdayStr, soldeAvant);
        }

        // Extract insFinId from wallet
        Long insFinId = extractInsFinIdFromWallet();

        // Get devise code from historical records (or default to TND)

        // Calculate montant (difference - can be positive or negative)
        BigDecimal montant = totalSoldeCli.subtract(soldeAvant);

        // Create canton record
        CompteCantonEntity cantonRecord = CompteCantonEntity.builder()
                .insFinId(insFinId)
                .compteCantonRib(STATIC_RIB)
                .compteCantonDate(yesterdayStr)
                .soldeAvant(soldeAvant)      // Previous day's soldeApres
                .soldeApres(totalSoldeCli)   // Yesterday's total SOLDE_CLI
                .montant(montant)            // Difference (soldeApres - soldeAvant)
                .deviseCodeNum("788")
                .sysDateTime(LocalDateTime.now())
                .build();

        compteCantonRepository.save(cantonRecord);

        log.info("[CANTON] Record created for {}: SoldeAvant={}, SoldeApres={}, Montant={}",
                yesterdayStr, soldeAvant, totalSoldeCli, montant);
    }

    /**
     * Calculate total SOLDE_CLI for a specific date from historical records
     */
    private BigDecimal calculateTotalSoldeCli(String date) {
        try {
            List<CompteIndicHistEntity> soldeCliRecords = compteIndicHistRepository.findSoldeCliByDate(date);

            BigDecimal total = BigDecimal.ZERO;
            for (CompteIndicHistEntity record : soldeCliRecords) {
                if (record.getCompteIndicHistMont() != null) {
                    total = total.add(record.getCompteIndicHistMont());
                }
            }

            log.debug("[CANTON] Calculated total SOLDE_CLI for date {}: {} (from {} records)",
                    date, total, soldeCliRecords.size());
            return total;

        } catch (Exception e) {
            log.error("[CANTON] Error calculating total SOLDE_CLI for date {}: {}", date, e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    /**
     * Get devise code from historical records
     */


    /**
     * Extract insFinId from wallet_no field
     */
    private Long extractInsFinIdFromWallet() {
        try {
            List<WalletEntity> wallets = walletRepository.findAll();
            if (!wallets.isEmpty()) {
                String walletNo = wallets.get(0).getWalletNo();
                if (walletNo != null && walletNo.length() >= 4) {
                    String insFinIdStr = walletNo.substring(2, 4);
                    return Long.valueOf(insFinIdStr);
                }
            }
            return 0L;
        } catch (Exception e) {
            log.error("[CANTON] Error extracting insFinId from wallet_no: {}", e.getMessage());
            return 0L;
        }
    }

}
