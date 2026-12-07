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

public class PmModel {
     private Long pmId;
	private String pmNoPieceIdentite;
    private LocalDate pmDateDelivPieceIdentite;
    private String ppmLieuDelivPieceIdentite;

	private String pmAutoritePieceIdentite;
    
    private LocalDate pmDateExpirePieceIdentite;
	private String pmRaisonSociale;
	private String pmSigle;
	private String pmRaisonSocialeAr;
	private String pmSigleAr;
    private LocalDate pmDateCreation;
 	private String pmLieuCreation;
    
	private String pmAdresse;
	private String pmEmail;
	private Long pmNoTel;

    private boolean pmBoolTun;
    

    private boolean pmBoolResident;
    
    
	private LocalDate pmDateFinActivite;

	private String ppInfoLibre;

      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      

    private NationaliteModel nationaliteModel;
     
    private PieceIdentiteModel typePieceModel;

    private SituationJudiciaireModel situationJudiciaireModel;
    private FormeJuridiqueModel formeJuridiqueModel;
    private ActiviteModel activiteModel;

    
}
