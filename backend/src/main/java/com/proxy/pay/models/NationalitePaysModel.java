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
public class NationalitePaysModel implements Serializable {


	private Long nationalitePaysId;
	   private Long paysId;

	   private Long nationaliteId;





	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private LocalDate SysDate;
      
}
