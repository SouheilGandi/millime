package com.proxy.pay.services;


import com.proxy.pay.models.MClearingModel;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.MClearingEntity;
import com.proxy.pay.repositories.MClearingRepository;
import com.proxy.pay.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class MClearingComparisonService {

    private static final Logger logger = Logger.getLogger(MClearingComparisonService.class.getName());

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private MClearingRepository mClearingRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("ddMMyy");

    /**
     * Compare clearing records with TransactionEntity and save matched records
     */
    @Transactional
    public ComparisonResult compareAndSave(List<MClearingModel> clearingRecords, String fileName,
                                           BigDecimal totalDebit, BigDecimal totalCredit) {
        ComparisonResult result = new ComparisonResult();
        result.setTotalClearingRecords(clearingRecords.size());

        List<MClearingEntity> savedRecords = new ArrayList<>();
        List<String> matchErrors = new ArrayList<>();

        for (MClearingModel clearingRecord : clearingRecords) {
            try {
                // Find matching TransactionEntity record
                Optional<TransactionEntity> matchedTrans = findMatchingTransaction(clearingRecord);

                MClearingEntity entity = convertToEntity(clearingRecord, fileName);

                if (matchedTrans.isPresent()) {
                    TransactionEntity trans = matchedTrans.get();
                    entity.setZTransRef(trans.getTransRef());
                    entity.setXStatutTrans("Apuré");
                    entity.setMatched(true);

                    // ── Update z_trans with clearing info ───────────────────────────
                    trans.setTransClearingFileName(fileName);
                    trans.setTransClearingDate(LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyy")));
                    trans.setTransClearingInCompte(totalCredit != null ? totalCredit.toString() : null);
                    trans.setTransClearingOutCompte(totalDebit != null ? totalDebit.toString() : null);

                    // P07 = crédit (acquirer = our institution) → clearing IN
                    // P06 = débit  (issuer   = our institution) → clearing OU

                    transactionRepository.save(trans);
                    // ────────────────────────────────────────────────────────────────

                    result.incrementMatched();
                    logger.info(String.format("Matched clearing record %s with transaction %s",
                            clearingRecord.getMClearingEnrNo(), trans.getTransRef()));
                } else {
                    // No match found - mark as "Non apuré"
                    entity.setXStatutTrans("Non apuré");
                    entity.setMatched(false);

                    result.incrementUnmatched();
                    logger.warning(String.format("No match found for clearing record %s",
                            clearingRecord.getMClearingEnrNo()));
                }

                // Save to database
                MClearingEntity saved = mClearingRepository.save(entity);
                savedRecords.add(saved);

            } catch (Exception e) {
                String error = String.format("Error processing clearing record %s: %s",
                        clearingRecord.getMClearingEnrNo(), e.getMessage());
                matchErrors.add(error);
                logger.severe(error);
                result.incrementErrors();
            }
        }

        result.setSavedRecords(savedRecords);
        result.setErrors(matchErrors);

        return result;
    }

    /**
     * Find matching TransactionEntity record based on key fields
     *
     * Matching criteria from Guide Méthodologique (Section E):
     * - D12 (Switch Reference) = zTransTypeOpRef (field 24)
     * - D21 (Transaction Date) = zTransSwitchPaiTransDate (field 123)
     * - D26 (Settled Amount) = zTransMontNominal (field 41)
     * - D03 (Transaction Type) = zTransTypeOpSwitchPaiCode (field 21)
     * - D16 (Issuer Mobile) = zTransDoClientTelMobileno (field 53)
     * - D08 (Receiver Mobile) = zTransBenClientTelMobileNo (field 64)
     * - D31 (Issuer Institution) = xInsFinProviderCodeNum (field 07)
     * - D32 (Acquirer Institution) = xInsFinReceiverCodeNum (field 61)
     */
    private Optional<TransactionEntity> findMatchingTransaction(MClearingModel clearing) {
        String switchRef = clearing.getMClearingTransSwitchRef(); // D12
        if (switchRef == null || switchRef.trim().isEmpty()) {
            logger.warning("Clearing record has no switch reference (D12)");
            return Optional.empty();
        }
        String switchRefTrimmed = switchRef.trim();

        // Try 1: z_trans_type_op_ref (standard path)
        List<TransactionEntity> candidates = transactionRepository.findByTransTypeOpRef(switchRefTrimmed);

        // Try 2: z_trans_switch_pai_trans_no (D12 = MPAY transaction ID)
        if (candidates.isEmpty()) {
            logger.info("Trying z_trans_switch_pai_trans_no for ref: " + switchRefTrimmed);
            candidates = transactionRepository.findByTransSwitchPaiTransNo(switchRefTrimmed);
        }

        // Try 3: z_trans_ref starts with D19 (acquirer ref at offset 297)
        if (candidates.isEmpty()) {
            String acqRef = clearing.getMClearingInsFinAcquereurRef(); // D19
            if (acqRef != null && !acqRef.trim().isEmpty()) {
                logger.info("Trying z_trans_ref startsWith acquirer ref: " + acqRef.trim());
                candidates = transactionRepository.findByTransRefStartingWith(acqRef.trim());
            }
        }

        if (candidates.isEmpty()) {
            logger.info("No transaction found with switch ref: " + switchRefTrimmed);
            return Optional.empty();
        }

        // exact match first
        LocalDate transDate = null;
        try {
            if (clearing.getMClearingTransDate() != null && !clearing.getMClearingTransDate().trim().isEmpty()) {
                transDate = LocalDate.parse(clearing.getMClearingTransDate(), DATE_FORMATTER);
            }
        } catch (Exception e) {
            logger.warning("Could not parse transaction date: " + clearing.getMClearingTransDate());
        }

        BigDecimal amount = clearing.getMClearingMontantCompense();
        String transType = clearing.getXTypeOpSwitchPaiClearingCode();
        String issuerMobile = clearing.getMClearingIssuerMobileNo();
        String receiverMobile = clearing.getMClearingReceiverMobileNo();

        for (TransactionEntity candidate : candidates) {
            if (isExactMatch(candidate, transDate, amount, transType, issuerMobile, receiverMobile)) {
                return Optional.of(candidate);
            }
        }
        for (TransactionEntity candidate : candidates) {
            if (isRelaxedMatch(candidate, amount, transType)) {
                logger.info("Found relaxed match for switch ref: " + switchRefTrimmed);
                return Optional.of(candidate);
            }
        }

        return Optional.empty();
    }
    /**
     * Check if TransactionEntity is an exact match
     */
    private boolean isExactMatch(TransactionEntity trans, LocalDate transDate, BigDecimal amount,
                                 String transType, String issuerMobile, String receiverMobile) {
        // Match transaction date
        if (transDate != null && trans.getTransSwitchPaiTransDate() != null) {
            if (!transDate.equals(trans.getTransSwitchPaiTransDate())) {
                return false;
            }
        }

        // Match amount
        // In isExactMatch and isRelaxedMatch, replace the amount block with:
        if (amount != null && trans.getTransMontNominal() != null) {
            // Convert trans amount from millimes to TND for comparison
            BigDecimal transAmountTnd = trans.getTransMontNominal()
                    .divide(new BigDecimal("1000"), 3, BigDecimal.ROUND_HALF_UP);
            BigDecimal tolerance = new BigDecimal("0.01"); // or 0.10 for relaxed
            BigDecimal diff = amount.subtract(transAmountTnd).abs();
            logger.info("Amount comparison: clearing=" + amount
                    + " transTND=" + transAmountTnd + " diff=" + diff);
            if (diff.compareTo(tolerance) > 0) {
                return false;
            }
        }

        // FIX: compare against clearing code (e.g. "06"), not SMT API code ("TRANFOND")
        if (transType != null && trans.getTypeOpSwitchPaiClearingCode() != null) {
            if (!transType.equals(trans.getTypeOpSwitchPaiClearingCode())) {
                return false;
            }
        }

        // Match issuer mobile
        if (issuerMobile != null && trans.getTransDoClientTelMobileno() != null) {
            if (!issuerMobile.replaceAll("[^0-9]", "")
                    .equals(trans.getTransDoClientTelMobileno().replaceAll("[^0-9]", ""))) {
                return false;
            }
        }

        // Match receiver mobile
        if (receiverMobile != null && trans.getTransBenClientTelMobileNo() != null) {
            if (!receiverMobile.replaceAll("[^0-9]", "")
                    .equals(trans.getTransBenClientTelMobileNo().replaceAll("[^0-9]", ""))) {
                return false;
            }
        }
        logger.info("isExactMatch - date check: clearing=" + transDate
                + " vs trans=" + trans.getTransSwitchPaiTransDate());
        return true;
    }

    private boolean isRelaxedMatch(TransactionEntity trans, BigDecimal amount, String transType) {
        logger.info("isRelaxedMatch - transId: " + trans.getTransId()
                + " | clearingAmount: " + amount
                + " | transAmount: " + trans.getTransMontNominal()
                + " | clearingType: " + transType
                + " | transClearingCode: " + trans.getTypeOpSwitchPaiClearingCode());

        // In isExactMatch and isRelaxedMatch, replace the amount block with:
        if (amount != null && trans.getTransMontNominal() != null) {
            // Convert trans amount from millimes to TND for comparison
            BigDecimal transAmountTnd = trans.getTransMontNominal()
                    .divide(new BigDecimal("1000"), 3, BigDecimal.ROUND_HALF_UP);
            BigDecimal tolerance = new BigDecimal("0.01"); // or 0.10 for relaxed
            BigDecimal diff = amount.subtract(transAmountTnd).abs();
            logger.info("Amount comparison: clearing=" + amount
                    + " transTND=" + transAmountTnd + " diff=" + diff);
            if (diff.compareTo(tolerance) > 0) {
                return false;
            }
        }

        if (transType != null && trans.getTypeOpSwitchPaiClearingCode() != null) {
            if (!transType.equals(trans.getTypeOpSwitchPaiClearingCode())) {
                logger.info("REJECTED by type: clearing=" + transType
                        + " vs trans=" + trans.getTypeOpSwitchPaiClearingCode());
                return false;
            }
        }

        logger.info("RELAXED MATCH PASSED");
        return true;
    }

    /**
     * Convert MClearingModel to MClearing entity for database persistence
     */
    private MClearingEntity convertToEntity(MClearingModel model, String fileName) {
        MClearingEntity entity = new MClearingEntity();

        // File-level fields
        entity.setXSwitchPaiCode("SMT");
        entity.setXInsFinDestinataireCode(model.getXInsFinDestinataireCode());
        entity.setMClearingFileName(fileName);
        entity.setMClearingProcessingDate(model.getMClearingProcessingDate());

        // Detail record fields
        entity.setMClearingEnrCode(model.getMClearingEnrCode());
        entity.setMClearingEnrNo(model.getMClearingEnrNo());
        entity.setXTypeOpSwitchPaiClearingCode(model.getXTypeOpSwitchPaiClearingCode());
        entity.setMClearingDate(model.getMClearingProcessingDate());
        entity.setMClearingMerchantIdent(model.getMClearingMerchantIdent());

        // Receiver info
        entity.setMClearingReceiverWalletNo(model.getMClearingReceiverWalletNo());
        entity.setMClearingReceiverWalletExpiryDate(model.getMClearingReceiverWalletExpiryDate());
        entity.setMClearingReceiverMobileNo(model.getMClearingReceiverMobileNo());
        entity.setMClearingReceiverPieceIdentTypeCode(model.getMClearingReceiverPieceIdentTypeCode());
        entity.setMClearingReceiverPieceIdentNo(model.getMClearingReceiverPieceIdentNo());

        // Transaction info
        entity.setMClearingTransCanalCode(model.getMClearingTransCanalCode());
        entity.setMClearingTransSwitchRef(model.getMClearingTransSwitchRef());

        // Issuer info
        entity.setMClearingIssuerWalletNo(model.getMClearingIssuerWalletNo());
        entity.setMClearingIssuerRib(model.getMClearingIssuerRib());
        entity.setMClearingIssuerWalletExpiryDate(model.getMClearingIssuerWalletExpiryDate());
        entity.setMClearingIssuerMobileNo(model.getMClearingIssuerMobileNo());
        entity.setMClearingIssuerPieceIdentTypeCode(model.getMClearingIssuerPieceIdentTypeCode());
        entity.setMClearingIssuerPieceIdentNo(model.getMClearingIssuerPieceIdentNo());

        // Acquirer info
        entity.setMClearingInsFinAcquereurRef(model.getMClearingInsFinAcquereurRef());
        entity.setMClearingInsFinAcquereurRpr(model.getMClearingInsFinAcquereurRpr());

        // Transaction details
        entity.setMClearingTransDate(model.getMClearingTransDate());
        entity.setMClearingInsFinEmetteurPpr(model.getMClearingInsFinEmetteurPpr());
        entity.setMClearingMontant(model.getMClearingMontant());
        entity.setXDeviseCodeNum(model.getXDeviseCodeNum());
        entity.setMClearingDeviseNbrDec(model.getMClearingDeviseNbrDec());
        entity.setMClearingMontantCompense(model.getMClearingMontantCompense());
        entity.setMClearingMontantInterchange(model.getMClearingMontantInterchange());
        entity.setMClearingMontantInterchangeTva(model.getMClearingMontantInterchangeTva());
        entity.setMClearingMontantInterchangeHt(model.getMClearingMontantInterchangeHt());
        entity.setMClearingMontantInterchangeTtc(model.getMClearingMontantInterchangeTtc());

        // Institution codes
        entity.setXInsFinIssuerCode(model.getXInsFinIssuerCode());
        entity.setXInsFinAcquereurCode(model.getXInsFinAcquereurCode());

        // Merchant info
        entity.setMClearingMerchantMcc(model.getMClearingMerchantMcc());
        entity.setMClearingCardSystemCode(model.getMClearingCardSystemCode());
        entity.setMClearingMerchantDevice(model.getMClearingMerchantDevice());
        entity.setMClearingTransTypeCode(model.getMClearingTransTypeCode());
        entity.setMClearingMerchantVille(model.getMClearingMerchantVille());
        entity.setMClearingMerchantNom(model.getMClearingMerchantNom());

        // Additional fields
        entity.setMClearingIndicPres2(model.getMClearingIndicPres2());
        entity.setMClearingChargeBackMotifPres2(model.getMClearingChargeBackMotifPres2());
        entity.setMClearingFactureRef(model.getMClearingFactureRef());
        entity.setMClearingEnrDetailEndFlag(model.getMClearingEnrDetailEndFlag());

        // P fields (calculated)
        entity.setMClearingP01Do(model.getMClearingP01Do());
        entity.setMClearingP02Ben(model.getMClearingP02Ben());
        entity.setMClearingP06Debit(model.getMClearingP06Debit());
        entity.setMClearingP07Credit(model.getMClearingP07Credit());

        // Trailer fields
        entity.setMClearingT06Debit(model.getMClearingT06Debit());
        entity.setMClearingT07Credit(model.getMClearingT07Credit());

        return entity;
    }

    /**
     * Result class for comparison operation
     */
    public static class ComparisonResult {
        private int totalClearingRecords;
        private int matchedCount = 0;
        private int unmatchedCount = 0;
        private int errorCount = 0;
        private List<MClearingEntity> savedRecords;
        private List<String> errors;

        public int getTotalClearingRecords() {
            return totalClearingRecords;
        }

        public void setTotalClearingRecords(int totalClearingRecords) {
            this.totalClearingRecords = totalClearingRecords;
        }

        public int getMatchedCount() {
            return matchedCount;
        }

        public void incrementMatched() {
            this.matchedCount++;
        }

        public int getUnmatchedCount() {
            return unmatchedCount;
        }

        public void incrementUnmatched() {
            this.unmatchedCount++;
        }

        public int getErrorCount() {
            return errorCount;
        }

        public void incrementErrors() {
            this.errorCount++;
        }

        public List<MClearingEntity> getSavedRecords() {
            return savedRecords;
        }

        public void setSavedRecords(List<MClearingEntity> savedRecords) {
            this.savedRecords = savedRecords;
        }

        public List<String> getErrors() {
            return errors;
        }

        public void setErrors(List<String> errors) {
            this.errors = errors;
        }

        public double getMatchRate() {
            if (totalClearingRecords == 0) return 0;
            return (double) matchedCount / totalClearingRecords * 100;
        }
    }
}
