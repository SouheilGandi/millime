package com.proxy.pay.entities;




import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Vente de tickets de recharge au client final.
 *
 * zRechargeClientPlageTicket (255 car.) :
 *   Jusqu'à 5 occurrences séparées par '/'.
 *   Chaque occurrence = [Serie 12 car.] + [Carte 14 car.] + [Expire AAAAMMJJ]  → 51 car.
 *
 * Contrainte d'unicité : (TelecomOp, No serie, No Ticket)
 */
@Entity
@Table(name = "zRechargeClient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RechargeClientEntity {

    // -------------------------------------------------------------------------
    // Primary Key
    // -------------------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_zRechargeClient")
    @SequenceGenerator(name = "seq_zRechargeClient", sequenceName = "seq_zRechargeClient", allocationSize = 1)
    @Column(name = "zRechargeClientId", nullable = false)
    private Long zRechargeClientId;

    // -------------------------------------------------------------------------
    // Foreign Keys
    // -------------------------------------------------------------------------

    /**
     * FK → XTypeRecharge.
     * Identification du type de recharge téléphonique.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xTypeRechargeIdFk", nullable = false,
            foreignKey = @ForeignKey(name = "fk_zRechargeClient_typeRecharge"))
    @NotNull
    private TypeRechargeEntity xTypeRecharge;

    /** FK → xAgence (optional — présent si canal = Agence) */
    @Column(name = "xAgenceIdFk")
    private Long xAgenceIdFk;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zRechargeInsFinIdFk")
    private RechargeInsFinEntity batch;
    /** FK → yAgentPai (optional — présent si canal = Agent) */
    @Column(name = "yAgentPaiIdFk")
    private Long yAgentPaiIdFk;

    /** FK → yWallet (optional — présent si canal = Mobile) */
    @Column(name = "yWalletIdFk")
    private Long yWalletIdFk;

    // -------------------------------------------------------------------------
    // Business Fields
    // -------------------------------------------------------------------------

    @Column(name = "zRechargeClientRef", nullable = false, length = 30, unique = true)
    @NotNull
    @Size(max = 30)
    private String zRechargeClientRef;

    /** Date au format AAAAMMJJ */
    @Column(name = "zRechargeClientDate", nullable = false, length = 8)
    @NotNull
    @Size(max = 8)
    private String zRechargeClientDate;

    /** Mobile / Agence / Agent */
    @Column(name = "zRechargeClientCanal", nullable = false, length = 16)
    @NotNull
    @Size(max = 16)
    private String zRechargeClientCanal;

    @Column(name = "zRechargeClientNoAppel", nullable = false, length = 13)
    @NotNull
    @Size(max = 13)
    private String zRechargeClientNoAppel;

    /**
     * Nombre de tickets vendus au client.
     * Contrainte métier : 1 <= zRechargeClientNbrTicket <= 5
     */
    @Column(name = "zRechargeClientNbrTicket", nullable = false, precision = 19, scale = 0)
    @NotNull
    @DecimalMin(value = "1", message = "Le nombre de tickets doit être au moins 1")
    @DecimalMax(value = "5", message = "Le nombre de tickets ne peut pas dépasser 5")
    private BigDecimal zRechargeClientNbrTicket;

    /**
     * Plage de tickets (max 255 caractères).
     * Jusqu'à 5 occurrences séparées par '/'.
     * Chaque occurrence = [Serie 12 car.] + [Carte 14 car.] + [Expire AAAAMMJJ] = 51 car.
     */
    @Column(name = "zRechargeClientPlageTicket", nullable = false, length = 255)
    @NotNull
    @Size(max = 255)
    private String zRechargeClientPlageTicket;

    @Column(name = "zRechargeClientMontant", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal zRechargeClientMontant;

    @Column(name = "zRechargeClientCommHt", nullable = false, precision = 19, scale = 0)
    @NotNull
    private BigDecimal zRechargeClientCommHt;

    @Column(name = "zRechargeClientTva", nullable = false, precision = 8, scale = 0)
    @NotNull
    private Integer zRechargeClientTva;

    @Column(name = "zRechargeClientCommTtc", nullable = false, precision = 8, scale = 0)
    @NotNull
    private Integer zRechargeClientCommTtc;

    /** FK → xDevise */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xDeviseIdFk", referencedColumnName = "xDeviseId", nullable = false,
            foreignKey = @ForeignKey(name = "fk_zRechargeClient_devise"))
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