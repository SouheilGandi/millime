package com.proxy.pay.services;




import com.proxy.pay.entities.AgenceEntity;

import com.proxy.pay.models.AgenceModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface AgenceService extends BaseService<AgenceEntity, AgenceModel,Long> {
    AgenceEntity addFereignInsFin(Long insFinId,Long statutId, Long agenceId) throws Exception;

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // 	return ppRepository.findByNom(nom);
@Transactional
void updateExpiredAgences(List<AgenceEntity> agences);
}