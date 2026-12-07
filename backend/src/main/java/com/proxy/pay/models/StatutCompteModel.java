package com.proxy.pay.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.*;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class StatutCompteModel {
	
	/** The id. */
	private Long statutCompteId;

	/** code */
	private String statutCompteCode;

	/** Designation */
    private String statutCompteDsg;


	
	
}
