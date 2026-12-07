package com.proxy.pay.models;

import java.io.Serializable;

import java.time.LocalDate;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StatutComModel implements Serializable {

	private Long statutComId;

	private String statutComCode;

	private String statutComDsg;
	
	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private LocalDate SysDate;
      
}
