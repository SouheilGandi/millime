package com.proxy.pay.controllers;

import com.proxy.pay.entities.MFileEntity;
import com.proxy.pay.repositories.MFileRepository;
import com.proxy.pay.services.MClearingComparisonService;
import com.proxy.pay.utils.MClearingFileParser;
import com.proxy.pay.models.MClearingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/mclearing")
public class MClearingController {

    private static final Logger logger = Logger.getLogger(MClearingController.class.getName());

    @Autowired
    private MClearingFileParser parser;

    @Autowired
    private MClearingComparisonService comparisonService;
    @Autowired
    private MFileRepository mFileRepository;
    /**
     * Complete workflow: Parse clearing file → Compare with zTrans → Save to database
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processClearingFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Step 1: Save uploaded file temporarily
            String fileName = file.getOriginalFilename();
            File tempFile = File.createTempFile("clearing_", ".txt");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(file.getBytes());
            }

            logger.info("Processing clearing file: " + fileName);

            // Step 2: Parse the clearing file
            MClearingFileParser.ValidationResult parseResult = parser.parseAndValidateFile(tempFile.getAbsolutePath(),file.getOriginalFilename());

            response.put("fileName", fileName);
            response.put("totalLines", parseResult.getTotalLines());
            response.put("headerCount", parseResult.getHeaderCount());
            response.put("detailCount", parseResult.getDetailCount());
            response.put("trailerCount", parseResult.getTrailerCount());
            response.put("parseValid", parseResult.isValid());
            response.put("parseErrors", parseResult.getValidationErrors());
            response.put("parseWarnings", parseResult.getValidationWarnings());

            // Amounts from parsing
            response.put("calculatedDebit", parseResult.getTotalCalculatedDebit());
            response.put("calculatedCredit", parseResult.getTotalCalculatedCredit());
            response.put("trailerDebit", parseResult.getTotalTrailerDebit());
            response.put("trailerCredit", parseResult.getTotalTrailerCredit());

            // Check if parsing was successful
            if (!parseResult.isValid()) {
                response.put("status", "PARSE_FAILED");
                response.put("message", "File parsing failed with errors");
                tempFile.delete();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            List<MClearingModel> detailRecords = parseResult.getDetailRecords();
            if (detailRecords == null || detailRecords.isEmpty()) {
                response.put("status", "NO_RECORDS");
                response.put("message", "No detail records found in file");
                tempFile.delete();
                return ResponseEntity.ok(response);
            }

            // Step 3: Compare with zTrans and save
            MClearingComparisonService.ComparisonResult comparisonResult =
                    comparisonService.compareAndSave(detailRecords, fileName,   parseResult.getTotalCalculatedDebit(),
                            parseResult.getTotalCalculatedCredit());

            // Add comparison results
            response.put("totalRecords", comparisonResult.getTotalClearingRecords());
            response.put("matchedCount", comparisonResult.getMatchedCount());
            response.put("unmatchedCount", comparisonResult.getUnmatchedCount());
            response.put("errorCount", comparisonResult.getErrorCount());
            response.put("matchRate", String.format("%.2f%%", comparisonResult.getMatchRate()));
            response.put("comparisonErrors", comparisonResult.getErrors());

            // Step 4: Final status
            response.put("status", "SUCCESS");
            response.put("message", String.format(
                    "Successfully processed %d records: %d matched, %d unmatched",
                    comparisonResult.getTotalClearingRecords(),
                    comparisonResult.getMatchedCount(),
                    comparisonResult.getUnmatchedCount()
            ));
            response.put("timestamp", LocalDateTime.now());

            // Clean up
            tempFile.delete();

            logger.info(String.format("Clearing file processed: %d total, %d matched, %d unmatched",
                    comparisonResult.getTotalClearingRecords(),
                    comparisonResult.getMatchedCount(),
                    comparisonResult.getUnmatchedCount()));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.severe("Error processing clearing file: " + e.getMessage());
            e.printStackTrace();
            response.put("status", "ERROR");
            response.put("message", "Error processing file: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Parse only (without saving to database)
     */
    @PostMapping("/parse-only")
    public ResponseEntity<MClearingFileParser.ValidationResult> parseOnly(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            File tempFile = File.createTempFile("clearing_", ".txt");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(file.getBytes());
            }

            MClearingFileParser.ValidationResult result = parser.parseAndValidateFile(tempFile.getAbsolutePath(),file.getOriginalFilename());
            tempFile.delete();

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            logger.severe("Error parsing file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get statistics about processed clearing files
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        // This would query the database for statistics
        Map<String, Object> stats = new HashMap<>();
        // Add implementation based on your needs
        return ResponseEntity.ok(stats);
    }


    @GetMapping("/files")
    public ResponseEntity<List<MFileEntity>> getAllMFiles() {
        return ResponseEntity.ok(mFileRepository.findAll());
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<MFileEntity> getMFileById(@PathVariable Long id) {
        return mFileRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
