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
public class DocInNiveauCompteModel  {

	private NiveauCompteModel niveauCompte;
	private TypeOpModel operation;

	private DocInModel docIn;

	private String SysUser;
    private String SysAction;
	private LocalDate SysDate;

}
