package com.proxy.pay.models;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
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
public class PaysModel implements Serializable {

	

	private Long paysId;
	private String paysCode2;
	private String paysCode3;
	private String paysDsg;


	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private LocalDate SysDate;
      

}
