package com.proxy.pay.entities;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * Table for daily canton (consolidated balance) tracking
 * Unique constraint: (rib, date) combination must be unique
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zCompteCanton",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UK_COMPTECANTON_RIB_DATE",
                        columnNames = {"zCompteCantonRib", "zCompteCantonDate"}
                )
        })
public class CompteCantonEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zCompteCantonId")
    private Long compteCantonId;

    @Column(name = "xInsFinIdFk", nullable = false)
    private Long insFinId;

    @Column(name = "zCompteCantonRib", length = 20, nullable = false)
    private String compteCantonRib = "STATIC_RIB"; // Static value as requested

    @Column(name = "zCompteCantonDate", length = 8, nullable = false)
    private String compteCantonDate; // Format: YYYYMMDD

    @Column(name = "zCompteCantonSoldeAvant", precision = 19, scale = 0, nullable = false)
    private BigDecimal soldeAvant; // Yesterday's total SOLDE_CLI

    @Column(name = "zCompteCantonMont", precision = 19, scale = 0, nullable = false)
    private BigDecimal montant; // Difference (soldeApres - soldeAvant)

    @Column(name = "zCompteCantonSoldeApres", precision = 19, scale = 0, nullable = false)
    private BigDecimal soldeApres; // Today's total SOLDE_CLI

    @Column(name = "xDeviseCodeNum", length = 3, nullable = false)
    private String deviseCodeNum = "MAD"; // Default currency

    @Column(name = "SysUser", length = 32)
    private String sysUser;

    @Column(name = "SysAction", length = 32)
    private String sysAction;

    @Column(name = "SysAdresseIp", length = 32)
    private String sysAdresseIp;

    @Column(name = "SysDate")
    private LocalDateTime sysDateTime;
}
