package com.proxy.pay.services;



import java.util.List;


import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.ProviderModel;
import com.proxy.pay.models.SwitchWalletModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.models.SwitchWalletModel.SwitchWalletAddResultModel;


public interface MBPaymentService {// extends BaseService<ActiviteEntity, ActiviteModel,Long> {

    	
    GenericMPaymentResponseModel payerCommercant(Transaction2Model transaction, CompteEntity CompteDonneur,
    WalletEntity walletDonneur,RoleEntity operateur,boolean bClientMobile) throws MimException;
	
    GenericMPaymentResponseModel payerFacture(Transaction2Model transaction, CompteEntity CompteDonneur,
    WalletEntity walletDonneur,RoleEntity operateur,boolean bClientMobile) throws MimException;
    
    GenericMPaymentResponseModel transferer(Transaction2Model transaction, CompteEntity CompteDonneur,
    WalletEntity walletDonneur,RoleEntity operateur,boolean bClientMobile) throws MimException;
  
    public List<ProviderModel>  getListServiceProviders();
    public void notifyTheSwitch(SwitchWalletModel SwitchWalletAddRequest);

    public GenericMPaymentResponseModel executeTrxWithOTP(  
        Transaction2Model transaction,
    RoleEntity operateur,boolean bClientMobile
    
    );
    public RoleEntity getOperateur() throws MimException;

//  /-/ /-// ///     
    public String initSetDefault(SwitchWalletModel SwitchWallet);
    public String confirmSetDefault(SwitchWalletModel SwitchWallet);


    
    public SwitchWalletAddResultModel getIsDefault(SwitchWalletModel switchWallet);
    public SwitchWalletAddResultModel getStatus (SwitchWalletModel switchWallet);





}