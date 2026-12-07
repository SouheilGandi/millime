package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDateTime;
import java.time.LocalDate;

import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import lombok.*;


// xTypeOperationIdFk clé étrangère venant de xTypeOperation Mandatory

// xCategorieAgentPaiIdFk clé étrangère venant de xCategorieAgentPai Mandatory

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xDelegTypeOp",

uniqueConstraints={
@UniqueConstraint(name="UK_TYPEOP_CATEGORIEAGENT_NIVEAUCOMPTE",   
columnNames={   
                "xCategorieAgentPaiIdFk",
                "xNiveauCompteIdFk",
                "xTypeOperationIdFk",    
            })
})
public class DelegationOperationEntity implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xDelegTypeOpId")
	private Long delegationOperationId;

	@Column(name = "xDelegTypeOpDate")
	@DateTimeFormat(iso = ISO.DATE)
    private LocalDateTime delegationOperationDate;

	//@NotNull
	@Column(name = "xDelegTypeOpInfoLibre",length=64)
	private String delegationOperationInfoLibre;

	@JsonIgnoreProperties(value={"delagationOperations"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypeOperationIdFk",foreignKey=@ForeignKey(name="FK_DELEGOP_TYPEOP"),insertable = false, updatable=true)
    private TypeOpEntity typeOperation;

	@JsonIgnoreProperties(value={"delegationOperations"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xCategorieAgentPaiIdFk",foreignKey=@ForeignKey(name="FK_DELEGOP_CATEGAGENTPAI"),insertable = false, updatable=true)
    private CategorieAgentPaiEntity categorieAgentPai;


	@JsonIgnoreProperties(value = { "niveauComptes" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNiveauCompteIdFk",foreignKey = @ForeignKey(name = "FK_DELEGOP_NIVCOMPTE"), insertable = false, updatable = true)
    private NiveauCompteEntity niveauCompte;
	

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
