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
public class DocInModel {

    private Long docInId ;

   
	/**  code*/
	private String docInCode;

	/** Description*/
	private String docInDsg;

   
    private boolean docInBoolSignTitul;
    

   
    private boolean docInBoolPm;

    
    private boolean docInBoolMandataire;

  
    private boolean docInBoolHeritier;

    private Integer docInDelaiRelance;


      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      
	
	
}
