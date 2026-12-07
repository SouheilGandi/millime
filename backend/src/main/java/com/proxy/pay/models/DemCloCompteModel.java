package com.proxy.pay.models;

import java.time.LocalDate;
import java.util.List;
import com.proxy.pay.entities.CompteEntity;



public class DemCloCompteModel  {

	private Long demaCloCompteId;

	private LocalDate demCloCompteEmisDate;

	private String  demCloCompteInfoLibre;

	private StatutDemandeModel statutDemande;
	
	private UniteGestionModel uniteGestion;
	
	private CompteModel comptey;

	private MotifCloCompteModel motifCloCompte;
	private ModeCloCompteModel modeCloCompte;


}
