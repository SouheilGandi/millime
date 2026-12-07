package com.proxy.pay.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class CategorieAgentPaiEntity.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "wDemFinActivite")
public class DemFinActiviteEntity  implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wDemFinActiviteId")
    private Long demFinActiviteId;

    @NotNull
    @Column(name = "wDemFinActiviteEmisDate")
    private LocalDate demFinActiviteEmisDate;

    @NotNull
    @Column(name = "wDemFinActiviteCanal",length = 8)
    private String demFinActiviteCanal;

    @NotNull
    @Column(name = "wDemFinActiviteDeclarant", length = 64)
    private String demFinActiviteDeclarant;

    @NotNull
    @Column(name = "wDemFinActiviteDate" )
    private LocalDate demFinActiviteDate;

    @NotNull
    @Column(name = "wDemFinActiviteBoolPpTitu" )
    private boolean demFinActiviteBoolPpTitu;

    @NotNull
    @Column(name = "wDemFinActiviteBoolPpMand" )
    private boolean demFinActiviteBoolPpMand;

    @NotNull
    @Column(name = "wDemFinActiviteBoolPmTitu" )
    private boolean demFinActiviteBoolPmTitu;

    @NotNull
    @Column(name = "wDemFinActiviteBoolAgentPai" )
    private boolean demFinActiviteBoolAgentPai;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;

    @JsonIgnoreProperties(value={"demFinActivite"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "demFinActivite",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<DemOuvCompteMandDocEntity> demFinActiviteDocs;
          
	@JsonIgnoreProperties(value = { "demFinActivites" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutDemandeIdFk",foreignKey=@ForeignKey(name="FK_WDEFINACT_STATUTDEM"), insertable = false, updatable = true)
	private StatutDemandeEntity statutDemande;

    @JsonIgnoreProperties(value = { "demFinActivites" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xUniteGestionIdFk",foreignKey=@ForeignKey(name="FK_WDEFINACT_UNITE_GESTION"), insertable = false, updatable = true)
	private UniteGestionEntity uniteGestion;

    @JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdFk",foreignKey = @ForeignKey(name = "FK_WDEFINACT_PPTITU"),insertable = false, updatable=true)
    private PPEntity personnep;
    
    @JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPmIdFk",foreignKey = @ForeignKey(name = "FK_WDEFINACT_PMTITU"),insertable = false, updatable=true)
    private PMEntity personnem;

}
