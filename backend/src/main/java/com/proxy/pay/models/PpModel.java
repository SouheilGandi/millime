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

public class PpModel {
 
    
     private Long       ppId;
     
	 private String     ppNoPieceIdentite;
	

     private LocalDate  ppDateDelivPieceIdentite;
     
    private String      ppLieuDelivPieceIdentite;

	private String      ppAutoritePieceIdentite;
   
  
    private LocalDate   ppDateExpirePieceIdentite;
    
	private String      ppNom;

	private String      ppPrenom;

	private String      ppAliasFr;

    private String      ppNomAr;
    
    private String      ppPrenomAr;
        
     private String     ppAliasAr;
     

	 private Character  ppGenre;
	
    private LocalDate   ppDateNaissance;


    private String      ppLieuNaissance;

      
	private String      ppAdresse;

	private String      ppEmail;

	private Long        ppNoTelMobile;


    private boolean     ppBoolTun;
    

    private boolean     ppBoolResident;
    
    

    private LocalDate   ppDateDeces;

	private String      ppInfoLibre;

      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      



	/** Profession.  */ 
	private ProfessionModel         professionModel;


	/**Nationality */
     private NationaliteModel       nationaliteModel;
     
     private PieceIdentiteModel     typePieceModel;


   
}
