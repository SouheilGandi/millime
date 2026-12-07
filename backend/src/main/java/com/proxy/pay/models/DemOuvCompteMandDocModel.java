package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DemOuvCompteMandDocModel {

	
	private Long demandeOuvCompteTmpId;

	
	private String demandeOuvCompteTmpInitiateur;

	
	private LocalDate demandeOuvCompteTmpEmisDate;

	
	private LocalDate demandeOuvCompteTmpStatutDate;

	private String demandeOuvCompteTmpInfoLibre;

	private String statutdemandeOuvCompteTmp;

	private String uniteGestion;

	private String niveauCompte;

	private String modeOuvCompte;

	private String personnep;

	private String personnem;

}


