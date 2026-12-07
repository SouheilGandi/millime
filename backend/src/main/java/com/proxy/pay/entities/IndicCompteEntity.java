package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@SQLDelete(sql = "UPDATE x_indic_compte SET deleted = true WHERE x_indic_compte_id = ?")
@Where(clause = "deleted = false") // For logical deletion
@Table(name = "xIndicCompte")
public class IndicCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xIndicCompteId")
	private Long indicCompteId;

	/** code*/
	@NotNull
	@Column(name = "xIndicCompteCode",length=16,unique=true)
	private String indicCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xIndicCompteDsg",length=64)
	private String indicCompteDsg;

    @NotNull
    @Column(name = "xIndicCompteBoolRegulateur")
    private Character indicCompteBoolRegulateur;

    @NotNull
    @Column(name = "xIndicCompteBoolInsFin")
    private Character indicCompteBoolInsFin;


    @NotNull
    @Column(name = "xIndicCompteBoolCreation")
    private Character indicCompteBoolCreation;

	@NotNull
    @Column(name = "xIndicCompteBoolEnrolAgentD")
    private Character indicCompteBoolEnrolAgentD;

	@NotNull
    @Column(name = "xIndicCompteBoolEnrolAgentP")
    private Character indicCompteBoolEnrolAgentP;

    @NotNull
    @Column(name = "xIndicCompteBoolMaitreDetail", length = 1)
    private Character indicCompteBoolMaitreDetail;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "xIndicCompteIdFk",
            foreignKey = @ForeignKey(name = "FK_IndicCompte_Master")
    )

    @JsonIgnoreProperties({"masterIndicator", "detailIndicators", "statutIndicCompte"})
    private IndicCompteEntity masterIndicator;
    @Builder.Default
    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;
    /** List of detail indicators referencing this master */
    @OneToMany(mappedBy = "masterIndicator", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<IndicCompteEntity> detailIndicators;

	@Column(name = "xIndicCompteInfoLibre",length=64)
	private String indicCompteInfoLibre;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "xStatutIndicCompteId",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_IndicCompte_StatutIndicCompte")
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private StatutIndicCompteEntity statutIndicCompte;

	@JsonIgnoreProperties(value={"indicCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "indicCompte",fetch = FetchType.LAZY)
    private List<CompteIndicCompteYEntity> indicCompteYs;


	@JsonIgnoreProperties(value={"indicCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "indicCompte",fetch = FetchType.LAZY)
    private List<WalletDivIndicUtilEntity> walletDivIndicUtils;

	@JsonIgnoreProperties(value={"indicCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "indicCompte",fetch = FetchType.LAZY)
    private List<NiveauCompteIndicCompteEntity> niveauCompteIndicComptes;


	@JsonIgnoreProperties(value={"indicCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "indicCompte",fetch = FetchType.LAZY)
    private List<WalletDivIndicAutoEntity> walletDivIndicAutoEntities;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
    @PrePersist
    @PreUpdate
    private void validateMasterDetailLogic() {
        // Validate M/D values
        if (indicCompteBoolMaitreDetail != 'M' && indicCompteBoolMaitreDetail != 'D') {
            throw new IllegalStateException("xIndicCompteBoolMaitreDetail must be 'M' or 'D'");
        }

        // Master cannot have a master reference
        if (indicCompteBoolMaitreDetail == 'M' && masterIndicator != null) {
            throw new IllegalStateException("Master indicator cannot reference another master");
        }

        // Detail must have a master reference
        if (indicCompteBoolMaitreDetail == 'D' && masterIndicator == null) {
            throw new IllegalStateException("Detail indicator must reference a master");
        }

        // Detail's master must be a Master type
        if (indicCompteBoolMaitreDetail == 'D' && masterIndicator != null
                && masterIndicator.getIndicCompteBoolMaitreDetail() != 'M') {
            throw new IllegalStateException("Detail must reference a Master indicator");
        }
    }
    public boolean isMaster() {
        return indicCompteBoolMaitreDetail == 'M';
    }

    public boolean isDetail() {
        return indicCompteBoolMaitreDetail == 'D';
    }

    // Static factory methods for convenience
    public static IndicCompteEntity createMasterIndicator(String code, String designation) {
        return IndicCompteEntity.builder()
                .indicCompteCode(code)
                .indicCompteDsg(designation)
                .indicCompteBoolMaitreDetail('M')
                .deleted(false)
                .build();
    }

    public static IndicCompteEntity createDetailIndicator(String code, String designation, IndicCompteEntity master) {
        return IndicCompteEntity.builder()
                .indicCompteCode(code)
                .indicCompteDsg(designation)
                .indicCompteBoolMaitreDetail('D')
                .masterIndicator(master)
                .deleted(false)
                .build();
    }

    // Custom toString to avoid circular references
    @Override
    public String toString() {
        return "IndicCompteEntity{" +
                "indicCompteId=" + indicCompteId +
                ", indicCompteCode='" + indicCompteCode + '\'' +
                ", indicCompteDsg='" + indicCompteDsg + '\'' +
                ", indicCompteBoolMaitreDetail=" + indicCompteBoolMaitreDetail +
                ", masterIndicatorId=" + (masterIndicator != null ? masterIndicator.getIndicCompteId() : null) +
                '}';
    }
}
