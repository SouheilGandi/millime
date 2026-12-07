package com.proxy.pay.services;




import java.util.List;

import com.proxy.pay.entities.ModeOuvCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.models.ModeOuvCloCompteModel;
import com.proxy.pay.models.ModeOuvCompteModel;


public interface ModeOuvCloCompteService extends BaseService<ModeOuvCloCompteEntity, ModeOuvCloCompteModel,Long> {

	ModeOuvCloCompteEntity addForeignKModeOCC(Long niveauCompteId, Long modeOuvCompteId, Long modeCloCompteId,
			Long modeOuvCloId) throws Exception;

    public List<NiveauCompteEntity> getNiveauxPossibles (String modeOuvCode) throws Exception ;

	
}