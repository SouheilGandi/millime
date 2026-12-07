package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class InvoiceModel {
	

	private String id;
	private String clientName;
	private String clientLastname;
	private String objectOriginalAmount;
	private String objectExpiryDate;
	private String objectRef;

	private String clientMf;

	private String fromDate;
	private String toDate;

}
