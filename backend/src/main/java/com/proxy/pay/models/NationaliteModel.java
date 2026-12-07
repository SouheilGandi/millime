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
public class NationaliteModel {
	
	/** The id. */
	private Long nationaliteId;

	/** code */
	private Integer nationaliteCodeNum;

	/** code Alpha */
    private String nationaliteCodeAlpha;

	/** designation*/
	private String nationaliteDsg;
	
	
}
