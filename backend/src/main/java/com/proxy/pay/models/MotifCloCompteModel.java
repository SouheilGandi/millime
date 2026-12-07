package com.proxy.pay.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.*;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class MotifCloCompteModel {


	private Long motifCloCompteId;

	private String motifCloCompteCode;

	private String motifCloCompteDsg;

	private String SysUser;
    private String SysAction;
    private LocalDate SysDate;

}
