package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.proxy.pay.models.NationalitePaysModel;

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
@Table(name = "xNationalitePays",uniqueConstraints={
@UniqueConstraint(name="UK_NATIONALITEPAYS", columnNames={ "xPaysIdFk","xNationaliteIdFk"} )})
public class NationalitePaysEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xNationalitePaysId")
	private Long nationalitePaysId;


    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xPaysIdFk",foreignKey = @ForeignKey(name = "FK_NATIONALITEPAYS_PAYS") , updatable = true)
    private PaysEntity pays;


    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNationaliteIdFk",foreignKey = @ForeignKey(name = "FK_NATIONALITEPAYS_NATIONALITE") , updatable = true)
    private NationaliteEntity nationalite;


	@OneToMany(mappedBy = "nationalitePays",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<PieceIdentiteEntity> pieces; 



	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
   
    public NationalitePaysModel toModel() {
    	NationalitePaysModel model = new NationalitePaysModel();
    	model.setNationalitePaysId(this.nationalitePaysId);
    	model.setPaysId(this.pays != null ? this.pays.getPaysId() : null);
    	model.setNationaliteId(this.nationalite != null ? this.nationalite.getNationaliteId() : null);
    	return model;
    }
   
   }
