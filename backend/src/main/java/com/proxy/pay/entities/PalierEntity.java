package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
@Table(name = "xComPalier")
public class PalierEntity implements Serializable,Comparable<PalierEntity> {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xComPalierId")
	private Long comPalierId;

   
	@NotNull
	@Min(0)
    @Max(99)
	@Column(name = "xComPalierNo")
	private int comPalierNo; 

	@NotNull
	@Column(name = "xComPalierConstante")
	private double comPalierConstante; 

	@NotNull
	// @Min(0)
    // @Max(999)
	@Column(name = "xComPalierCoefDirect")
	private double comPalierCoefDirect; 
	
	@NotNull
	// @Min(0)
    // @Max(999)
	@Column(name = "xComPalierBorneInf")
	private BigDecimal comPalierBorneInf; 
	
	@NotNull
	// @Min(0)
    // @Max(999)
	@Column(name = "xComPalierBorneSup")
	private BigDecimal comPalierBorneSup; 


	@JsonIgnoreProperties(value = "paliers", allowSetters = true, allowGetters = false)
	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "xComIdFk", foreignKey = @ForeignKey(name = "FK_PALIER_COM"),  updatable = true)
	private ComEntity  com;






    // public boolean intersects(PalierEntity other) {   		
	// 	if (other.comPalierBorneInf.compareTo (comPalierBorneSup)  <0 && comPalierBorneInf.compareTo(comPalierBorneSup) <0  )  {
	// 	//  System.out.println(""+other.comPalierBorneInf+ "-"+ comPalierBorneSup + "==" + Math.floor((other.comPalierBorneInf-comPalierBorneSup )*1000)/1000 );
	// 	//  System.out.println( ""+comPalierBorneInf+ "-"+ other.comPalierBorneSup + "==" + Math.floor((comPalierBorneInf - other.comPalierBorneSup)*1000)/1000  );

	// 	//  System.out.println(this+ " intersects "+other);
	// 	}
    //     return  Math.floor(((other.comPalierBorneInf+0.001-comPalierBorneSup.floatValue()  )*1000)/1000) <0.0 && Math.floor(((comPalierBorneInf+0.001 - other.comPalierBorneSup.floatValue() )*1000)/1000 )< 0.0;
    // }
    
    // public boolean isAdjacent(PalierEntity other) {
    //     return (Math.abs(comPalierBorneSup.floatValue()  - other.comPalierBorneInf) < 0.001 || Math.abs(comPalierBorneInf - other.comPalierBorneSup.floatValue() ) < 0.001);
    // }

    // public double getLength() {
    //     return comPalierBorneSup.floatValue()  - comPalierBorneInf;
    // }
    @Override
    public String toString() {
        
        return "PalierEntity[comPalierId="+comPalierId +" comPalierNo="+ comPalierNo  +"   comPalierBorneInf=" + comPalierBorneInf + ", comPalierBorneSup=" + comPalierBorneSup + "]"+"\n";
    }

    @Override
    public int compareTo(PalierEntity o) {
        return comPalierBorneInf.compareTo(o.comPalierBorneInf) ;
    }

	

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

	
}

