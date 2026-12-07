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
@Table(name = "xFacturier",
uniqueConstraints={	@UniqueConstraint(name="UK_AGREGATEUR_FACTURIER_CODE", columnNames={ "xAgregateurIdFk","xFacturierAgregateurCode"} )}
)
public class FacturierEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xFacturierId")
	private Long facturierId;

	/** code*/
	@NotNull
	@Column(name = "xFacturierAgregateurCode",length=8,unique=true)
	private String facturierAgregateurCode;


	@NotNull
	@Column(name = "xFacturierInsFinCode",length=8,unique=true)
	private String facturierInsFinCode;

	@NotNull
	@Column(name = "xFacturierDsg",length=64)
	private String facturierDsg;

	
	@Column(name = "xFacturierInfoLibre",length=64)
	private String facturierInfoLibre;

	

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;



	@OneToMany(mappedBy = "facturier",fetch = FetchType.LAZY)
	@JsonIgnore
	private List<FacturierCritereEntity> facturiers;

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xAgregateurIdFk", foreignKey = @ForeignKey(name = "FK_FACTURIER_AGREGATEUR"))
	private AgregateurEntity agregateur;
}
