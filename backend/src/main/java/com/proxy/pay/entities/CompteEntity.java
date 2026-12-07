package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.persistence.*;

import java.io.Serializable;

import lombok.*;
import com.proxy.pay.models.CompteModel;

import jakarta.validation.constraints.NotNull;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@EntityListeners(EncryptionEntityListener.class)
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yCompte", uniqueConstraints = { @UniqueConstraint(name = "UK_RIB", columnNames = { "yCompteRib" }) }

// ,uniqueConstraints={ @UniqueConstraint(name="UK_PPTITU",
// columnNames={"yPpIdFkTitu","xStatutCompteIdFk"}),
// @UniqueConstraint(name="UK_PMTITU",
// columnNames={"yPmIdFkTitu","xStatutCompteIdFk"}),}
)

public class CompteEntity implements Serializable {

  @Id
  @Column(name = "yCompteId")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long compteId;

  // @Digits(integer = 20, fraction = 0)
  @Column(name = "yCompteRib", length = 40, unique = true)
  private String compteRib;

  // @NotNull
  // @Column(name = "yCompteNo", length = 36)
  // private String compteNo;

  @NotNull
  @Column(name = "yCompteIntitule", length = 64)
  private String compteIntitule;

  /** Delivery date of the piece. */
  @NotNull
  @Column(name = "yCompteOuvDate")
  private LocalDate compteOuvDate;

  @Column(name = "yCompteOuvInfoLibre", length = 64)
  private String compteOuvInfo;

  // @Column(name = "yDocInDateExpire")
  // private LocalDate docInDateExpire;

  @Column(name = "yCompteCloDate")
  private LocalDate compteCloDate;

  @Column(name = "yCompteCloMotif", length = 64)
  private String compteCloMotif;

  @Column(name = "SysUser", length = 32)
  private String SysUser;
  @Column(name = "SysAction", length = 32)
  private String SysAction;
  @Column(name = "SysAdresseIp", length = 32)
  private String SysAdresseIp;
  @Column(name = "SysDate")
  private LocalDate SysDate;

  @JsonIgnoreProperties(value = "comptey", allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xStatutCompteIdFk", foreignKey = @ForeignKey(name = "FK_STATUT_COMPTE"), insertable = false, updatable = true)
  private StatutCompteEntity statutCompte;

  @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xDeviseIdFk", foreignKey = @ForeignKey(name = "FK_COMPTE_DEVISE"), insertable = false, updatable = true)

  private DeviseEntity devise;

  @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xNiveauCompteIdFk", foreignKey = @ForeignKey(name = "FK_COMPTE_NIVCOMPTE"), insertable = false, updatable = true)
  private NiveauCompteEntity niveauCompte;

  @JsonIgnoreProperties(value = { "comptey", "demOuvCompteMands", "modeOuvCloCompte", "comptey",
      "demandeOuvComptes" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xModeOuvCompteIdFk", foreignKey = @ForeignKey(name = "FK_COMPTE_MODOUV_COMPTE"), insertable = false, updatable = true)
  private ModeOuvCompteEntity modeOuvCompte;

  @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xModeCloCompteIdFk", foreignKey = @ForeignKey(name = "FK_MODCLO_COMPTE"), insertable = false, updatable = true)
  private ModeCloCompteEntity modeCloCompte;

  @JsonIgnoreProperties(value = { "personnep", "personnem", "statutDemandeCloCompte", "uniteGestion", "comptey",
      "motifCloCompte", "modeCloCompte" }, allowSetters = true, allowGetters = false)
  @OneToMany(mappedBy = "comptey", fetch = FetchType.LAZY)
  private List<DemCloCompteEntity> demandeCloComptes;

  @JsonIgnore

  @OneToMany(mappedBy = "compte", fetch = FetchType.LAZY)
  private List<WalletEntity> wallets;
  @JsonIgnoreProperties(value = { "dociny", "demNewAdrTitus", "demNewMands", "demFinActivites" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "YPpIdFkTitu", foreignKey = @ForeignKey(name = "FK_COMPTE_PP_TITU"), insertable = false, updatable = true)
  private PPEntity ppTitulaire;

  @JsonIgnoreProperties(value = { "dociny", "demNewAdrTitus", "demFinActivites" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "YpmIdFkTitu", foreignKey = @ForeignKey(name = "FK_COMPTE_PM_TITU"), insertable = false, updatable = true)
  private PMEntity pmTitulaire;

  @JsonIgnoreProperties(value = { "dociny", "demNewAdrTitus", "demNewMands", "demFinActivites" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "YppIdFkMand", foreignKey = @ForeignKey(name = "FK_COMPTE_PP_MAND"), insertable = false, updatable = true)
  private PPEntity ppMandataire;

  @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
  @OneToMany(mappedBy = "comptey", fetch = FetchType.LAZY)
  @JsonIgnore

  private List<DocInYEntity> dociny;

  // @JsonIgnoreProperties(value={"indicCompte"}, allowSetters=true,
  // allowGetters=false)
  // @OneToMany(mappedBy = "compte",fetch = FetchType.LAZY)
  // @JsonIgnore
  // private List<CompteIndicCompteYEntity> indicCompteYs;

  @OneToMany(mappedBy = "compte", fetch = FetchType.LAZY)
  @JsonIgnore

  private List<EcritureEntity> ecritures;

  @OneToMany(mappedBy = "compte", fetch = FetchType.LAZY)
  @JsonIgnore

  private List<OppEntity> opps;

  @OneToMany(mappedBy = "compte", fetch = FetchType.LAZY)
  @JsonIgnore
  //YppIdFkTitu
  //YpmIdFkTitu
  //YppIdFkMand
  private List<FavoriEntity> favoris;
  @Transient
  private String codeAgence;

  // getters and setters...
  public String getCodeAgence() {
    return codeAgence;
  }

  public void setCodeAgence(String codeAgence) {
    this.codeAgence = codeAgence;
  }
public CompteModel toModel() {
	CompteModel model = new CompteModel();
	model.setCompteId(this.compteId);
	// model.setCompteRib(Long.valueOf(this.compteRib)); // if needed, but type mismatch
	model.setCompteIntitule(this.compteIntitule);
	model.setCompteOuvDate(this.compteOuvDate);
	model.setCompteOuvInfo(this.compteOuvInfo);
	model.setCompteCloDate(this.compteCloDate);
	model.setCompteCloMotif(this.compteCloMotif);
	model.setStatutCompte(null); // this.statutCompte != null ? this.statutCompte.toModel() : null
	model.setDevise(null); // this.devise != null ? this.devise.toModel() : null
	model.setNiveauCompte(null);// this.niveauCompte != null ? this.niveauCompte.toModel() : null
	return model;
}

}
