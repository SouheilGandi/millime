package com.proxy.pay.services;

import java.math.BigDecimal;

import com.proxy.pay.entities.ClearingCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.ClearingCompteModel;

public interface ClearingCompteService extends BaseService<ClearingCompteEntity, ClearingCompteModel, Long> {

    // public void updateClearingCompte(ClearingCompteEntity compte,
    // BigDecimal montant,
    // boolean isAffectation) throws MimException ;

    public void updateClearingCompte(String clearingNo,
                                 String direction, 
                                 BigDecimal montant,
                                 boolean isAffectation) throws MimException;

    public BigDecimal getClearingCompteSolde(String clearingNo,
                                 String direction,
                                 boolean isAffectation) throws MimException ;



	
}