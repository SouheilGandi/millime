package com.proxy.pay.models;


import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MClearingModel {

    // ===== Fields from File Header (01 record) =====
    // These will be populated from header and reused for all detail records

    private Long mClearingId;                       // PK (will be auto-generated)
    private String xSwitchPaiCode = "SMT";          // F02: Switch code (constant)
    private String xInsFinDestinataireCode;         // F03: E06 = institution code (00103 for BNA)
    private String mClearingFileName;               // F04: File name
    private String mClearingProcessingDate;         // F05: E04 = D04 = T04 (DDMMYY)

    // ===== Fields from zTrans reference (to be linked later) =====
    private String zTransRef;                       // I01: Transaction reference from zTrans
    private String xStatutTrans;                    // I02: Transaction status (Apuré/non apuré)

    // ===== Fields from Detail Record (40 record) =====
    private String mClearingEnrCode;                // D01: Record code (40 for detail)
    private String mClearingEnrNo;                  // D02: Sequence number
    private String xTypeOpSwitchPaiClearingCode;    // D03: Transaction type code (01, 02, ...)
    private String mClearingDate;                   // D04: Processing date (same as F05)
    private String mClearingMerchantIdent;          // D05: Merchant identification
    private String mClearingReceiverWalletNo;       // D06: Receiver wallet number
    private String mClearingReceiverWalletExpiryDate; // D07: Receiver wallet expiry (MMYY)
    private String mClearingReceiverMobileNo;       // D08: Receiver mobile number
    private String mClearingReceiverPieceIdentTypeCode; // D09: Receiver ID type
    private String mClearingReceiverPieceIdentNo;   // D10: Receiver ID number
    private String mClearingTransCanalCode;         // D11: Transaction channel (Y)
    private String mClearingTransSwitchRef;         // D12: Switch transaction reference
    private String mClearingIssuerWalletNo;         // D13: Issuer wallet number
    private String mClearingIssuerRib;              // D14: Issuer RIB
    private String mClearingIssuerWalletExpiryDate; // D15: Issuer wallet expiry (MMYY)
    private String mClearingIssuerMobileNo;         // D16: Issuer mobile number
    private String mClearingIssuerPieceIdentTypeCode; // D17: Issuer ID type
    private String mClearingIssuerPieceIdentNo;     // D18: Issuer ID number
    private String mClearingInsFinAcquereurRef;     // D19: Acquirer reference
    private String mClearingInsFinAcquereurRpr;     // D20: Acquirer RPR/Invoice number
    private String mClearingTransDate;              // D21: Transaction date (DDMMYY)
    private String mClearingInsFinEmetteurPpr;      // D22: Issuer PPR
    private BigDecimal mClearingMontant;            // D23: Authorized amount
    private String xDeviseCodeNum;                  // D24: Currency code (788)
    private Integer mClearingDeviseNbrDec;          // D25: Number of decimals (3)
    private BigDecimal mClearingMontantCompense;    // D26: Settled amount
    private BigDecimal mClearingMontantInterchange; // D27: Interchange fee
    private BigDecimal mClearingMontantInterchangeTva; // D28: Interchange VAT
    private BigDecimal mClearingMontantInterchangeHt;  // D29: Interchange HT
    private BigDecimal mClearingMontantInterchangeTtc; // D30: Interchange TTC
    private String xInsFinIssuerCode;               // D31: Issuer institution code
    private String xInsFinAcquereurCode;            // D32: Acquirer institution code
    private String mClearingMerchantMcc;            // D33: Merchant category code
    // Note: D34 is same as D11 (mClearingTransCanalCode)
    private String mClearingCardSystemCode;         // D35: Card system code (1:CIBT, 2:VISA, 3:MCD, 9:Wallet)
    private String mClearingMerchantDevice;         // D36: Merchant device
    private String mClearingTransTypeCode;          // D37: Transaction type code (Y04, Y08, etc.)
    private String mClearingMerchantVille;          // D38: Merchant city
    private String mClearingMerchantNom;            // D39: Merchant name
    private String mClearingIndicPres2;             // D40: Second presentation indicator
    private String mClearingChargeBackMotifPres2;   // D41: Charge back reason
    private String mClearingFactureRef;             // D42: Invoice reference
    private String mClearingEnrDetailEndFlag;       // D43: End marker (X)

    // ===== Calculated Fields (P fields) =====
    // These will be calculated during processing
    private String mClearingP01Do;                  // P01: DO identification
    private String mClearingP02Ben;                 // P02: BEN identification
    private BigDecimal mClearingP06Debit;           // P06: Calculated debit total
    private BigDecimal mClearingP07Credit;          // P07: Calculated credit total

    // ===== Trailer Fields (T fields) =====
    // These will be populated from trailer record (99)
    private BigDecimal mClearingT06Debit;           // T06: Total debit from trailer
    private BigDecimal mClearingT07Credit;          // T07: Total credit from trailer

    // ===== Additional Fields =====
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor
    public MClearingModel() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
