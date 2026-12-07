package com.proxy.pay.models;

import java.io.Serializable;
import java.time.LocalDate;
import jakarta.persistence.*;

import lombok.*;

/**
 * The Class Agregateur.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgregateurModel implements Serializable {


	private Long agregateurId;

	private String agregateurCode;

	private String agregateurDsg;	

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      
	

}
