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
@Table(name = "wDemNewAdrTitu")
public class DemNewAdrTituEntity  implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** The id. */
    @Column(name = "wDemNewAdrTituId")
    private Long demNewAdrTituId;

    @NotNull
    @Column(name = "wDemNewAdrTituEmisDate")
    private LocalDate demNewAdrTituEmisDate;

    @NotNull
    @Column(name = "wDemNewAdrTituNewAdr",length = 64)
    private String demNewAdrTituNewAdr;

    @Column(name = "wDemNewAdrTituInfoLibre", length = 64)
    private String demNewAdrTituInfoLibre;


    	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;


    @JsonIgnoreProperties(value={"demNewAdrTitu"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "demNewAdrTitu",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<DemOuvCompteMandDocEntity> demNewAdrTituDocs;

          
	@JsonIgnoreProperties(value = { "demNewAdrTitus" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutDemandeIdFk",foreignKey=@ForeignKey(name="FK_WDEMNEWADR_STATUTDEM"), insertable = false, updatable = true)
	private StatutDemandeEntity statutDemande;

    @JsonIgnoreProperties(value = { "demNewAdrTitus" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xUniteGestionIdFk",foreignKey=@ForeignKey(name="FK_WDEMNEWADR_UNITE_GESTION"), insertable = false, updatable = true)
	private UniteGestionEntity uniteGestion;


    @JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdTituFk",foreignKey = @ForeignKey(name = "FK_WDEMNEWADR_PPTITU"),insertable = false, updatable=true)
    private PPEntity personnepTitu;

    @JsonIgnoreProperties(value={"docinyMand","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdMandFk",foreignKey = @ForeignKey(name = "FK_WDEMNEWADR_PPMAND"),insertable = false, updatable=true)
    private PPEntity personnepMand;
    
    @JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPmIdTituFk",foreignKey = @ForeignKey(name = "FK_WDEMNEWADR_PMTITU"),insertable = false, updatable=true)
    private PMEntity personnemTitu;




}
