package com.proxy.pay.services;



import java.util.List;

import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.CompteModel;
import com.proxy.pay.models.DocInYModel;
import com.proxy.pay.models.PpModel;


public interface DocINYService extends BaseService<DocInYEntity, DocInYModel,Long> {
    

    DocInYEntity addFereignKDocInY(  
        Long docinxId,
        Long personneId,
        String typeP,
        Long personneIdMand,
        Long compteId,
        Long docInYId
        )  throws Exception;

        public CompteExtended findFirstByNumTelGestion(String telgestion) throws MimException;

        public DocInYEntity findFirstByCodeAndNumPiece(String numPiece , String code, 
        String typePersonne, String codeDocinX);

        List<DocInYEntity> findByRib(String rib) throws MimException;

    
} 
