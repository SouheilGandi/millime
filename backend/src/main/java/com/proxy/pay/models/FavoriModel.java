package com.proxy.pay.models;

import java.io.Serializable;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class FavoriModel implements Serializable {

	private Long favoriId;

	private String favoriNom;
	private String favoriReference;
    private FacturierCritereModel facturierCritere ;
    private CompteModel compte;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private LocalDate SysDate;
      	
}