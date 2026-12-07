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
@Table(name = "wDemPointVente")
public class DemPointVente  implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** The id. */
    @Column(name = "wDemPointVenteId")
    private Long demPointVenteId;

    @NotNull
    @Column(name = "wDemPointVentePieceIdentTituNo",length = 20)
    private String demPointVentePieceIdentTituNo;
   
    @NotNull
    @Column(name = "wDemPointVenteNo",length = 20)
    private String demPointVenteNo;
    
    @NotNull
    @Column(name = "wDemPointVenteDsg", length = 64)
    private String demPointVenteDsg;

    @Column(name = "wDemPointVenteMobile", length = 13)
    private String demPointVenteMobile;

    @Column(name = "wDemPointVenteAdresse", length = 64)
    private String demPointVenteAdresse;

    @Column(name = "wDemPointVenteAffiliationNo", length = 20)
    private String demPointVenteAffiliationNo;

    @NotNull
    @Column(name = "xMccCode", length = 8)
    private String xMccCode;

    @NotNull
    @Column(name = "xTypePieceIdentTituCode", length = 8)
    private String xTypePieceIdentTituCode;
          
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypePieceIdentTituIdFk",foreignKey=@ForeignKey(name="FK_WDEMPOINTVENTE_PIECEIDENTITE"), insertable = false, updatable = true)
	private PieceIdentiteEntity  pieceIdentite;

	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xMccIdFk",foreignKey=@ForeignKey(name="FK_WDEMPOINTVENTE_MCC"), insertable = false, updatable = true)
	private MccEntity mcc;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

}


