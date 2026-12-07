package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class TypeInsFinModel {
	
	
	private Long typeInsFinId;
	private String typeInsFinCode;
	private String typeInsFinDsg;
}

