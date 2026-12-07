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
@Table(name = "zMiseDispo")
public class MiseDispoEntity implements Serializable {

    @Id
    @Column(name = "zMiseDispoId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long miseDispoId;

    @NonNull
    @Column(name = "zMiseDispoOtp", length = 13, nullable = false)
    private String miseDispoOtp;

    @Column(name = "zMiseDispoEmisCanal", length = 2)
    private String miseDispoEmisCanal;

    @Column(name = "zMiseDispoEmisDate", length = 8)
    private LocalDate miseDispoEmisDate;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xAgenceEmisIdFk", foreignKey = @ForeignKey(name = "FK_MISEDISPO_AGENCEEMIS"), insertable = false, updatable = true)
    private AgenceEntity agenceEmis;

    @Column(name = "xAgenceEmisInsFinCode", length = 3)
    private String agenceEmisInsFinCode;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiEmisIdFk", foreignKey = @ForeignKey(name = "FK_MISEDISPO_AGENTPAIEMIS"), insertable = false, updatable = true)
    private AgentEntity agentPaiEmis;

    @Column(name = "yAgentPaiEmisInsFinCode", length = 20)
    private String agentPaiEmisInsFinCode;

   
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zTransIdFkEmis", foreignKey = @ForeignKey(name = "FK_MISEDISPO_TRANSEMIS"), insertable = false, updatable = true)
    private TransactionEntity transEmis;

    @Column(name = "zTransRefEmis", length = 30)
    private String transRefEmis;

    @Column(name = "xTypePieceIdentDoCode", length = 8, nullable = false)
    private String typePieceIdentDoCode;

    @Column(name = "zMiseDispoDoPieceIdentNo", length = 20, nullable = false)
    private String miseDispoDoPieceIdentNo;

    @Column(name = "zMiseDispoDoNom", length = 64, nullable = false)
    private String miseDispoDoNom;

    @Column(name = "zMiseDispoDoNoMobile", length = 13)
    private String miseDispoDoNoMobile;

    @Column(name = "zMiseDispoMontant", precision = 19, scale = 0, nullable = false)
    private BigDecimal miseDispoMontant;

    @Column(name = "xDeviseCodeNum", length = 3, nullable = false)
    private String deviseCodeNum;

    @Column(name = "xTypePieceIdentBenCode", length = 8, nullable = false)
    private String typePieceIdentBenCode;

    @Column(name = "zMiseDispoBenPieceIdentNo", length = 20, nullable = false)
    private String miseDispoBenPieceIdentNo;

    @Column(name = "zMiseDispoBenNom", length = 64, nullable = false)
    private String miseDispoBenNom;

    @Column(name = "zMiseDispoBenNoMobile", length = 13)
    private String miseDispoBenNoMobile;

    @Column(name = "zMiseDispoRecuCanal", length = 2)
    private String miseDispoRecuCanal;

    @Column(name = "zMiseDispoRecuDate", length = 8)
    private LocalDate miseDispoRecuDate;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xAgenceRecuIdFk", foreignKey = @ForeignKey(name = "FK_MISEDISPO_AGENCERECU"), insertable = false, updatable = true)
    private AgenceEntity agenceRecu;

    @Column(name = "xAgenceRecuInsFinCode", length = 3)
    private String agenceRecuInsFinCode;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiRecuIdFk", foreignKey = @ForeignKey(name = "FK_MISEDISPO_AGENTPAIRECU"), insertable = false, updatable = true)
    private AgentEntity agentPaiRecu;

    @Column(name = "yAgentPaiRecuInsFinCode", length = 20)
    private String agentPaiRecuInsFinCode;

    @Column(name = "zMiseDispoRecuBoolBen", length = 3)
    private String miseDispoRecuBoolBen;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zTransIdFkRecu", foreignKey = @ForeignKey(name = "FK_MISEDISPO_TRANSRECU"), insertable = false, updatable = true)
    private TransactionEntity transRecu;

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

    // Equals and HashCode methods for better comparison
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MiseDispoEntity that = (MiseDispoEntity) o;
        return Objects.equals(miseDispoId, that.miseDispoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(miseDispoId);
    }
}