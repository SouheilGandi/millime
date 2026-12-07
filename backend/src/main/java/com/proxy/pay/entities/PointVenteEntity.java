package com.proxy.pay.entities;


import java.io.Serializable;
import java.time.LocalDate;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class PointVenteEntity.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yPointVente")
public class PointVenteEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** The id. */
    @Column(name = "yPointVenteId")
    private Long pointVenteId;

    @Column(name = "yPpTituIdFk")
    private Long ppTituIdFk;

    @Column(name = "yPpTituIdFk2")
    private Long ppTituIdFk2;

    @NotNull
    @Column(name = "yPointVenteNo", length = 20)
    private String pointVenteNo;

    @NotNull
    @Column(name = "yPointVenteDsg", length = 64)
    private String pointVenteDsg;

    @Column(name = "yPointVenteMobile", length = 13)
    private String pointVenteMobile;

    @Column(name = "yPointVenteAdresse", length = 64)
    private String pointVenteAdresse;

    @Column(name = "yPointVenteAffiliationNo", length = 20)
    private String pointVenteAffiliationNo;

    @NotNull
    @Column(name = "xMccIdFk")
    private Long xMccIdFk;

    @NotNull
    @Column(name = "yPointVenteMccCode", length = 8)
    private String pointVenteMccCode;

    @Column(name = "SysUser", length = 32)
    private String SysUser;

    @Column(name = "SysAction", length = 32)
    private String SysAction;

    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;

    @Column(name = "SysDate")
    private LocalDate SysDate;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpTituIdFk", foreignKey = @ForeignKey(name = "FK_POINTVENTE_PP"), insertable = false, updatable = false)
    private PPEntity ppTitu;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPmTituIdFk", foreignKey = @ForeignKey(name = "FK_POINTVENTE_PM"), insertable = false, updatable = false)
    private PMEntity pmTitu;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xMccIdFk", foreignKey = @ForeignKey(name = "FK_POINTVENTE_MCC"), insertable = false, updatable = false)
    private MccEntity mcc;
}