package com.proxy.pay.services;

import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.WalletModel;


public interface WalletService extends BaseService<WalletEntity, WalletModel,Long> {

    public WalletEntity addFereignKWallet(  Long compteId,    Long walleetId)  throws Exception;
	public WalletEntity getWalletByCin(String cin);
	public String getNoTelGestionEtat(String tel);
	public WalletEntity getWalletByRNE(String rne);
	public String getEmailGestionEtat(String email);

	public  WalletEntity getWalletByNoTelGestion(String tel);
	public  WalletEntity getWalletByCodeAndNumId(String code,String numId);
    public CompteExtended findFirstByNumTelGestion( String telgestion) throws MimException ;

	
	
	
}