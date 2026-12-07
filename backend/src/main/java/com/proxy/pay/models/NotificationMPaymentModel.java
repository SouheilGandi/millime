package com.proxy.pay.models;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonInclude(Include.ALWAYS)
@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)



@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class NotificationMPaymentModel {

	//End point : @IP/api/Notification-MPayment

	private String 	TransactionType;
	private String 	Motif;	
	private Long 	TransmissionNumber;
	
	private String  IdTransaction;
	private String 	PaymentReference;
	private String 	PaymentDatetime;
	private String  IdSession;	
	//private String 	IdSessionProvider;
	private String 	ServiceProvider;
	private String 	ServiceReceiver;
	private String 	QrCode;

	@JsonProperty("OTP")
	private String 	OTP ; 

	private String	IdTerminal;
	private String 	Amount;
	private String 	AdditionalAmount;
	private String 	ProviderChannel;
	
	private String 	IdWalletProvider;
	private String 	IdentityTypeProvider;
	private String  IdentityValueProvider;
	
	private String 	MsisdnProvider;
	private String 	IdWalletReceiver;
	private String 	IdentityTypeReceiver;
	private String 	IdentityValueReceiver;
	private String 	MsisdnReceiver;

}
