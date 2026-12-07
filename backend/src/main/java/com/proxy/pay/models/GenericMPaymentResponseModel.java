package com.proxy.pay.models;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class GenericMPaymentResponseModel {
		private String resultCode;
		private String idTransaction;
		private String paymentReference;
		private String paymentDatetime;
		private String receiverReference;
		private String additionalData;
		private String description;
//added for cash out atm		
		private String errorCode;
		private String errorDesc;
		private String resultId;
		private String rqUID;

		@Builder.Default
		private Integer keyValuesLength=0;

		@Builder.Default
    	private Map<String, String> keyValues = new HashMap<>(); 
}
