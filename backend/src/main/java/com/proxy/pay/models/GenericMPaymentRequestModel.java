package com.proxy.pay.models;


import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonInclude(Include.ALWAYS)
//@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class GenericMPaymentRequestModel {

	private String transactionType;
	private String motif;
	private Long   transmissionNumber;
	private String paymentReference;
	private String paymentDatetime;
	private String idSessionProvider;
	
	private String serviceProvider;
	private String serviceReceiver;
	private String qrCode;
	private String amount;
	private String additionalAmount;
	private String providerChannel;
	private String idWalletProvider;
	private String idWalletReceiver;

	private String msisdnReceiver;
	private String identityTypeReceiver;
	private String identityValueReceiver;

	private String identityTypeProvider;
	private String identityValueProvider;
	private String msisdnProvider;
	private String otp;
//added with cashoutatm
	private String idSession;
	private String idTransaction;
	private String idTerminal;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Map<String, String> keyValues;			
}
