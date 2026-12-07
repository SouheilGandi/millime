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
public class DemandeOuvCompteTmpModel {


	private Long demandeOuvCompteTmpId;

    private String yDemandeOuvCompteTmpInitiateur;
    
	private LocalDate demandeOuvCompteTmpEmisDate;

	private LocalDate demandeOuvCompteTmpStatutDate;

    private String demandeOuvCompteTmpInfoLibre;

    private String statutdemandeOuvCompteTmp;

    private String uniteGestion;

    private String niveauCompte;

    private String modeOuvCompte;

    private String personnep;

    private String personnem;

      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      
	
	
}
