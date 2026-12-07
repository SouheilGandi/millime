
package com.proxy.pay.models;



import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DemOuvCompteMandModel {


	private Long demandeOuvCompteId;

	private String demandeOuvCompteInitiateur;


	private LocalDate demandeOuvCompteEmisDate;

	private LocalDate demandeOuvCompteStatutDate;


	private String demandeOuvCompteInfoLibre;
	
	private String statutDemandeOuvCompte;
	
	private String uniteGestion;
	
	private String niveauCompte;
	
	private String modeOuvCompte;

	private String personnep;

	private String personnem;


	private String SysUser;
    private String SysAction;
    private LocalDate SysDate;

}
