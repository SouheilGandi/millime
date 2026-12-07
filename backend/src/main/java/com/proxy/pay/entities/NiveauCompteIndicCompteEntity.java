package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xNiveauIndicAuto",uniqueConstraints={
@UniqueConstraint(name="UK_NIVEAUINDICAUTO", columnNames={ "xNiveauCompteIdFk","xIndicCompteIdFk"} )})
public class NiveauCompteIndicCompteEntity implements Serializable {

    @Id
    @Column(name = "xNiveauIndicAutoId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** The id. */
    private Long niveauCompteIndicCompteId;

    @JsonIgnoreProperties(value = { "niveauCompteIndicComptes" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNiveauCompteIdFk", foreignKey = @ForeignKey(name = "FK_NIVCPTE"), insertable = false, updatable = true)
    private NiveauCompteEntity niveauCompte;

    @JsonIgnoreProperties(value = "niveauCompteIndicComptes", allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xIndicCompteIdFk", foreignKey = @ForeignKey(name = "FK_INDICCPT"), insertable = false, updatable = true)
    private IndicCompteEntity indicCompte;

    @NonNull
    @Column(name = "xNiveauIndicAutoValeur",  precision = 19, scale = 0 )
    private BigDecimal niveauIndicAutoValeur;


    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate")
    private LocalDate SysDate;

}
