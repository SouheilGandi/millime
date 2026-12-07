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
 * Achat de tickets de recharge par l'institution financière (InsFin) auprès de Chifco.
 *
 * zRechargeInsFinTicketFirstNumber / zRechargeInsFinTicketLastNumber :
 *   format = [Serie 12 car.] + [Carte 14 car.]
 *
 * Contrainte d'unicité : (TelecomOp, No serie, No Ticket)
 */
@Entity
@Table(
        name = "zRechargeInsFin",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_zRechargeInsFinRef", columnNames = "zRechargeInsFinRef")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RechargeInsFinEntity {

    // -------------------------------------------------------------------------
    // Primary Key
    // -------------------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_zRechargeInsFin")
    @SequenceGenerator(name = "seq_zRechargeInsFin", sequenceName = "seq_zRechargeInsFin", allocationSize = 1)
    @Column(name = "zRechargeInsFinId", nullable = false)
    private Long zRechargeInsFinId;

    // -------------------------------------------------------------------------
    // Foreign Keys
    // -------------------------------------------------------------------------

    /**
     * FK → XTypeRecharge.
     * Permet d'accéder à TelecomOp, Categorie, prix, etc.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xTypeRechargeIdFk", nullable = false,
            foreignKey = @ForeignKey(name = "fk_zRechargeInsFin_typeRecharge"))
    @NotNull
    private TypeRechargeEntity xTypeRecharge;

    // -------------------------------------------------------------------------
    // Business Fields
    // -------------------------------------------------------------------------

    @Column(name = "zRechargeInsFinRef", nullable = false, length = 30)
    @NotNull
    @Size(max = 30)
    private String zRechargeInsFinRef;

    /** Date au format AAAAMMJJ */
    @Column(name = "zRechargeInsFinDate", nullable = false, length = 8)
    @NotNull
    @Size(max = 8)
    private String zRechargeInsFinDate;
    // NEW FIELD: how many tickets from this batch have already been sold
    @Column(name = "zRechargeInsFinSold", nullable = false)
    private Integer zRechargeInsFinSold = 0;
    @Column(name = "zRechargeInsFinNoAppel", nullable = false, length = 13)
    @NotNull
    @Size(max = 13)
    private String zRechargeInsFinNoAppel;

    @Column(name = "zRechargeInsFinNbrTicket", nullable = false, precision = 8, scale = 0)
    @NotNull
    private Integer zRechargeInsFinNbrTicket;

    /**
     * Premier numéro de ticket de la plage achetée.
     * Format : [Serie 12 car.] + [Carte 14 car.]
     */
    @Column(name = "zRechargeInsFinTicketFirstNumber", nullable = false, length = 20)
    @NotNull
    @Size(max = 20)
    private String zRechargeInsFinTicketFirstNumber;

    /**
     * Dernier numéro de ticket de la plage achetée.
     * Format : [Serie 12 car.] + [Carte 14 car.]
     */
    @Column(name = "zRechargeInsFinTicketLastNumber", nullable = false, length = 20)
    @NotNull
    @Size(max = 20)
    private String zRechargeInsFinTicketLastNumber;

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