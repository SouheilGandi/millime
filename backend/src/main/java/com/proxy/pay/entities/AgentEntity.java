package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.persistence.*;
import java.io.Serializable;

import lombok.*;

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

@Table(name = "yAgentPai", uniqueConstraints = {
    /// @UniqueConstraint(name = "UK_PP", columnNames = { "yPpIdFk" }),

    @UniqueConstraint(name = "UK_AGENTPAIREGULATEURCODE", columnNames = { "yAgentPaiRegulateurCode" }),
    @UniqueConstraint(name = "UK_AGENTPAIINSFINCODE", columnNames = { "yAgentPaiInsFinCode" })
})
// @Check(constraints = "personnep IS NOT NULL OR personnem IS NOT NULL")

public class AgentEntity implements Serializable {

  @Id
  @Column(name = "yAgentPaiId")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long agentPaiId;

  // @NotNull
  // @Column(name = "yAgentPaiCategorie")
  // private Character agentPaiCategorie;

  @NotNull
  @Column(name = "yAgentPaiRegulateurCode", length = 20)
  private String agentPaiCodeRegulateur;

  @NotNull
  @Column(name = "yAgentPaiInsFinCode", length = 20)
  private String agentPaiCodeEtabPai;

  @NotNull
  @Column(name = "yAgentPaiActiviteDateDeb")
  private LocalDate agentPaiDateDebRelation;

  /** End of Validity date of the piece. */
  @Column(name = "yAgentPaiActiviteDateFin")
  private LocalDate agentPaiDateFinRelation;

  @Column(name = "yAgentPaiInfoLibre", length = 64)
  private String agentPaiInfoLibre;

  @Column(name = "SysUser", length = 32)
  private String SysUser;
  @Column(name = "SysAction", length = 32)
  private String SysAction;
  @Column(name = "SysAdresseIp", length = 32)
  private String SysAdresseIp;
  @Column(name = "SysDate")
  private LocalDate SysDate;

  @JsonIgnoreProperties(value = { "agentPais" }, allowSetters = true, allowGetters = false)
  @ManyToOne(fetch = FetchType.LAZY)

  @JoinColumn(name = "xCategorieAgentPaiIdFk", foreignKey = @ForeignKey(name = "FK_AGENT_CATEGAGENT"), insertable = false, updatable = true)
  private CategorieAgentPaiEntity categorieAgentPai;

  @JsonIgnoreProperties(value = { "agent" }, allowSetters = true, allowGetters = false)
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "yPpIdFk", foreignKey = @ForeignKey(name = "FK_AGENT_PP"), insertable = false, updatable = true)
  private PPEntity personnep;

  @JsonIgnoreProperties(value = { "agent" }, allowSetters = true, allowGetters = false)
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "yPmIdFk", foreignKey = @ForeignKey(name = "FK_AGENT_PM"), insertable = false, updatable = true)
  private PMEntity personnem;

  /// nov 2022
  // @JsonIgnoreProperties(value={"agent"}, allowSetters=true, allowGetters=false)
  // @ManyToOne(fetch = FetchType.LAZY)

  // @JoinColumn(name =
  /// "wDemNewCompteNewMandIdFk",foreignKey=@ForeignKey(name="FK_AGENT_WDEM"),insertable
  /// = false, updatable=true)
  // private DemNewCompteNewMandEntity demande;

  @OneToMany(mappedBy = "agent",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<CommEntity> commissions;


  @OneToMany(mappedBy = "agent", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  @JsonIgnore
  private List<DemNewCompteEntity> demandes;

  // @JsonIgnoreProperties(value = { "transactionReceivers" }, allowSetters = true, allowGetters = false)
  // @OneToMany(mappedBy = "agentPaiReceiver", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  // @JsonIgnore
  // private List<TransactionEntity> transactionReceivers;

  @JsonIgnoreProperties(value = { "transactionProviders" }, allowSetters = true, allowGetters = false)
  @OneToMany(mappedBy = "agentPaiProvider", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  @JsonIgnore
  private List<TransactionEntity> transactionProviders;

  // @JsonIgnoreProperties(value = {"agentPai"}, allowSetters = true, allowGetters
  // = false)
  @OneToMany(mappedBy = "agentPai", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
  @JsonIgnore

  private List<RoleEntity> roles;

  @OneToMany(mappedBy = "agentPai", fetch = FetchType.LAZY)
  @JsonIgnore

  private List<ReclamEntity> reclams;

  @OneToMany(mappedBy = "agentPaiRecu", fetch = FetchType.LAZY)
  @JsonIgnore

  private List<MiseDispoEntity> MiseDispoEmiss;

  @OneToMany(mappedBy = "agentPaiEmis",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<MiseDispoEntity> MiseDispoRecus;


}
