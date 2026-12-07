package com.proxy.pay.entities;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "m_file")
public class MFileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "m_file_id")
    private Long id;

    @Column(name = "m_file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "m_institution_code", length = 2)
    private String institutionCode;

    @Column(name = "m_valid")
    private boolean valid;

    @Column(name = "m_total_lines")
    private int totalLines;

    @Column(name = "m_header_count")
    private int headerCount;

    @Column(name = "m_detail_count")
    private int detailCount;

    @Column(name = "m_trailer_count")
    private int trailerCount;

    @Column(name = "m_total_calculated_debit", precision = 19, scale = 3)
    private BigDecimal totalCalculatedDebit;

    @Column(name = "m_total_calculated_credit", precision = 19, scale = 3)
    private BigDecimal totalCalculatedCredit;

    @Column(name = "m_total_trailer_debit", precision = 19, scale = 3)
    private BigDecimal totalTrailerDebit;

    @Column(name = "m_total_trailer_credit", precision = 19, scale = 3)
    private BigDecimal totalTrailerCredit;

    @Column(name = "m_start_time")
    private LocalDateTime startTime;

    @Column(name = "m_end_time")
    private LocalDateTime endTime;

    @Column(name = "m_processing_duration_ms")
    private Long processingDurationMs;

    @Column(name = "m_created_at")
    private LocalDateTime createdAt;

    @Column(name = "m_updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "m_status", length = 20)
    private String status; // SUCCESS, FAILED, PARTIAL

    // Store validation errors as JSON or simple concatenated string
    @Column(name = "m_validation_errors", length = 4000)
    private String validationErrors;

    @Column(name = "m_validation_warnings", length = 2000)
    private String validationWarnings;

    @Column(name = "m_sequence_errors", length = 2000)
    private String sequenceErrors;

    @Column(name = "m_validation_messages", length = 2000)
    private String validationMessages;



    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startTime != null && endTime != null) {
            processingDurationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (startTime != null && endTime != null) {
            processingDurationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }

    // Helper methods to convert lists to strings
    public void setValidationErrorsList(List<String> errors) {
        this.validationErrors = errors != null ? String.join("||", errors) : null;
    }

    public List<String> getValidationErrorsList() {
        return validationErrors != null ? List.of(validationErrors.split("\\|\\|")) : new ArrayList<>();
    }

    public void setValidationWarningsList(List<String> warnings) {
        this.validationWarnings = warnings != null ? String.join("||", warnings) : null;
    }

    public List<String> getValidationWarningsList() {
        return validationWarnings != null ? List.of(validationWarnings.split("\\|\\|")) : new ArrayList<>();
    }

    public void setSequenceErrorsList(List<String> errors) {
        this.sequenceErrors = errors != null ? String.join("||", errors) : null;
    }

    public List<String> getSequenceErrorsList() {
        return sequenceErrors != null ? List.of(sequenceErrors.split("\\|\\|")) : new ArrayList<>();
    }

    public void setValidationMessagesList(List<String> messages) {
        this.validationMessages = messages != null ? String.join("||", messages) : null;
    }

    public List<String> getValidationMessagesList() {
        return validationMessages != null ? List.of(validationMessages.split("\\|\\|")) : new ArrayList<>();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getInstitutionCode() { return institutionCode; }
    public void setInstitutionCode(String institutionCode) { this.institutionCode = institutionCode; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int totalLines) { this.totalLines = totalLines; }

    public int getHeaderCount() { return headerCount; }
    public void setHeaderCount(int headerCount) { this.headerCount = headerCount; }

    public int getDetailCount() { return detailCount; }
    public void setDetailCount(int detailCount) { this.detailCount = detailCount; }

    public int getTrailerCount() { return trailerCount; }
    public void setTrailerCount(int trailerCount) { this.trailerCount = trailerCount; }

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

    public Long getProcessingDurationMs() { return processingDurationMs; }
    public void setProcessingDurationMs(Long processingDurationMs) { this.processingDurationMs = processingDurationMs; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getValidationErrors() { return validationErrors; }
    public void setValidationErrors(String validationErrors) { this.validationErrors = validationErrors; }

    public String getValidationWarnings() { return validationWarnings; }
    public void setValidationWarnings(String validationWarnings) { this.validationWarnings = validationWarnings; }

    public String getSequenceErrors() { return sequenceErrors; }
    public void setSequenceErrors(String sequenceErrors) { this.sequenceErrors = sequenceErrors; }

    public String getValidationMessages() { return validationMessages; }
    public void setValidationMessages(String validationMessages) { this.validationMessages = validationMessages; }


}
