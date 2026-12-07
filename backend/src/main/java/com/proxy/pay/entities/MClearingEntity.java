package com.proxy.pay.entities;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MClearing entity - stores parsed clearing file records
 * Maps to m_clearing table
 */
@Data
@Entity
@Table(name = "mClearing")
public class MClearingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mClearingId")
    private Long mClearingId;

    // ===== File Header Fields (F02-F05) =====
    @Column(name = "xSwitchPaiCode", length = 8)
    private String xSwitchPaiCode; // F02: "SMT"

    @Column(name = "xInsFinDestinataireCode", length = 5)
    private String xInsFinDestinataireCode; // F03: E06

    @Column(name = "mClearingFileName", length = 255)
    private String mClearingFileName; // F04

    @Column(name = "mClearingProcessingDate", length = 6)
    private String mClearingProcessingDate; // F05

    // ===== zTrans Reference Fields (I01-I02) =====
    @Column(name = "zTransRef", length = 60)
    private String zTransRef; // I01: Matched transaction reference

    @Column(name = "xStatutTrans", length = 20)
    private String xStatutTrans; // I02: "Apuré" or "Non apuré"

    @Column(name = "matched")
    private Boolean matched; // Match status flag

    // ===== Detail Record Fields (D01-D43) =====
    @Column(name = "mClearingEnrCode", length = 2)
    private String mClearingEnrCode; // D01

    @Column(name = "mClearingEnrNo", length = 6)
    private String mClearingEnrNo; // D02

    @Column(name = "xTypeOpSwitchPaiClearingCode", length = 2)
    private String xTypeOpSwitchPaiClearingCode; // D03

    @Column(name = "mClearingDate", length = 6)
    private String mClearingDate; // D04

    @Column(name = "mClearingMerchantIdent", length = 99)
    private String mClearingMerchantIdent; // D05

    // Receiver Info (D06-D10)
    @Column(name = "mClearingReceiverWalletNo", length = 19)
    private String mClearingReceiverWalletNo; // D06

    @Column(name = "mClearingReceiverWalletExpiryDate", length = 4)
    private String mClearingReceiverWalletExpiryDate; // D07

    @Column(name = "mClearingReceiverMobileNo", length = 8)
    private String mClearingReceiverMobileNo; // D08

    @Column(name = "mClearingReceiverPieceIdentTypeCode", length = 2)
    private String mClearingReceiverPieceIdentTypeCode; // D09

    @Column(name = "mClearingReceiverPieceIdentNo", length = 30)
    private String mClearingReceiverPieceIdentNo; // D10

    // Transaction Info (D11-D12)
    @Column(name = "mClearingTransCanalCode", length = 1)
    private String mClearingTransCanalCode; // D11

    @Column(name = "mClearingTransSwitchRef", length = 30)
    private String mClearingTransSwitchRef; // D12 (KEY)

    // Issuer Info (D13-D18)
    @Column(name = "mClearingIssuerWalletNo", length = 19)
    private String mClearingIssuerWalletNo; // D13

    @Column(name = "mClearingIssuerRib", length = 24)
    private String mClearingIssuerRib; // D14

    @Column(name = "mClearingIssuerWalletExpiryDate", length = 4)
    private String mClearingIssuerWalletExpiryDate; // D15

    @Column(name = "mClearingIssuerMobileNo", length = 8)
    private String mClearingIssuerMobileNo; // D16 (KEY)

    @Column(name = "mClearingIssuerPieceIdentTypeCode", length = 2)
    private String mClearingIssuerPieceIdentTypeCode; // D17

    @Column(name = "mClearingIssuerPieceIdentNo", length = 30)
    private String mClearingIssuerPieceIdentNo; // D18

    // Acquirer Info (D19-D20)
    @Column(name = "mClearingInsFinAcquereurRef", length = 23)
    private String mClearingInsFinAcquereurRef; // D19

    @Column(name = "mClearingInsFinAcquereurRpr", length = 6)
    private String mClearingInsFinAcquereurRpr; // D20

    // Transaction Details (D21-D30)
    @Column(name = "mClearingTransDate", length = 6)
    private String mClearingTransDate; // D21 (KEY)

    @Column(name = "mClearingInsFinEmetteurPpr", length = 6)
    private String mClearingInsFinEmetteurPpr; // D22

    @Column(name = "mClearingMontant", precision = 12, scale = 3)
    private BigDecimal mClearingMontant; // D23

    @Column(name = "xDeviseCodeNum", length = 3)
    private String xDeviseCodeNum; // D24

    @Column(name = "mClearingDeviseNbrDec")
    private Integer mClearingDeviseNbrDec; // D25

    @Column(name = "mClearingMontantCompense", precision = 12, scale = 3)
    private BigDecimal mClearingMontantCompense; // D26 (KEY)

    @Column(name = "mClearingMontantInterchange", precision = 12, scale = 3)
    private BigDecimal mClearingMontantInterchange; // D27

    @Column(name = "mClearingMontantInterchangeTva", precision = 12, scale = 3)
    private BigDecimal mClearingMontantInterchangeTva; // D28

    @Column(name = "mClearingMontantInterchangeHt", precision = 12, scale = 3)
    private BigDecimal mClearingMontantInterchangeHt; // D29

    @Column(name = "mClearingMontantInterchangeTtc", precision = 12, scale = 3)
    private BigDecimal mClearingMontantInterchangeTtc; // D30

    // Institution Codes (D31-D32)
    @Column(name = "xInsFinIssuerCode", length = 5)
    private String xInsFinIssuerCode; // D31 (KEY)

    @Column(name = "xInsFinAcquereurCode", length = 5)
    private String xInsFinAcquereurCode; // D32 (KEY)

    // Merchant Info (D33-D39)
    @Column(name = "mClearingMerchantMcc", length = 4)
    private String mClearingMerchantMcc; // D33

    @Column(name = "mClearingCardSystemCode", length = 1)
    private String mClearingCardSystemCode; // D35

    @Column(name = "mClearingMerchantDevice", length = 1)
    private String mClearingMerchantDevice; // D36

    @Column(name = "mClearingTransTypeCode", length = 2)
    private String mClearingTransTypeCode; // D37

    @Column(name = "mClearingMerchantVille", length = 15)
    private String mClearingMerchantVille; // D38

    @Column(name = "mClearingMerchantNom", length = 25)
    private String mClearingMerchantNom; // D39

    // Additional Fields (D40-D43)
    @Column(name = "mClearingIndicPres2", length = 1)
    private String mClearingIndicPres2; // D40

    @Column(name = "mClearingChargeBackMotifPres2", length = 2)
    private String mClearingChargeBackMotifPres2; // D41

    @Column(name = "mClearingFactureRef", length = 24)
    private String mClearingFactureRef; // D42

    @Column(name = "mClearingEnrDetailEndFlag", length = 1)
    private String mClearingEnrDetailEndFlag; // D43

    // ===== Calculated P Fields =====
    @Column(name = "mClearingP01Do", length = 3)
    private String mClearingP01Do; // P01

    @Column(name = "mClearingP02Ben", length = 3)
    private String mClearingP02Ben; // P02

    @Column(name = "mClearingP06Debit", precision = 12, scale = 3)
    private BigDecimal mClearingP06Debit; // P06

    @Column(name = "mClearingP07Credit", precision = 12, scale = 3)
    private BigDecimal mClearingP07Credit; // P07

    // ===== Trailer T Fields =====
    @Column(name = "mClearingT06Debit", precision = 12, scale = 3)
    private BigDecimal mClearingT06Debit; // T06

    @Column(name = "mClearingT07Credit", precision = 12, scale = 3)
    private BigDecimal mClearingT07Credit; // T07

    // ===== Audit Fields =====
    @Column(name = "SysUser", length = 32)
    private String SysUser;

    @Column(name = "SysAction", length = 32)
    private String SysAction;

    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;

    @Column(name = "SysDate")
    private LocalDateTime SysDate;

    @PrePersist
    protected void onCreate() {
        SysDate = LocalDateTime.now();
        if (SysAction == null) {
            SysAction = "INSERT";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        SysDate = LocalDateTime.now();
        if (SysAction == null) {
            SysAction = "UPDATE";
        }
    }
}