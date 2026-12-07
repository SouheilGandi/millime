package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class SituationJudiciaireModel {
	
	/** The id. */
	private Long situationJudiciaireId;

	/** code */
	private String situationJudiciaireCode;

	/** Designation */
    private String situationJudiciaireDsg;


	
	
}
