package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class InsFinModel {
	
	private Long insFinId;

	private String insFinCode;

	private String insFinDsg;

	private String insFinAdresse;

	private Long insFinNoTel;


	private boolean insFinBoolCompSibtel;
	

	private boolean insFinBoolCompMonetique;


	private boolean insFinBoolCompMobile;


}