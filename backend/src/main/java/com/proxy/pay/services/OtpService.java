package com.proxy.pay.services;



import org.springframework.web.bind.annotation.RequestParam;

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.entities.OtpHistEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.OtpModel;


public interface OtpService extends BaseService<OtpEntity, OtpModel,Long> {

    public OtpEntity check(String noTelGest, String otp,Boolean onus, Double montant, Boolean checkOnly) throws MimException;
    public OtpEntity generate(String noTelGest, Double montant ) throws MimException;

    public OtpEntity getOTPEntity(String noTelGest, String otp,boolean onus) throws MimException;

    public OtpHistEntity archive(OtpEntity  otpEntity);

    public InsFinEntity getInstFinFromOTP(String otp) throws MimException ;

    public OtpEntity generateOtpNominatif(
           String noTelGest,
           Double montant,
           String codeId,
           String numId,
           String nom,
           String prenom ) throws MimException;

	
}