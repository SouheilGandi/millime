package com.proxy.pay.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Référentiel des types de recharge téléphonique.
 *
 * Exemple :
 *   xTypeRechargeValeurUnitFace = 5,000 TND  (valeur affichée sur la carte)
 *   xTypeRechargePrixUnitAchat  = 5,500 TND  (prix d'achat InsFin chez Chifco)
 *   xTypeRechargeCommUnitHt     = 0,168 TND
 *   xTypeRechargeTvaUnit        = 0,032 TND
 *   xTypeRechargeCommUnitTtc    = 0,200 TND
 *   xTypeRechargePrixUnitVente  = 5,700 TND  (prix de vente InsFin au client final)
 */
@Entity
@Table(name = "xTypeRecharge")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TypeRechargeEntity {

    // -------------------------------------------------------------------------
    // Primary Key
    // -------------------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_xTypeRecharge")
    @SequenceGenerator(name = "seq_xTypeRecharge", sequenceName = "seq_xTypeRecharge", allocationSize = 1)
    @Column(name = "xTypeRechargeId", nullable = false)
    private Long xTypeRechargeId;

    // -------------------------------------------------------------------------
    // Foreign Keys
    // -------------------------------------------------------------------------

    /**
     * FK → xTypeOp (code opération de recharge téléphonique).
     * Contrainte d'unicité : un seul type de recharge par opération.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xTypeOpIdFk", nullable = false, unique = false,
            foreignKey = @ForeignKey(name = "fk_xTypeRecharge_typeOp"))
    @NotNull
    private TypeOpEntity xTypeOp;

    /** FK → xAgregateur */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xAgregateurIdFk", nullable = false,
            foreignKey = @ForeignKey(name = "fk_xTypeRecharge_agregateur"))
    @NotNull
    private AgregateurEntity xAgregateur;

    // -------------------------------------------------------------------------
    // Business Fields
    // -------------------------------------------------------------------------

    /** TunTel / Ooredoo / Orange */
    @Column(name = "xTypeRechargeTelecomOp", nullable = false, length = 16)
    @NotNull
    @Size(max = 16)
    private String xTypeRechargeTelecomOp;

    /** TICKET / LIGHT */
    @Column(name = "xTypeRechargeCategorie", nullable = false, length = 16)
    @NotNull
    @Size(max = 16)
    private String xTypeRechargeCategorie;

    /** Valeur faciale : 1 TND / 5 TND / 10 TND */
    @Column(name = "xTypeRechargeValeurUnitFace", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargeValeurUnitFace;

    /** Prix d'achat unitaire par l'InsFin chez Chifco */
    @Column(name = "xTypeRechargePrixUnitAchat", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargePrixUnitAchat;

    @Column(name = "xTypeRechargeCommUnitHt", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargeCommUnitHt;

    @Column(name = "xTypeRechargeTvaUnit", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargeTvaUnit;

    @Column(name = "xTypeRechargeCommUnitTtc", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargeCommUnitTtc;

    /** Prix de vente unitaire de l'InsFin au client final */
    @Column(name = "xTypeRechargePrixUnitVente", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal xTypeRechargePrixUnitVente;

    /** FK → xDevise (code devise numérique, ex: 788 pour TND) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xDeviseIdFk", referencedColumnName = "xDeviseId ", nullable = false,
            foreignKey = @ForeignKey(name = "fk_xTypeRecharge_devise"))
    @NotNull
    private DeviseEntity xDevise;

    // -------------------------------------------------------------------------
    // Audit Fields
    // -------------------------------------------------------------------------

    @Column(name = "sysUser", length = 32)
    @Size(max = 32)
    private String sysUser;

    @Column(name = "sysAction", length = 32)
    @Size(max = 32)
    private String sysAction;

    @Column(name = "sysAdresseIp", length = 32)
    @Size(max = 32)
    private String sysAdresseIp;

    @Column(name = "sysDate")
    private LocalDateTime sysDate;
}