package com.proxy.pay.controllers;

import com.proxy.pay.models.MClearingModel;
import com.proxy.pay.utils.MClearingFileParser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/file-validator")
@CrossOrigin(origins = "*")
public class CompensationFileValidationController {

    private static final Logger logger = Logger.getLogger(CompensationFileValidationController.class.getName());
    private final MClearingFileParser fileParser;
    private static final String UPLOAD_DIR = "uploads/";

    public CompensationFileValidationController(MClearingFileParser fileParser) {
        this.fileParser = fileParser;
        new File(UPLOAD_DIR).mkdirs();
    }

    @PostMapping("/validate-and-display")
    public ResponseEntity<Map<String, Object>> validateAndDisplay(@RequestParam("file") MultipartFile file) {
        try {
            logger.info("Validating file: " + file.getOriginalFilename());

            // Save temp file
            String tempFilePath = UPLOAD_DIR + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path tempPath = Paths.get(tempFilePath);
            try (InputStream is = file.getInputStream(); FileOutputStream os = new FileOutputStream(tempFilePath)) {
                byte[] buffer = new byte[1024];
                int read;
                while ((read = is.read(buffer)) != -1) os.write(buffer, 0, read);
            }

            // Parse & validate
            MClearingFileParser.ValidationResult result = fileParser.parseAndValidateFile(tempFilePath,file.getOriginalFilename());
            Files.deleteIfExists(tempPath);

            // Build response
            Map<String, Object> response = buildResponse(result);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.severe("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }
//
//    @GetMapping("/test-sample")
//    public ResponseEntity<Map<String, Object>> testSample() {
//        try {
//            MClearingFileParser.ValidationResult result =
//                    fileParser.parseAndValidateFile("Fichier-Comp-MPai-BNA-CPMPAY03.txt");
//            return ResponseEntity.ok(buildResponse(result));
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
//        }
//    }

    // --------------------------------------------------------------
    //  Build the comprehensive response – NO CASTING, safe conversion
    // --------------------------------------------------------------
    private Map<String, Object> buildResponse(MClearingFileParser.ValidationResult result) {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("validationStatus", result.isValid() ? "PASSED" : "FAILED");
        response.put("fileName", result.getFileName());
        response.put("parsingTime", formatDuration(result.getStartTime(), result.getEndTime()));
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Statistics
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalLines", result.getTotalLines());
        stats.put("headerRecords", result.getHeaderCount());
        stats.put("detailRecords", result.getDetailCount());
        stats.put("trailerRecords", result.getTrailerCount());
        stats.put("valid", result.isValid());
        response.put("statistics", stats);

        // Amounts – use safe formatting
        Map<String, Object> amounts = new LinkedHashMap<>();
        amounts.put("calculatedDebit", safeFormatAmount(result.getTotalCalculatedDebit()));
        amounts.put("calculatedCredit", safeFormatAmount(result.getTotalCalculatedCredit()));
        amounts.put("trailerDebit", safeFormatAmount(result.getTotalTrailerDebit()));
        amounts.put("trailerCredit", safeFormatAmount(result.getTotalTrailerCredit()));
        amounts.put("amountsMatch", isAmountsMatch(result));
        response.put("amountSummary", amounts);

        // Validation messages
        Map<String, Object> validation = new LinkedHashMap<>();
        validation.put("errors", result.getValidationErrors() != null ? result.getValidationErrors().size() : 0);
        validation.put("warnings", result.getValidationWarnings() != null ? result.getValidationWarnings().size() : 0);
        validation.put("errorList", result.getValidationErrors());
        validation.put("warningList", result.getValidationWarnings());
        response.put("validation", validation);

        // --- FULL LISTS (not just samples) ---
        // All extracted fields
        if (result.getExtractedFields() != null) {
            List<Map<String, Object>> allExtracted = new ArrayList<>();
            for (Map<String, String> fields : result.getExtractedFields()) {
                allExtracted.add(buildExtractedFieldMap(fields));
            }
            response.put("extractedFields", allExtracted);
            response.put("totalExtractedLines", allExtracted.size());
        }

        // All detail records
        if (result.getDetailRecords() != null) {
            List<Map<String, Object>> allDetails = new ArrayList<>();
            for (MClearingModel record : result.getDetailRecords()) {
                allDetails.add(convertDetailRecordToMap(record));
            }
            response.put("detailRecords", allDetails);
            response.put("totalDetailRecords", allDetails.size());
        }

        // All debug info
        if (result.getDetailRecordsDebug() != null) {
            response.put("detailRecordsDebug", result.getDetailRecordsDebug());
        }

        // Keep samples for compatibility (optional)
        if (result.getExtractedFields() != null && !result.getExtractedFields().isEmpty()) {
            List<Map<String, Object>> sample = new ArrayList<>();
            for (int i = 0; i < Math.min(3, result.getExtractedFields().size()); i++) {
                sample.add(buildExtractedFieldMap(result.getExtractedFields().get(i)));
            }
            response.put("sampleExtractedFields", sample);
        }

        if (result.getDetailRecords() != null && !result.getDetailRecords().isEmpty()) {
            List<Map<String, Object>> sample = new ArrayList<>();
            for (int i = 0; i < Math.min(3, result.getDetailRecords().size()); i++) {
                sample.add(convertDetailRecordToMap(result.getDetailRecords().get(i)));
            }
            response.put("sampleDetailRecords", sample);
        }

        // Transaction type summary
        if (result.getDetailRecords() != null) {
            response.put("transactionTypeSummary", buildTransactionSummary(result.getDetailRecords()));
        }

        return response;
    }

    // --------------------------------------------------------------
    //  Convert a single detail record → map – **NO CASTING**
    // --------------------------------------------------------------
    private Map<String, Object> convertDetailRecordToMap(MClearingModel record) {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("sequenceNumber", record.getMClearingEnrNo());
        map.put("transactionType", record.getXTypeOpSwitchPaiClearingCode() +
                " (" + translateTransactionType(record.getXTypeOpSwitchPaiClearingCode()) + ")");
        map.put("processingDate", formatDate(record.getMClearingProcessingDate()));
        map.put("transactionDate", formatDate(record.getMClearingTransDate()));

        // ✅ SAFE AMOUNT – use safeFormatAmount()
        map.put("amount", safeFormatAmount(record.getMClearingMontantCompense()));
        map.put("currency", record.getXDeviseCodeNum());
        map.put("authorizedAmount", safeFormatAmount(record.getMClearingMontant()));

        map.put("issuerWallet", abbreviate(record.getMClearingIssuerWalletNo(), 10));
        map.put("receiverWallet", abbreviate(record.getMClearingReceiverWalletNo(), 10));
        map.put("issuerInstitution", record.getXInsFinIssuerCode());
        map.put("acquirerInstitution", record.getXInsFinAcquereurCode());

        map.put("merchantName", record.getMClearingMerchantNom());
        map.put("merchantCity", record.getMClearingMerchantVille());
        map.put("merchantMCC", record.getMClearingMerchantMcc());

        map.put("doBen", record.getMClearingP01Do() + "/" + record.getMClearingP02Ben());
        map.put("debit", safeFormatAmount(record.getMClearingP06Debit()));
        map.put("credit", safeFormatAmount(record.getMClearingP07Credit()));

        return map;
    }

    // --------------------------------------------------------------
    //  Safe amount formatter – works with ANY type, never casts
    // --------------------------------------------------------------
    private String safeFormatAmount(Object amount) {
        if (amount == null) return "0.000";
        BigDecimal bd;
        if (amount instanceof BigDecimal) {
            bd = (BigDecimal) amount;
        } else if (amount instanceof String) {
            try {
                bd = new BigDecimal((String) amount);
            } catch (NumberFormatException e) {
                bd = BigDecimal.ZERO;
            }
        } else if (amount instanceof Number) {
            bd = BigDecimal.valueOf(((Number) amount).doubleValue());
        } else {
            bd = BigDecimal.ZERO;
        }
        return String.format("%,.3f", bd);
    }

    // --------------------------------------------------------------
    //  Helper methods
    // --------------------------------------------------------------
    private Map<String, Object> buildExtractedFieldMap(Map<String, String> fields) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("lineNumber", fields.get("LineNumber"));
        map.put("recordType", fields.get("RecordType"));

        Map<String, String> extracted = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            String key = entry.getKey();
            if (!key.equals("LineNumber") && !key.equals("RecordType") && !key.endsWith("_Desc")) {
                String desc = fields.get(key + "_Desc");
                extracted.put(key + (desc != null ? " (" + desc + ")" : ""), entry.getValue());
            }
        }
        map.put("fields", extracted);
        return map;
    }

    private Map<String, Map<String, Object>> buildTransactionSummary(List<MClearingModel> records) {
        Map<String, Map<String, Object>> summary = new LinkedHashMap<>();
        for (MClearingModel rec : records) {
            String type = rec.getXTypeOpSwitchPaiClearingCode();
            Map<String, Object> data = summary.computeIfAbsent(type, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("count", 0);
                m.put("totalAmount", BigDecimal.ZERO);
                m.put("description", translateTransactionType(type));
                return m;
            });
            data.put("count", (Integer) data.get("count") + 1);
            BigDecimal total = (BigDecimal) data.get("totalAmount");
            if (rec.getMClearingMontantCompense() != null) {
                data.put("totalAmount", total.add(rec.getMClearingMontantCompense()));
            }
        }
        // Format totalAmount as string
        for (Map<String, Object> data : summary.values()) {
            data.put("totalAmount", safeFormatAmount(data.get("totalAmount")));
        }
        return summary;
    }

    private boolean isAmountsMatch(MClearingFileParser.ValidationResult result) {
        BigDecimal calcDebit = result.getTotalCalculatedDebit();
        BigDecimal trailDebit = result.getTotalTrailerDebit();
        BigDecimal calcCredit = result.getTotalCalculatedCredit();
        BigDecimal trailCredit = result.getTotalTrailerCredit();
        return (calcDebit != null && trailDebit != null && calcDebit.compareTo(trailDebit) == 0) &&
                (calcCredit != null && trailCredit != null && calcCredit.compareTo(trailCredit) == 0);
    }

    private String formatDuration(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return "N/A";
        return Duration.between(start, end).toMillis() + "ms";
    }

    private String formatDate(String date) {
        if (date == null || date.length() != 6) return date;
        try {
            return date.substring(0, 2) + "/" + date.substring(2, 4) + "/" + date.substring(4, 6);
        } catch (Exception e) {
            return date;
        }
    }

    private String abbreviate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String translateTransactionType(String code) {
        if (code == null) return "Inconnu";
        switch (code) {
            case "01": return "Achat/Paiement";
            case "02": return "Cash out Agence";
            case "03": return "Annulation";
            case "04": return "Retrait ATM";
            case "05": return "Cash in";
            case "06": return "Transfert fonds";
            case "07": return "Paiement facture";
            case "11": return "Charge Back Achat";
            case "14": return "Charge Back Retrait ATM";
            case "16": return "Charge Back Transfert";
            default: return "Inconnu";
        }
    }
}