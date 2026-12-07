package com.proxy.pay.utils;

import com.proxy.pay.entities.MFileEntity;
import com.proxy.pay.models.MClearingModel;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.MFileRepository;
import com.proxy.pay.repositories.TypeOpSwitchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

@Service
public class MClearingFileParser {

    private static final Logger logger = Logger.getLogger(MClearingFileParser.class.getName());

    @Autowired
    private InsFinRepository insFinRepository;

    @Autowired
    private TypeOpSwitchRepository typeOpSwitchRepository;
    @Autowired
    private MFileRepository mFileRepository;

    // Configuration
    private static final String EXPECTED_CURRENCY = "788";
    private static final String EXPECTED_END_MARKER = "X";
    private static final int RECORD_LENGTH = 500;

    // Key position markers for shift detection
    private static final int CANAL_POSITION = 179;
    private static final int DEVISE_POSITION = 350;
    private static final int END_MARKER_POSITION = 500;

    // Validation results
    private final List<String> validationErrors = new ArrayList<>();
    private final List<String> validationWarnings = new ArrayList<>();
    private String currentInstitutionCode; // 2-digit code from filename (e.g., "03")
    private String currentInstitutionCodePadded; // 5-digit padded for header (e.g., "00003")
    // Parsing statistics
    private int totalLines = 0;
    private int headerCount = 0;
    private int detailCount = 0;
    private int trailerCount = 0;
    private BigDecimal totalCalculatedDebit = BigDecimal.ZERO;
    private BigDecimal totalCalculatedCredit = BigDecimal.ZERO;
    private BigDecimal totalTrailerDebit = BigDecimal.ZERO;
    private BigDecimal totalTrailerCredit = BigDecimal.ZERO;
    //sequence
    private int expectedSequenceNumber = 1;
    private final List<String> sequenceErrors = new ArrayList<>();
    // Result containers
    private final List<Map<String, String>> allExtractedFields = new ArrayList<>();
    private final List<MClearingModel> detailRecords = new ArrayList<>();
    private MClearingModel trailerRecord;
    private final List<Map<String, Object>> detailRecordsDebug = new ArrayList<>();

    // Store actual line lengths for shift detection
    private Map<Integer, Integer> lineActualLengths = new HashMap<>();
    private Map<Integer, Integer> lineShifts = new HashMap<>();

    // Cache for institution and type validations to avoid repeated DB calls
    private Map<String, InsFinEntity> insFinCache = new HashMap<>();
    private Map<String, Boolean> typeOpSwitchCache = new HashMap<>();

    // Field definitions for each record type
    private static final Map<String, List<FieldDefinition>> FIELD_DEFINITIONS = new HashMap<>();

    static {
        // Header fields (01 record)
        List<FieldDefinition> headerFields = Arrays.asList(
                new FieldDefinition("E01", "Code enregistrement en-tête", 1, 2),
                new FieldDefinition("E02", "No séquence de l'enregistrement en-tête", 3, 6),
                new FieldDefinition("E03", "Filler", 9, 2),
                new FieldDefinition("E04", "Date de traitement", 11, 6),
                new FieldDefinition("E05", "Code enregistrement interne", 17, 6),
                new FieldDefinition("E06", "Code institution financière destinataire", 23, 5),
                new FieldDefinition("E07", "Filler", 28, 472),
                new FieldDefinition("E08", "Marque de fin d'enregistrement", 500, 1)
        );
        FIELD_DEFINITIONS.put("01", headerFields);

        // Detail fields (40 record)
        List<FieldDefinition> detailFields = Arrays.asList(
                new FieldDefinition("D01", "Code enregistrement détail", 1, 2),
                new FieldDefinition("D02", "No séquence de l'enregistrement détail", 3, 6),
                new FieldDefinition("D03", "Code opération (TransactionType)", 9, 2),
                new FieldDefinition("D04", "Date de traitement", 11, 6),
                new FieldDefinition("D05", "Identification du marchand", 17, 99),
                new FieldDefinition("D06", "Destinataire (Receiver): Wallet No", 116, 19),
                new FieldDefinition("D07", "Destinataire (Receiver): Date Expiration", 135, 4),
                new FieldDefinition("D08", "Destinataire (Receiver): MSISDN Mobile", 139, 8),
                new FieldDefinition("D09", "Destinataire (Receiver): Type pièce identité", 147, 2),
                new FieldDefinition("D10", "Destinataire (Receiver): No pièce identité", 149, 30),
                new FieldDefinition("D11", "Canal de la transaction", 179, 1),
                new FieldDefinition("D12", "Identifiant de transaction chez Switch mobile", 180, 30),
                new FieldDefinition("D13", "Emetteur (Issuer): Wallet No", 210, 19),
                new FieldDefinition("D14", "Emetteur (Issuer): RIB No", 229, 24),
                new FieldDefinition("D15", "Emetteur (Issuer): Date Expiration", 253, 4),
                new FieldDefinition("D16", "Emetteur (Issuer): MSISDN Mobile", 257, 8),
                new FieldDefinition("D17", "Emetteur (Issuer): Type pièce identité", 265, 2),
                new FieldDefinition("D18", "Emetteur (Issuer): No pièce identité", 267, 30),
                new FieldDefinition("D19", "Acquéreur InsFin: No Référence", 297, 23),
                new FieldDefinition("D20", "Acquéreur InsFin: Code autorisation (RPR)", 320, 6),
                new FieldDefinition("D21", "Transaction: Date", 326, 6),
                new FieldDefinition("D22", "Emetteur InsFin: Code autorisation (PPR)", 332, 6),
                new FieldDefinition("D23", "Transaction: Montant autorisé", 338, 12),
                new FieldDefinition("D24", "Transaction: Devise Code numérique", 350, 3),
                new FieldDefinition("D25", "Transaction: Nombre de décimales", 353, 1),
                new FieldDefinition("D26", "Transaction: Montant réglé", 354, 12),
                new FieldDefinition("D27", "Transaction: Frais interchange", 366, 12),
                new FieldDefinition("D28", "Transaction: TVA / Frais interchange", 378, 12),
                new FieldDefinition("D29", "Transaction: Frais interchange HT", 390, 12),
                new FieldDefinition("D30", "Transaction: Frais interchange TTC", 402, 12),
                new FieldDefinition("D31", "Emetteur InsFin: Code", 414, 5),
                new FieldDefinition("D32", "Acquéreur InsFin: Code", 419, 5),
                new FieldDefinition("D33", "Merchant Category Code (MCC)", 424, 4),
                new FieldDefinition("D34", "Transaction: Canal de provenance", 428, 1),
                new FieldDefinition("D35", "Code Système de Carte", 429, 1),
                new FieldDefinition("D36", "Merchant: Equipement (Device)", 430, 1),
                new FieldDefinition("D37", "TransactionType: Code opération chez Switch", 431, 2),
                new FieldDefinition("D38", "Merchant: Ville (City)", 433, 15),
                new FieldDefinition("D39", "Merchant: Nom (Name)", 448, 25),
                new FieldDefinition("D40", "Indicateur 2ème présentation", 473, 1),
                new FieldDefinition("D41", "Charge Back / Code motif de 2ème présentation", 474, 2),
                new FieldDefinition("D42", "Référence facture STEG/SONEDE", 476, 24),
                new FieldDefinition("D43", "Marque de fin de l'enregistrement Détail", 500, 1)
        );
        FIELD_DEFINITIONS.put("40", detailFields);

        // Trailer fields (99 record)
        List<FieldDefinition> trailerFields = Arrays.asList(
                new FieldDefinition("T01", "Code enregistrement Final", 1, 2),
                new FieldDefinition("T02", "No séquence de l'enregistrement Final", 3, 6),
                new FieldDefinition("T03", "Filler", 9, 2),
                new FieldDefinition("T04", "Date de traitement", 11, 6),
                new FieldDefinition("T05", "Code institution financière destinataire", 17, 5),
                new FieldDefinition("T06", "Grand total des montants réglés en débit", 22, 12),
                new FieldDefinition("T07", "Grand total des montants réglés en crédit", 34, 12),
                new FieldDefinition("T08", "Filler", 46, 454),
                new FieldDefinition("T09", "Marque de fin d'enregistrement", 500, 1)
        );
        FIELD_DEFINITIONS.put("99", trailerFields);
    }
    /**
     * Extract institution code from filename
     * Format: CPMPAYXX.xxxxx where XX is the 2-digit institution code
     * Example: CPMPAY03.26050 → returns "03"
     */
    private String extractInstitutionCodeFromFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return null;
        }

        // Pattern: CPMPAY followed by 2 digits, then a dot
        // Using regex to find "CPMPAY" followed by exactly 2 digits
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("CPMPAY(\\d{2})");
        java.util.regex.Matcher matcher = pattern.matcher(filename.toUpperCase());

        if (matcher.find()) {
            String institutionCode = matcher.group(1); // Get the 2 digits
            logger.info("Extracted institution code '" + institutionCode + "' from filename: " + filename);
            return institutionCode;
        }

        logger.warning("Could not extract institution code from filename: " + filename);
        return null;
    }
    static class FieldDefinition {
        String code;
        String description;
        int start;
        int length;

        FieldDefinition(String code, String description, int start, int length) {
            this.code = code;
            this.description = description;
            this.start = start;
            this.length = length;
        }
    }
    private String padInstitutionCode(String code, int length) {
        if (code == null) return null;
        return String.format("%" + length + "s", code).replace(' ', '0');
    }
    /**
     * Custom exception for invalid institution code
     */
    public static class InvalidInstitutionCodeException extends Exception {
        public InvalidInstitutionCodeException(String message) {
            super(message);
        }
    }

    /**
     * Custom exception for invalid transaction type
     */
    public static class InvalidTransactionTypeException extends Exception {
        public InvalidTransactionTypeException(String message) {
            super(message);
        }
    }

    /**
     * Validate institution code exists in database
     * Uses findFirstByInsFinCode which returns a single entity
     */
    private InsFinEntity validateInstitutionCode(String insFinCode, int lineNumber, String fieldName)
            throws InvalidInstitutionCodeException {
        if (insFinCode == null || insFinCode.trim().isEmpty()) {
            throw new InvalidInstitutionCodeException(
                    String.format("Line %d: %s is empty", lineNumber, fieldName));
        }

        // Check cache first
        if (insFinCache.containsKey(insFinCode)) {
            return insFinCache.get(insFinCode);
        }

        // Query database using your repository method
        InsFinEntity insFin = insFinRepository.findFirstByInsFinCode(insFinCode);
        if (insFin == null) {
            throw new InvalidInstitutionCodeException(
                    String.format("Line %d: %s '%s' does not exist in xInsFin table",
                            lineNumber, fieldName, insFinCode));
        }

        // Cache and return
        insFinCache.put(insFinCode, insFin);
        logger.info(String.format("Line %d: %s '%s' validated successfully (%s)",
                lineNumber, fieldName, insFinCode, insFin.getInsFinDsg()));
        return insFin;
    }

    /**
     * Validate transaction type code exists in database
     * Uses findByTypeOpSwitchPaiCode which returns a List
     */
    private void validateTransactionType(String typeOpCode, int lineNumber)
            throws InvalidTransactionTypeException {
        if (typeOpCode == null || typeOpCode.trim().isEmpty()) {
            throw new InvalidTransactionTypeException(
                    String.format("Line %d: Transaction type code (D03) is empty", lineNumber));
        }

        // Check cache first
        if (typeOpSwitchCache.containsKey(typeOpCode)) {
            return; // Already validated
        }

        // Query database using your repository method
        List<?> typeOpList = typeOpSwitchRepository.findByTypeOpSwitchPaiClearingCode(typeOpCode);
        if (typeOpList == null || typeOpList.isEmpty()) {
            throw new InvalidTransactionTypeException(
                    String.format("Line %d: Transaction type code '%s' does not exist in xTypeOpSwitch table (xTypeOpSwitchPaiCode)",
                            lineNumber, typeOpCode));
        }

        // Cache the validation result
        typeOpSwitchCache.put(typeOpCode, Boolean.TRUE);
        logger.info(String.format("Line %d: Transaction type '%s' validated successfully",
                lineNumber, typeOpCode));
    }



    /**
     * Validates that a record (before normalization) is exactly 500 characters long
     * and that the character at position 500 (index 499) is 'X'.
     *
     * Errors are added to validationErrors (hard failures).
     *
     * @param rawLine    the original line as read from the file
     * @param lineNumber 1-based line number for reporting
     * @param recordType human-readable label ("HEADER", "DETAIL", "TRAILER")
     */
    private void validateRecordLengthAndEndMarker(String rawLine, int lineNumber, String recordType) {
        int actualLength = rawLine.length();

        // 1. Length must be exactly 500
        if (actualLength != RECORD_LENGTH) {
            addValidationError(String.format(
                    "Line %d (%s): Record length is %d, expected exactly %d characters.",
                    lineNumber, recordType, actualLength, RECORD_LENGTH));
        }

        // 2. Character at position 500 (index 499) must be 'X'
        //    We check against the raw line; if it's shorter than 500 we already
        //    reported the length error, but we still report the missing marker.
        if (actualLength >= RECORD_LENGTH) {
            char markerChar = rawLine.charAt(END_MARKER_POSITION - 1); // index 499
            if (markerChar != 'X') {
                addValidationError(String.format(
                        "Line %d (%s): End marker at position %d must be 'X', found '%c'.",
                        lineNumber, recordType, END_MARKER_POSITION, markerChar));
            } else {
                logger.fine(String.format("Line %d (%s): Length and end marker validated successfully.",
                        lineNumber, recordType));
            }
        } else {
            // Line is too short — position 500 simply doesn't exist
            addValidationError(String.format(
                    "Line %d (%s): Cannot validate end marker — record is shorter than %d characters.",
                    lineNumber, recordType, RECORD_LENGTH));
        }
    }

    // =========================================================================

    /**
     * Main method to parse and validate file - updated to accept filename
     */
    public ValidationResult parseAndValidateFile(String filePath, String fileName) throws Exception {
        resetState();

        ValidationResult result = new ValidationResult();
        result.setFileName(fileName != null ? fileName : filePath);
        result.setStartTime(LocalDateTime.now());
        String resolvedName = fileName != null ? fileName : filePath;

        if (mFileRepository.existsByFileName(resolvedName)) {
            throw new IllegalStateException(
                    "Le fichier '" + resolvedName + "' a déjà été traité et enregistré en base de données."
            );
        }
        MFileEntity fileEntity = new MFileEntity();
        fileEntity.setFileName(fileName != null ? fileName : filePath);
        fileEntity.setStartTime(result.getStartTime());

        try {
            // Extract institution code from filename
            String extractedInstitutionCode = extractInstitutionCodeFromFilename(fileName != null ? fileName : filePath);
            if (extractedInstitutionCode == null) {
                addValidationError("Could not extract institution code from filename: " + fileName);
                result.setValid(false);
                result.setValidationMessages(validationErrors);

                // Save failed file entity
                fileEntity.setValid(false);
                fileEntity.setInstitutionCode(null);
                fileEntity.setStatus("FAILED");
                fileEntity.setValidationErrorsList(validationErrors);
                mFileRepository.save(fileEntity);

                result.setValidationMessages(validationErrors);
                return result;
            }

            // Set the extracted institution code
            this.currentInstitutionCode = extractedInstitutionCode;
            this.currentInstitutionCodePadded = padInstitutionCode(extractedInstitutionCode, 5);

            // Set in entity
            fileEntity.setInstitutionCode(extractedInstitutionCode);

            logger.info("Using institution code: " + extractedInstitutionCode +
                    " (padded: " + currentInstitutionCodePadded + ") from filename: " + fileName);

            List<String> rawLines = readRawLines(filePath);
            List<String> lines = new ArrayList<>(rawLines.size());
            for (String raw : rawLines) {
                lines.add(normalizeLineLength(raw));
            }

            result.setTotalLines(lines.size());
            fileEntity.setTotalLines(lines.size());

            if (!validateFileStructure(lines)) {
                result.setValid(false);
                result.setValidationMessages(validationErrors);

                fileEntity.setValid(false);
                fileEntity.setStatus("INVALID_STRUCTURE");
                fileEntity.setValidationErrorsList(validationErrors);
                mFileRepository.save(fileEntity);

                return result;
            }

            // Parse each line
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                String rawLine = rawLines.get(i);
                int lineNumber = i + 1;
                totalLines++;

                if (line.length() < 2) {
                    addValidationError("Line " + lineNumber + ": Line too short");
                    continue;
                }

                String recordType = line.substring(0, 2);

                String recordTypeLabel;
                switch (recordType) {
                    case "01": recordTypeLabel = "HEADER";  break;
                    case "40": recordTypeLabel = "DETAIL";  break;
                    case "99": recordTypeLabel = "TRAILER"; break;
                    default:   recordTypeLabel = "UNKNOWN"; break;
                }
                validateRecordLengthAndEndMarker(rawLine, lineNumber, recordTypeLabel);

                Map<String, String> extractedFields = extractFieldsAdaptive(line, recordType, lineNumber);

                if (extractedFields != null) {
                    allExtractedFields.add(extractedFields);

                    switch (recordType) {
                        case "01":
                            headerCount++;
                            validateSequenceNumber(extractedFields.get("E02"), "HEADER", lineNumber);
                            processHeader(extractedFields, lineNumber);
                            break;
                        case "40":
                            detailCount++;
                            validateSequenceNumber(extractedFields.get("D02"), "DETAIL", lineNumber);
                            try {
                                MClearingModel detailRecord = processDetail(extractedFields, lineNumber, line);
                                if (detailRecord != null) {
                                    detailRecords.add(detailRecord);
                                }
                            } catch (InvalidInstitutionCodeException | InvalidTransactionTypeException | InternalTransactionException e) {
                                addValidationError(e.getMessage());
                            }
                            break;
                        case "99":
                            trailerCount++;
                            validateSequenceNumber(extractedFields.get("T02"), "TRAILER", lineNumber);
                            trailerRecord = processTrailer(extractedFields, lineNumber);
                            break;
                    }
                }
            }

            validateCrossRecordConsistency();

            // Set all values in result
            result.setValid(validationErrors.isEmpty());
            result.setValidationErrors(new ArrayList<>(validationErrors));
            result.setValidationWarnings(new ArrayList<>(validationWarnings));
            result.setHeaderCount(headerCount);
            result.setDetailCount(detailCount);
            result.setTrailerCount(trailerCount);
            result.setTotalCalculatedDebit(totalCalculatedDebit);
            result.setTotalCalculatedCredit(totalCalculatedCredit);
            result.setTotalTrailerDebit(totalTrailerDebit);
            result.setTotalTrailerCredit(totalTrailerCredit);
            result.setInstitutionCode(extractedInstitutionCode);
            result.setSequenceErrors(new ArrayList<>(sequenceErrors));
            result.setDetailRecords(new ArrayList<>(detailRecords));     // ← ADD THIS LINE
            result.setTrailerRecord(trailerRecord);
            // Save to database
            fileEntity.setValid(result.isValid());
            fileEntity.setHeaderCount(headerCount);
            fileEntity.setDetailCount(detailCount);
            fileEntity.setTrailerCount(trailerCount);
            fileEntity.setTotalCalculatedDebit(totalCalculatedDebit);
            fileEntity.setTotalCalculatedCredit(totalCalculatedCredit);
            fileEntity.setTotalTrailerDebit(totalTrailerDebit);
            fileEntity.setTotalTrailerCredit(totalTrailerCredit);
            fileEntity.setEndTime(LocalDateTime.now());
            fileEntity.setStatus(result.isValid() ? "SUCCESS" : "FAILED");
            fileEntity.setValidationErrorsList(validationErrors);
            fileEntity.setValidationWarningsList(validationWarnings);
            fileEntity.setSequenceErrorsList(sequenceErrors);

            // If you want to save the extracted fields as validation messages
            // fileEntity.setValidationMessagesList(validationMessages);

            mFileRepository.save(fileEntity);

        } catch (Exception e) {
            logger.severe("File parsing error: " + e.getMessage());
            e.printStackTrace();
            addValidationError("File parsing error: " + e.getMessage());
            result.setValid(false);
            result.setValidationErrors(validationErrors);

            // Save failed entity
            fileEntity.setValid(false);
            fileEntity.setStatus("ERROR");
            fileEntity.setEndTime(LocalDateTime.now());
            fileEntity.setValidationErrorsList(validationErrors);
            mFileRepository.save(fileEntity);
        }

        result.setEndTime(LocalDateTime.now());
        return result;
    }

    /**
     * Process detail record with database validation
     */
    private MClearingModel processDetail(Map<String, String> fields, int lineNumber, String rawLine)
            throws InvalidInstitutionCodeException, InvalidTransactionTypeException, InternalTransactionException {
        MClearingModel record = new MClearingModel();

        try {
            // Set basic fields
            safeSet(() -> record.setMClearingEnrCode(fields.get("D01")), "D01", lineNumber);
            safeSet(() -> record.setMClearingEnrNo(fields.get("D02")), "D02", lineNumber);
            safeSet(() -> record.setXTypeOpSwitchPaiClearingCode(fields.get("D03")), "D03", lineNumber);
            safeSet(() -> record.setMClearingProcessingDate(fields.get("D04")), "D04", lineNumber);
            safeSet(() -> record.setMClearingMerchantIdent(fields.get("D05")), "D05", lineNumber);

            // Set all other fields (D06-D30, D33-D43)
            safeSet(() -> record.setMClearingReceiverWalletNo(fields.get("D06")), "D06", lineNumber);
            safeSet(() -> record.setMClearingReceiverWalletExpiryDate(fields.get("D07")), "D07", lineNumber);
            safeSet(() -> record.setMClearingReceiverMobileNo(fields.get("D08")), "D08", lineNumber);
            safeSet(() -> record.setMClearingReceiverPieceIdentTypeCode(fields.get("D09")), "D09", lineNumber);
            safeSet(() -> record.setMClearingReceiverPieceIdentNo(fields.get("D10")), "D10", lineNumber);
            safeSet(() -> record.setMClearingTransCanalCode(fields.get("D11")), "D11", lineNumber);
            safeSet(() -> record.setMClearingTransSwitchRef(fields.get("D12")), "D12", lineNumber);
            safeSet(() -> record.setMClearingIssuerWalletNo(fields.get("D13")), "D13", lineNumber);
            safeSet(() -> record.setMClearingIssuerRib(fields.get("D14")), "D14", lineNumber);
            safeSet(() -> record.setMClearingIssuerWalletExpiryDate(fields.get("D15")), "D15", lineNumber);
            safeSet(() -> record.setMClearingIssuerMobileNo(fields.get("D16")), "D16", lineNumber);
            safeSet(() -> record.setMClearingIssuerPieceIdentTypeCode(fields.get("D17")), "D17", lineNumber);
            safeSet(() -> record.setMClearingIssuerPieceIdentNo(fields.get("D18")), "D18", lineNumber);
            safeSet(() -> record.setMClearingInsFinAcquereurRef(fields.get("D19")), "D19", lineNumber);
            safeSet(() -> record.setMClearingInsFinAcquereurRpr(fields.get("D20")), "D20", lineNumber);
            safeSet(() -> record.setMClearingTransDate(fields.get("D21")), "D21", lineNumber);
            safeSet(() -> record.setMClearingInsFinEmetteurPpr(fields.get("D22")), "D22", lineNumber);

            // Amount fields
            record.setMClearingMontant(parseAmount(fields.get("D23"), fields.get("D25")));
            record.setXDeviseCodeNum(fields.get("D24"));
            record.setMClearingDeviseNbrDec(parseInteger(fields.get("D25")));
            record.setMClearingMontantCompense(parseAmount(fields.get("D26"), fields.get("D25")));
            record.setMClearingMontantInterchange(parseAmount(fields.get("D27"), fields.get("D25")));
            record.setMClearingMontantInterchangeTva(parseAmount(fields.get("D28"), fields.get("D25")));
            record.setMClearingMontantInterchangeHt(parseAmount(fields.get("D29"), fields.get("D25")));
            record.setMClearingMontantInterchangeTtc(parseAmount(fields.get("D30"), fields.get("D25")));

            // ========== DATABASE VALIDATION SECTION ==========

            // Validate D03 - Transaction Type Code
            String transTypeCode = fields.get("D03");
            validateTransactionType(transTypeCode, lineNumber);

            // Get full institution codes from D31 and D32
            String fullIssuerCode = fields.get("D31");
            String fullAcquirerCode = fields.get("D32");

            // Extract only the last two digits
            String extractedIssuerCode = extractLastTwoDigits(fullIssuerCode);
            String extractedAcquirerCode = extractLastTwoDigits(fullAcquirerCode);

            // Log the extraction for debugging
            logger.info(String.format("Line %d: Extracted issuer code: '%s' from '%s'",
                    lineNumber, extractedIssuerCode, fullIssuerCode));
            logger.info(String.format("Line %d: Extracted acquirer code: '%s' from '%s'",
                    lineNumber, extractedAcquirerCode, fullAcquirerCode));

            // Validate D31 - Issuer Institution Code (using extracted code)
            InsFinEntity issuerInsFin = validateInstitutionCode(extractedIssuerCode, lineNumber, "D31 (Issuer Institution)");

            // Validate D32 - Acquirer Institution Code (using extracted code)
            InsFinEntity acquirerInsFin = validateInstitutionCode(extractedAcquirerCode, lineNumber, "D32 (Acquirer Institution)");
            // ========== INTERNAL TRANSACTION VALIDATION ==========
            // Validate that issuer != acquirer (no internal transactions in clearing)
            validateNotInternalTransaction(extractedIssuerCode, extractedAcquirerCode,
                    lineNumber, fields.get("D02"));

            // Set institution codes after validation - use the extracted codes (last two digits)
            safeSet(() -> record.setXInsFinIssuerCode(extractedIssuerCode), "D31 (extracted)", lineNumber);
            safeSet(() -> record.setXInsFinAcquereurCode(extractedAcquirerCode), "D32 (extracted)", lineNumber);


            // Set merchant information
            safeSet(() -> record.setMClearingMerchantMcc(fields.get("D33")), "D33", lineNumber);
            safeSet(() -> record.setMClearingCardSystemCode(fields.get("D35")), "D35", lineNumber);
            safeSet(() -> record.setMClearingMerchantDevice(fields.get("D36")), "D36", lineNumber);
            safeSet(() -> record.setMClearingTransTypeCode(fields.get("D37")), "D37", lineNumber);
            safeSet(() -> record.setMClearingMerchantVille(fields.get("D38")), "D38", lineNumber);
            safeSet(() -> record.setMClearingMerchantNom(fields.get("D39")), "D39", lineNumber);
            safeSet(() -> record.setMClearingIndicPres2(fields.get("D40")), "D40", lineNumber);
            safeSet(() -> record.setMClearingChargeBackMotifPres2(fields.get("D41")), "D41", lineNumber);
            safeSet(() -> record.setMClearingFactureRef(fields.get("D42")), "D42", lineNumber);
            safeSet(() -> record.setMClearingEnrDetailEndFlag(fields.get("D43")), "D43", lineNumber);

            validateDetailRecord(record, fields, lineNumber);
            calculatePFields(record);
            addDebugInfo(record, fields, lineNumber, rawLine);

        } catch (InvalidInstitutionCodeException | InvalidTransactionTypeException | InternalTransactionException e) {
            // Re-throw validation exceptions
            throw e;
        } catch (Exception e) {
            logger.severe("Unexpected error processing detail at line " + lineNumber + ": " + e.getMessage());
            e.printStackTrace();
            addValidationError("Line " + lineNumber + ": Unexpected error: " + e.getMessage());
            return null;
        }

        return record;
    }

    // =========================================================================
    // FILE READING — split into raw (for validation) and normalised (for parsing)
    // =========================================================================

    /**
     * Read all lines from the file WITHOUT normalising their length.
     * Used to perform the raw length and end-marker validation.
     */
    private List<String> readRawLines(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource(filePath);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    lineActualLengths.put(lineNumber, line.length());
                    lines.add(line); // store raw, un-normalised
                }
            }
        } catch (Exception e) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    lineActualLengths.put(lineNumber, line.length());
                    lines.add(line); // store raw, un-normalised
                }
            }
        }
        return lines;
    }

    /**
     * Original readFile kept for backwards compatibility but now delegates
     * to readRawLines + normalisation so lineActualLengths is always populated.
     */
    private List<String> readFile(String filePath) throws IOException {
        List<String> rawLines = readRawLines(filePath);
        List<String> normalised = new ArrayList<>(rawLines.size());
        for (String raw : rawLines) {
            if (raw.length() != RECORD_LENGTH) {
                logger.warning(String.format("Line %d: Length %d != %d",
                        normalised.size() + 1, raw.length(), RECORD_LENGTH));
            }
            normalised.add(normalizeLineLength(raw));
        }
        return normalised;
    }

    private String normalizeLineLength(String line) {
        if (line.length() == RECORD_LENGTH) return line;
        if (line.length() < RECORD_LENGTH) {
            return String.format("%-" + RECORD_LENGTH + "s", line);
        }
        logger.warning("Truncating line from " + line.length() + " to " + RECORD_LENGTH);
        return line.substring(0, RECORD_LENGTH);
    }

    private Map<String, String> extractFieldsAdaptive(String line, String recordType, int lineNumber) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("LineNumber", String.valueOf(lineNumber));
        fields.put("RecordType", recordType);

        List<FieldDefinition> fieldDefinitions = FIELD_DEFINITIONS.get(recordType);
        if (fieldDefinitions == null) {
            addValidationError("Line " + lineNumber + ": Unknown record type: " + recordType);
            return null;
        }

        int shift = 0;
        if ("40".equals(recordType)) {
            shift = detectFieldShift(line, lineNumber);
            lineShifts.put(lineNumber, shift);
        }

        for (FieldDefinition def : fieldDefinitions) {
            try {
                int adjustedStart = def.start;
                if ("40".equals(recordType) && shift != 0 && def.start > CANAL_POSITION) {
                    adjustedStart = def.start + shift;
                    if (adjustedStart < 1) adjustedStart = 1;
                    if (adjustedStart > line.length()) adjustedStart = line.length();
                }

                String value = extractFieldSafe(line, adjustedStart, def.length);
                fields.put(def.code, value);
                fields.put(def.code + "_Desc", def.description);
            } catch (Exception e) {
                try {
                    String value = extractFieldSafe(line, def.start, def.length);
                    fields.put(def.code, value);
                    fields.put(def.code + "_Desc", def.description);
                } catch (Exception e2) {
                    addValidationError("Line " + lineNumber + ": Error extracting " + def.code + " - " + e.getMessage());
                    fields.put(def.code, "");
                }
            }
        }

        return fields;
    }

    private int detectFieldShift(String line, int lineNumber) {
        int originalLength = lineActualLengths.getOrDefault(lineNumber, RECORD_LENGTH);
        if (originalLength == RECORD_LENGTH) return 0;

        int excess = originalLength - RECORD_LENGTH;
        char expectedCanal = line.charAt(CANAL_POSITION - 1);

        if (expectedCanal != 'Y') {
            for (int i = Math.max(0, CANAL_POSITION - 10); i < Math.min(line.length(), CANAL_POSITION + excess + 10); i++) {
                if (line.charAt(i) == 'Y') {
                    int detectedShift = (i + 1) - CANAL_POSITION;
                    logger.info(String.format("Line %d: Detected shift %d", lineNumber, detectedShift));
                    return detectedShift;
                }
            }
        }

        if (DEVISE_POSITION + 2 < line.length()) {
            String expectedDevise = line.substring(DEVISE_POSITION - 1, Math.min(DEVISE_POSITION + 2, line.length()));
            if (!"788".equals(expectedDevise)) {
                for (int i = Math.max(0, DEVISE_POSITION - 20); i < Math.min(line.length() - 2, DEVISE_POSITION + excess + 20); i++) {
                    if (line.startsWith("788", i)) {
                        int detectedShift = (i + 1) - DEVISE_POSITION;
                        logger.info(String.format("Line %d: Detected shift %d via currency", lineNumber, detectedShift));
                        return detectedShift;
                    }
                }
            }
        }

        if (excess > 0) {
            logger.warning(String.format("Line %d: Estimating shift = excess = %d", lineNumber, excess));
            return excess;
        }

        return 0;
    }

    private String extractFieldSafe(String line, int start, int length) {
        int actualStart = start - 1;
        if (actualStart < 0) actualStart = 0;
        if (actualStart >= line.length()) return "";
        int end = Math.min(actualStart + length, line.length());
        return line.substring(actualStart, end).trim();
    }

    private String extractField(String line, int start, int length) {
        return extractFieldSafe(line, start, length);
    }

    private boolean validateFileStructure(List<String> lines) {
        if (lines.isEmpty()) {
            addValidationError("File is empty");
            return false;
        }

        String firstLine = lines.get(0);
        if (firstLine.length() < 2 || !"01".equals(firstLine.substring(0, 2))) {
            addValidationError("First line must be header (01)");
            return false;
        }

        String lastLine = lines.get(lines.size() - 1);
        if (lastLine.length() < 2 || !"99".equals(lastLine.substring(0, 2))) {
            addValidationError("Last line must be trailer (99)");
            return false;
        }

        return true;
    }

    private void processHeader(Map<String, String> fields, int lineNumber) {
        if (!"01".equals(fields.get("E01"))) {
            addValidationError("Line " + lineNumber + ": Header code must be 01");
        }
        if (!"000001".equals(fields.get("E02"))) {
            addValidationError("Line " + lineNumber + ": Header sequence must be 000001");
        }

        String fullInstitutionCode = fields.get("E06"); // This is "00184"

        // Extract the last two digits from the header institution code
        String extractedHeaderCode = extractLastTwoDigits(fullInstitutionCode); // This will be "84"

        logger.info(String.format("Line %d: Header institution code: '%s' (extracted: '%s')",
                lineNumber, fullInstitutionCode, extractedHeaderCode));

        // Option 1: Compare with the filename extracted code
        if (!currentInstitutionCode.equals(extractedHeaderCode)) {
            addValidationError("Line " + lineNumber + ": Institution mismatch between header and filename. " +
                    "Header extracted: " + extractedHeaderCode + ", Filename: " + currentInstitutionCode);
        }

        if (!EXPECTED_END_MARKER.equals(fields.get("E08"))) {
            addValidationError("Line " + lineNumber + ": Header end marker must be 'X'");
        }
    }

    private void safeSet(Runnable setter, String fieldCode, int lineNumber) {
        try {
            setter.run();
        } catch (Exception e) {
            addValidationError("Line " + lineNumber + ": Error setting " + fieldCode + " - " + e.getMessage());
        }
    }

    private void addDebugInfo(MClearingModel record, Map<String, String> fields, int lineNumber, String rawLine) {
        Map<String, Object> debug = new LinkedHashMap<>();
        debug.put("lineNumber", lineNumber);
        debug.put("sequence", fields.get("D02"));
        debug.put("amount", record.getMClearingMontantCompense() != null ? record.getMClearingMontantCompense().toString() : "0");
        debug.put("issuerCode", record.getXInsFinIssuerCode());
        debug.put("acquirerCode", record.getXInsFinAcquereurCode());
        debug.put("isDebit", currentInstitutionCodePadded.equals(record.getXInsFinIssuerCode()));
        debug.put("isCredit", currentInstitutionCodePadded.equals(record.getXInsFinAcquereurCode()));
        debug.put("currencyCode", fields.get("D24"));
        debug.put("endMarker", fields.get("D43"));
        debug.put("transactionType", fields.get("D03"));
        debug.put("detectedShift", lineShifts.getOrDefault(lineNumber, 0));
        debug.put("originalLength", lineActualLengths.getOrDefault(lineNumber, RECORD_LENGTH));
        debug.put("rawLinePreview", rawLine.length() > 100 ? rawLine.substring(0, 100) + "..." : rawLine);
        detailRecordsDebug.add(debug);
    }

    private void validateDetailRecord(MClearingModel record, Map<String, String> fields, int lineNumber) {
        if (!"40".equals(fields.get("D01"))) {
            addValidationError("Line " + lineNumber + ": Detail code must be 40");
        }
        // NOTE: the end-marker content check here remains as a WARNING (field-level)
        // while the hard structural check (raw length + position 500) is an ERROR above.
        String endMarker = fields.get("D43");
        if (endMarker == null || endMarker.isEmpty() || !EXPECTED_END_MARKER.equals(endMarker)) {
            addValidationWarning("Line " + lineNumber + ": End marker should be 'X'");
        }
        if (!"Y".equals(fields.get("D11"))) {
            addValidationWarning("Line " + lineNumber + ": Channel should be 'Y'");
        }
        if (!EXPECTED_CURRENCY.equals(fields.get("D24"))) {
            addValidationWarning("Line " + lineNumber + ": Currency should be 788 (TND)");
        }
    }

    private MClearingModel processTrailer(Map<String, String> fields, int lineNumber) {
        MClearingModel record = new MClearingModel();
        record.setMClearingEnrCode(fields.get("T01"));
        record.setMClearingEnrNo(fields.get("T02"));
        record.setMClearingProcessingDate(fields.get("T04"));
        record.setXInsFinDestinataireCode(fields.get("T05"));
        record.setMClearingT06Debit(parseAmount(fields.get("T06"), "3"));
        record.setMClearingT07Credit(parseAmount(fields.get("T07"), "3"));
        validateTrailerRecord(record, fields, lineNumber);
        return record;
    }

    private void validateTrailerRecord(MClearingModel record, Map<String, String> fields, int lineNumber) {
        if (!"99".equals(fields.get("T01"))) {
            addValidationError("Line " + lineNumber + ": Trailer code must be 99");
        }
        if (!EXPECTED_END_MARKER.equals(fields.get("T09"))) {
            addValidationError("Line " + lineNumber + ": Trailer end marker must be 'X'");
        }
        totalTrailerDebit = record.getMClearingT06Debit() != null ? record.getMClearingT06Debit() : BigDecimal.ZERO;
        totalTrailerCredit = record.getMClearingT07Credit() != null ? record.getMClearingT07Credit() : BigDecimal.ZERO;
    }

    private void calculatePFields(MClearingModel record) {
        String issuerCode = record.getXInsFinIssuerCode();
        String acquirerCode = record.getXInsFinAcquereurCode();
        BigDecimal settledAmount = record.getMClearingMontantCompense();
        if (settledAmount == null) settledAmount = BigDecimal.ZERO;

        boolean destIsIssuer = currentInstitutionCode.equals(issuerCode);
        boolean destIsAcquirer = currentInstitutionCode.equals(acquirerCode);

        if (destIsIssuer) {
            record.setMClearingP01Do("DO");
            record.setMClearingP02Ben("BEN");
            record.setMClearingP06Debit(settledAmount);
            record.setMClearingP07Credit(BigDecimal.ZERO);
            totalCalculatedDebit = totalCalculatedDebit.add(settledAmount);
            logger.fine("Line " + record.getMClearingEnrNo() + ": DEBIT " + settledAmount +
                    " (Issuer: " + issuerCode + " matches " + currentInstitutionCode + ")");
        } else if (destIsAcquirer) {
            record.setMClearingP01Do("DO");
            record.setMClearingP02Ben("BEN");
            record.setMClearingP06Debit(BigDecimal.ZERO);
            record.setMClearingP07Credit(settledAmount);
            totalCalculatedCredit = totalCalculatedCredit.add(settledAmount);
            logger.fine("Line " + record.getMClearingEnrNo() + ": CREDIT " + settledAmount +
                    " (Acquirer: " + acquirerCode + " matches " + currentInstitutionCode + ")");
        } else {
            logger.fine("Transaction where institution is neither issuer nor acquirer: " + record.getMClearingEnrNo() +
                    " (issuer: " + issuerCode + ", acquirer: " + acquirerCode +
                    ", our code: " + currentInstitutionCode + ")");
            record.setMClearingP01Do("N/A");
            record.setMClearingP02Ben("N/A");
            record.setMClearingP06Debit(BigDecimal.ZERO);
            record.setMClearingP07Credit(BigDecimal.ZERO);
        }
    }

    private void validateCrossRecordConsistency() {
        if (headerCount != 1) {
            addValidationError("File must contain exactly one header, found: " + headerCount);
        }
        if (trailerCount != 1) {
            addValidationError("File must contain exactly one trailer, found: " + trailerCount);
        }
        if (detailCount == 0) {
            addValidationWarning("File contains no detail records");
        }

        BigDecimal tolerance = new BigDecimal("0.01");
        if (totalTrailerDebit != null && totalCalculatedDebit != null) {
            BigDecimal diff = totalTrailerDebit.subtract(totalCalculatedDebit).abs();
            if (diff.compareTo(tolerance) > 0) {
                addValidationError(String.format("Debit mismatch. Trailer: %s, Calculated: %s, Diff: %s",
                        totalTrailerDebit, totalCalculatedDebit, diff));
            }
        }
        if (totalTrailerCredit != null && totalCalculatedCredit != null) {
            BigDecimal diff = totalTrailerCredit.subtract(totalCalculatedCredit).abs();
            if (diff.compareTo(tolerance) > 0) {
                addValidationError(String.format("Credit mismatch. Trailer: %s, Calculated: %s, Diff: %s",
                        totalTrailerCredit, totalCalculatedCredit, diff));
            }
        }
    }

    private BigDecimal parseAmount(String value, String decimalsStr) {
        if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
        try {
            String cleanValue = value.replaceAll("[^0-9]", "");
            if (cleanValue.isEmpty()) return BigDecimal.ZERO;

            int decimals = 3;
            if (decimalsStr != null && !decimalsStr.trim().isEmpty()) {
                try {
                    decimals = Integer.parseInt(decimalsStr.trim());
                } catch (NumberFormatException e) {
                    decimals = 3;
                }
            }

            if (cleanValue.length() > decimals) {
                String integerPart = cleanValue.substring(0, cleanValue.length() - decimals);
                String decimalPart = cleanValue.substring(cleanValue.length() - decimals);
                return new BigDecimal(integerPart + "." + decimalPart);
            } else {
                String paddedValue = String.format("%0" + (decimals + 1) + "d", Long.parseLong(cleanValue));
                String integerPart = paddedValue.substring(0, paddedValue.length() - decimals);
                String decimalPart = paddedValue.substring(paddedValue.length() - decimals);
                return new BigDecimal(integerPart + "." + decimalPart);
            }
        } catch (Exception e) {
            logger.warning("Error parsing amount '" + value + "': " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void addValidationError(String message) {
        validationErrors.add(message);
        logger.warning("Validation Error: " + message);
    }

    private void addValidationWarning(String message) {
        validationWarnings.add(message);
        logger.info("Validation Warning: " + message);
    }

    private String extractLastTwoDigits(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String trimmed = value.trim();
        if (trimmed.length() >= 2) {
            String lastTwo = trimmed.substring(trimmed.length() - 2);
            logger.fine("Extracted '" + lastTwo + "' from '" + value + "'");
            return lastTwo;
        }

        return trimmed;
    }

    /**
     * Validate sequence number
     * Format: 6 digits (e.g., 000001, 000002, 000003...)
     * Should increment by 1 for each record
     */
    private void validateSequenceNumber(String sequenceStr, String recordType, int lineNumber) {
        try {
            if (sequenceStr == null || sequenceStr.trim().isEmpty()) {
                String error = String.format("Line %d (%s): Sequence number is empty", lineNumber, recordType);
                sequenceErrors.add(error);
                addValidationError(error);
                return;
            }

            int actualSequence = Integer.parseInt(sequenceStr.trim());

            if (actualSequence != expectedSequenceNumber) {
                String error = String.format("Line %d (%s): Sequence number mismatch. Expected: %06d, Found: %s",
                        lineNumber, recordType, expectedSequenceNumber, sequenceStr);
                sequenceErrors.add(error);
                addValidationError(error);
            } else {
                logger.fine(String.format("Line %d (%s): Sequence %s validated successfully",
                        lineNumber, recordType, sequenceStr));
            }

            expectedSequenceNumber++;

        } catch (NumberFormatException e) {
            String error = String.format("Line %d (%s): Invalid sequence number format: %s",
                    lineNumber, recordType, sequenceStr);
            sequenceErrors.add(error);
            addValidationError(error);
        }
    }

    private void validateNotInternalTransaction(String issuerCode, String acquirerCode, int lineNumber, String sequenceNo)
            throws InternalTransactionException {
        if (issuerCode == null || acquirerCode == null) {
            return;
        }

        if (issuerCode.trim().equals(acquirerCode.trim())) {
            throw new InternalTransactionException(
                    String.format("Line %d (Seq %s): Internal transaction detected. Issuer '%s' = Acquirer '%s'. " +
                                    "Internal transactions should not be in clearing file.",
                            lineNumber, sequenceNo, issuerCode, acquirerCode));
        }
    }

    /**
     * Custom exception for internal transactions
     */
    public static class InternalTransactionException extends Exception {
        public InternalTransactionException(String message) {
            super(message);
        }
    }

    private void resetState() {
        validationErrors.clear();
        validationWarnings.clear();
        allExtractedFields.clear();
        detailRecords.clear();
        trailerRecord = null;
        detailRecordsDebug.clear();
        totalLines = 0;
        headerCount = 0;
        detailCount = 0;
        trailerCount = 0;
        sequenceErrors.clear();
        expectedSequenceNumber = 1;
        totalCalculatedDebit = BigDecimal.ZERO;
        totalCalculatedCredit = BigDecimal.ZERO;
        totalTrailerDebit = BigDecimal.ZERO;
        totalTrailerCredit = BigDecimal.ZERO;
        lineActualLengths.clear();
        lineShifts.clear();
        insFinCache.clear();
        typeOpSwitchCache.clear();
    }

    public static class ValidationResult {
        private boolean valid;
        private String fileName;
        private int totalLines;
        private int headerCount;
        private int detailCount;
        private String institutionCode;

        private int trailerCount;
        private List<String> validationErrors;
        private List<String> validationWarnings;
        private List<String> validationMessages;
        private List<Map<String, String>> extractedFields;
        private List<MClearingModel> detailRecords;
        private MClearingModel trailerRecord;
        private BigDecimal totalCalculatedDebit;
        private BigDecimal totalCalculatedCredit;
        private BigDecimal totalTrailerDebit;
        private BigDecimal totalTrailerCredit;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private List<String> sequenceErrors;

        public List<String> getSequenceErrors() { return sequenceErrors; }
        public void setSequenceErrors(List<String> sequenceErrors) { this.sequenceErrors = sequenceErrors; }

        private List<Map<String, Object>> detailRecordsDebug;

        public String getInstitutionCode() { return institutionCode; }
        public void setInstitutionCode(String institutionCode) { this.institutionCode = institutionCode; }
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public int getTotalLines() { return totalLines; }
        public void setTotalLines(int totalLines) { this.totalLines = totalLines; }
        public int getHeaderCount() { return headerCount; }
        public void setHeaderCount(int headerCount) { this.headerCount = headerCount; }
        public int getDetailCount() { return detailCount; }
        public void setDetailCount(int detailCount) { this.detailCount = detailCount; }
        public int getTrailerCount() { return trailerCount; }
        public void setTrailerCount(int trailerCount) { this.trailerCount = trailerCount; }
        public List<String> getValidationErrors() { return validationErrors; }
        public void setValidationErrors(List<String> validationErrors) { this.validationErrors = validationErrors; }
        public List<String> getValidationWarnings() { return validationWarnings; }
        public void setValidationWarnings(List<String> validationWarnings) { this.validationWarnings = validationWarnings; }
        public List<String> getValidationMessages() { return validationMessages; }
        public void setValidationMessages(List<String> validationMessages) { this.validationMessages = validationMessages; }
        public List<Map<String, String>> getExtractedFields() { return extractedFields; }
        public void setExtractedFields(List<Map<String, String>> extractedFields) { this.extractedFields = extractedFields; }
        public List<MClearingModel> getDetailRecords() { return detailRecords; }
        public void setDetailRecords(List<MClearingModel> detailRecords) { this.detailRecords = detailRecords; }
        public MClearingModel getTrailerRecord() { return trailerRecord; }
        public void setTrailerRecord(MClearingModel trailerRecord) { this.trailerRecord = trailerRecord; }
        public BigDecimal getTotalCalculatedDebit() { return totalCalculatedDebit; }
        public void setTotalCalculatedDebit(BigDecimal totalCalculatedDebit) { this.totalCalculatedDebit = totalCalculatedDebit; }
        public BigDecimal getTotalCalculatedCredit() { return totalCalculatedCredit; }
        public void setTotalCalculatedCredit(BigDecimal totalCalculatedCredit) { this.totalCalculatedCredit = totalCalculatedCredit; }
        public BigDecimal getTotalTrailerDebit() { return totalTrailerDebit; }
        public void setTotalTrailerDebit(BigDecimal totalTrailerDebit) { this.totalTrailerDebit = totalTrailerDebit; }
        public BigDecimal getTotalTrailerCredit() { return totalTrailerCredit; }
        public void setTotalTrailerCredit(BigDecimal totalTrailerCredit) { this.totalTrailerCredit = totalTrailerCredit; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public List<Map<String, Object>> getDetailRecordsDebug() { return detailRecordsDebug; }
        public void setDetailRecordsDebug(List<Map<String, Object>> detailRecordsDebug) { this.detailRecordsDebug = detailRecordsDebug; }
    }
}