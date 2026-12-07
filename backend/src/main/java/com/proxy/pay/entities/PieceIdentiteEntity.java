package com.proxy.pay.entities;


import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;


import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * The Class Type of piece.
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
@Table(name = "xTypePieceIdent",uniqueConstraints = @UniqueConstraint(name = "UK_TYPEPIECEIDENT_UNIQUE_CODE", columnNames = "xTypePieceIdentCode"))
public class PieceIdentiteEntity implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xTypePieceIdentId")
	private Long pieceIdentiteId;
    
    @NotNull
	@Column(name = "xTypePieceIdentCode",length=16)//8
	private String pieceIdentiteCode;

    /**designation*/
    @NotNull
	@Column(name = "xTypePieceIdentDsg",length=64)
	private String pieceIdentiteDsg;

    @NotNull
    @Column(name = "xTypePieceIdentTaille",length=2)
    // @Max(99)
    private String pieceIdentiteTaille;

	@NotNull
    @Column(name = "xTypePieceIdentBoolPpTun")
    private boolean pieceIdentiteBoolPpTun;

    @NotNull
    @Column(name = "xTypePieceIdentBoolPpEtr")
    private boolean pieceIdentiteBoolPpEtr;
    

    @NotNull
    @Column(name = "xTypePieceIdentBoolPpEtrRes")
    private boolean pieceIdentiteBoolPpRes;

    @NotNull
    @Column(name = "xTypePieceIdentBoolPpEtrNonRes")
    private boolean pieceIdentiteBoolPpNonRes;

    @NotNull
    @Column(name = "xTypePieceIdentBoolPmTun")
    private boolean pieceIdentiteBoolPmTun;

	
    @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
    
	
	//private String designationTypePieceAr;
	//private String abbreviation;

	//private Boolean flagpptunisien; 
	//private Boolean FLAGPPRESIDENT;  
	//ajouter indication piece pour pp ou pm, prend la valeur PP ou PM, type enum

	// private  enum TypePersonne {
	// 	PM,
	// 	PP
	// }
	// private TypePersonne typePersonne;
   //private Boolean typePersonne;

   @JsonIgnoreProperties(value={"profession","nationalite","pieceIdentite","dociny", "docinyMand", "demandeOuvComptes" ,"demandeCloComptes", "comptePersonnePTitu" ,"comptePersonnePMand", "comptePersonneMtitu" }, allowSetters=true, allowGetters=false)
   @OneToMany(mappedBy = "pieceIdentite",fetch = FetchType.LAZY)
   @JsonIgnore

   private List<PPEntity> personnesp;
    
   
   @JsonIgnoreProperties(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","activite" }, allowSetters=true, allowGetters=false)
   @OneToMany(mappedBy = "pieceIdentite",fetch = FetchType.LAZY)
   @JsonIgnore

   private List<PMEntity> personnesm;

   @JsonIgnoreProperties(value={"typePieceIdentDoPasss" }, allowSetters=true, allowGetters=false)
   @OneToMany(mappedBy = "typePieceIdentDoPass",fetch = FetchType.LAZY)
   @JsonIgnore

   private List<TransactionEntity> transactionDoPasss;

   @JsonIgnoreProperties(value={"typePieceIdentDoPasss" }, allowSetters=true, allowGetters=false)
   @OneToMany(mappedBy = "typePieceIdentDoPass",fetch = FetchType.LAZY)
   @JsonIgnore

   private List<TransactionEntity> transactionBenPasss;


    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNationalitePaysIdFk", foreignKey = @ForeignKey(name = "FK_PIECE_NATIONALITEPAYS"), insertable = false, updatable = true)
    private NationalitePaysEntity nationalitePays;

    @OneToMany(mappedBy = "pieceIdentite")
	@JsonIgnore

	private List<DocInEntity> doins;

   
}
