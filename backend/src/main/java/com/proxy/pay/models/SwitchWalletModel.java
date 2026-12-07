package com.proxy.pay.models;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

// @JsonInclude(Include.ALWAYS)
// @JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)



@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class SwitchWalletModel {


	private String serviceProvider;
	private String idSession;
	private String idWallet;
	private String identityType;
	private String identityValue;
	private String msisdn;
	private String fullName;
	private String otp;

// retour

	//@ToString
	// @JsonInclude(Include.ALWAYS)
	// @JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
	@AllArgsConstructor
	@Data
	@NoArgsConstructor
	@Builder
	public static class SwitchWalletAddResultModel{
		private String  resultCode;
		private String  status;

		private String idTransaction ;
	}
}
