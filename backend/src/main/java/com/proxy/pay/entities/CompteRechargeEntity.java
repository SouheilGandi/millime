package com.proxy.pay.entities;



import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Compte de recharge : suivi du stock de tickets par type de recharge.
 *
 * Le stock disponible est déterminé par différence :
 *   stock = zCompteRechargeCumulQteAchat - zCompteRechargeCumulQteVente
 *
 * zCompteRechargeCumulQteAchat : actualisé à la hausse à chaque achat InsFin.
 * zCompteRechargeCumulQteVente : actualisé à la hausse à chaque vente client.
 */
@Entity
@Table(
        name = "zCompteRecharge",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_zCompteRechargeNo", columnNames = "zCompteRechargeNo")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompteRechargeEntity {

    // -------------------------------------------------------------------------
    // Primary Key
    // -------------------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_zCompteRecharge")
    @SequenceGenerator(name = "seq_zCompteRecharge", sequenceName = "seq_zCompteRecharge", allocationSize = 1)
    @Column(name = "zCompteRechargeId", nullable = false)
    private Long zCompteRechargeId;

    // -------------------------------------------------------------------------
    // Foreign Keys
    // -------------------------------------------------------------------------

    /** FK → XTypeRecharge */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xTypeRechargeIdFk", nullable = false,
            foreignKey = @ForeignKey(name = "fk_zCompteRecharge_typeRecharge"))
    @NotNull
    private TypeRechargeEntity xTypeRecharge;

    // -------------------------------------------------------------------------
    // Business Fields
    // -------------------------------------------------------------------------

    @Column(name = "zCompteRechargeNo", nullable = false, length = 20)
    @NotNull
    @Size(max = 20)
    private String zCompteRechargeNo;

    @Column(name = "zCompteRechargeIntitule", nullable = false, length = 64)
    @NotNull
    @Size(max = 64)
    private String zCompteRechargeIntitule;

    /** Cumul des quantités achetées par l'InsFin (actualisé à la hausse à chaque achat) */
    @Column(name = "zCompteRechargeCumulQteAchat", nullable = false, precision = 8, scale = 0)
    @NotNull
    private Integer zCompteRechargeCumulQteAchat;

    /** Cumul des quantités vendues au client (actualisé à la hausse à chaque vente) */
    @Column(name = "zCompteRechargeCumulQteVente", nullable = false, precision = 8, scale = 0)
    @NotNull
    private Integer zCompteRechargeCumulQteVente;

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