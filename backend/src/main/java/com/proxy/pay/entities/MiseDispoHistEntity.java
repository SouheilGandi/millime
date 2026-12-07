package com.proxy.pay.entities;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data // Lombok: generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zMiseDispoHist")
public class MiseDispoHistEntity implements Serializable {

    @Id
    @Column(name = "zMiseDispoHistId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long miseDispoHistId;

    private Long miseDispoIdFk;

    @NonNull
    @Column(name = "zMiseDispoHistOtp", length = 13, nullable = false)
    private String miseDispoHistOtp;

    @Column(name = "zMiseDispoHistEmisCanal", length = 2)
    private String miseDispoHistEmisCanal;

    @Column(name = "zMiseDispoHistEmisDate", length = 8)
    private LocalDate miseDispoHistEmisDate;

    @Column(name = "xAgenceEmisInsFinCode", length = 3)
    private String agenceEmisInsFinCode;

    @Column(name = "yAgentPaiEmisInsFinCode", length = 20)
    private String agentPaiEmisInsFinCode;

    @Column(name = "zTransRefEmis", length = 30)
    private String transRefEmis;

    @Column(name = "xTypePieceIdentDoCode", length = 8, nullable = false)
    private String typePieceIdentDoCode;

    @Column(name = "zMiseDispoHistDoPieceIdentNo", length = 20, nullable = false)
    private String miseDispoHistDoPieceIdentNo;

    @Column(name = "zMiseDispoHistDoNom", length = 64, nullable = false)
    private String miseDispoHistDoNom;

    @Column(name = "zMiseDispoHistDoNoMobile", length = 13)
    private String miseDispoHistDoNoMobile;

    @Column(name = "zMiseDispoHistMontant", precision = 19, scale = 0, nullable = false)
    private BigDecimal miseDispoHistMontant;

    @Column(name = "xDeviseCodeNum", length = 3, nullable = false)
    private String deviseCodeNum;

    @Column(name = "xTypePieceIdentBenCode", length = 8, nullable = false)
    private String typePieceIdentBenCode;

    @Column(name = "zMiseDispoHistBenPieceIdentNo", length = 20, nullable = false)
    private String miseDispoHistBenPieceIdentNo;

    @Column(name = "zMiseDispoHistBenNom", length = 64, nullable = false)
    private String miseDispoHistBenNom;

    @Column(name = "zMiseDispoHistBenNoMobile", length = 13)
    private String miseDispoHistBenNoMobile;

    @Column(name = "zMiseDispoHistRecuCanal", length = 2)
    private String miseDispoHistRecuCanal;

    @Column(name = "zMiseDispoHistRecuDate", length = 8)
    private LocalDate miseDispoHistRecuDate;

    @Column(name = "xAgenceRecuInsFinCode", length = 3)
    private String agenceRecuInsFinCode;

    @Column(name = "yAgentPaiRecuInsFinCode", length = 20)
    private String agentPaiRecuInsFinCode;

    @Column(name = "zMiseDispoHistRecuBoolBen", length = 3)
    private String miseDispoHistRecuBoolBen;

    @Column(name = "zTransRefRecu", length = 30)
    private String transRefRecu;

    @Column(name = "sysUser", length = 32)
    private String sysUser;

    @Column(name = "sysAction", length = 32)
    private String sysAction;

    @Column(name = "sysAdresseIp", length = 32)
    private String sysAdresseIp;

    @Column(name = "sysDate")
    private LocalDate sysDate;

   
}