package com.proxy.pay.models;


import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class PieceIdentiteModel {

	private String pieceIdentiteCode;

	private String pieceIdentiteDsg;

    private Integer pieceIdentiteTaille;

    private boolean pieceIdentiteBoolPpTun;

    private boolean pieceIdentiteBoolPpEtr;

    private boolean pieceIdentiteBoolPpRes;

    private boolean pieceIdentiteBoolPpNonRes;


    private boolean pieceIdentiteBoolPmTun;

	
	private String SysUser;
    private String SysAction;
    private LocalDate SysDate;

	
	
	
}
