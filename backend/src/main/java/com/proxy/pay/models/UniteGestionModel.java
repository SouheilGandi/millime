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

public class UniteGestionModel {
 
    
    private Long uniteGestionId;
     
	private String uniteGestionCode;	     
    private String uniteGestionDsg;
	


   
}
