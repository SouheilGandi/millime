package com.proxy.pay.services;



import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.entities.MiseDispoHistEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.MiseDispoModel;


public interface MiseDispoService extends BaseService<MiseDispoEntity, MiseDispoModel,Long> {

    public MiseDispoEntity createMiseDispoFromTrans(TransactionEntity trans, RoleEntity operateur) ;

    public MiseDispoEntity getBycode(String otp) throws MimException;

    public MiseDispoHistEntity archiveMiseDispoFromTrans(MiseDispoEntity madsp);

    public MiseDispoEntity populateMiseDispoFromTrans(TransactionEntity savedTransaction, RoleEntity operateur) throws MimException;

	
}