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

public class CaisseModel {
 
    
     private Long CaisseId;
     
	 private String caisseCode;
	


     
    private String caisseDsg;
	
	private DeviseModel deviseModel;


	
     private UniteGestionModel uniteGestionModel;

   
}
