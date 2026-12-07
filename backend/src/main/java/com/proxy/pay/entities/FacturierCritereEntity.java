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
@Table(name = "xFacturierCritere",

uniqueConstraints={
    @UniqueConstraint(name="UK_FACTURIER_CRITERE",   
    columnNames={   
                "xFacturierIdFk",
                "xCritereIdFk",
            } )
    }


)
public class FacturierCritereEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xFacturierCritereId")
	private Long facturierCritereId;

    
    @NotNull
	@Column(name = "xFacturierCritereBoolDefaut")
	private Character facturierCritereBoolDefaut;

    @NotNull
	@Column(name = "xFacturierCritereBoolFavori")
	private Character facturierCritereBoolFavori;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xFacturierIdFk",foreignKey = @ForeignKey(name = "FK_FACTURIERCRITERER_FACTURIER") , updatable = true)
    private FacturierEntity facturier;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xCritereIdFk",foreignKey = @ForeignKey(name = "FK_FACTURIERCRITERER_CRITERE") , updatable = true)
    private CritereEntity critere;


	  @OneToMany(mappedBy = "facturierCritere",fetch = FetchType.LAZY)
	  @JsonIgnore
      
	  private List<TransactionEntity> transactions;

      @OneToMany(mappedBy = "facturierCritere",fetch = FetchType.LAZY)
	  @JsonIgnore
      
	  private List<FavoriEntity> favoris;
     
      @Column(name = "SysUser", length = 32)
      private String SysUser;
      @Column(name = "SysAction", length = 32)
      private String SysAction;
      @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
      @Column(name = "SysDate" )
      private LocalDate SysDate;
    

}
