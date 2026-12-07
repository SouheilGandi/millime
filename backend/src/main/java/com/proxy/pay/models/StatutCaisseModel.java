package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class StatutCaisseModel {
	

	private Long xStatutCaisseId;

	private String xStatutCaisseCode;
	
	private String xStatutCaisseDsg;
	private Character statutCaisseBoolVerrou;

}

