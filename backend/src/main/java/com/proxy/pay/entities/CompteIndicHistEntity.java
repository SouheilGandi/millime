package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * Historical table for daily snapshots of account indicators
 * Unique constraint: (date, rib, indicCode) combination must be unique
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zCompteIndicHist",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UK_COMPTEINDICHIST_DATE_RIB_CODE",
                        columnNames = {"zCompteIndicHistDate", "yCompteRib", "xIndicCompteCode"}
                )
        })
public class CompteIndicHistEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zCompteIndicHistId")
    private Long compteIndicHistId;

    // Foreign key to original table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "yCompteIndicUtilIdFk",
            foreignKey = @ForeignKey(name = "FK_COMPTEINDICHIST_UTIL"),
            nullable = false
    )
    @JsonIgnoreProperties({"historiques", "sysUser", "sysAction", "sysAdresseIp", "sysDate"})
    private CompteIndicCompteYEntity compteIndicUtil;

    @Column(name = "zCompteIndicHistDate", length = 8, nullable = false)
    private String compteIndicHistDate; // Format: YYYYMMDD (e.g., 20260208)

    @Column(name = "yCompteRib", length = 20, nullable = false)
    private String compteRib;

    @Column(name = "xIndicCompteCode", length = 16, nullable = false)
    private String indicCompteCode;

    @Column(name = "zCompteIndicHistMont", precision = 19, scale = 0, nullable = false)
    private BigDecimal compteIndicHistMont;

    @Column(name = "xDeviseCodeNum", length = 3, nullable = false)
    private String deviseCodeNum;

    @Column(name = "SysUser", length = 32)
    private String sysUser;

    @Column(name = "SysAction", length = 32)
    private String sysAction;

    @Column(name = "SysAdresseIp", length = 32)
    private String sysAdresseIp;

    @Column(name = "SysDate")
    private LocalDateTime sysDateTime;
}