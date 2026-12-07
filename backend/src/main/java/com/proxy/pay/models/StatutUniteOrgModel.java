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
public class StatutUniteOrgModel {
	
	private Long statutOperationId;

	private String statutOperationCode;

    private String statutOperationDsg;


	
	
}
