package com.proxy.pay.services;

import org.springframework.stereotype.Service;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.StatutTransRepository;

import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class RoleCheckService {

    private final StatutTransRepository statutTransRepository;

   
    
    public void validate(UserContext userContext, Transaction2Model tx, TypeOpEntity operationEntity) throws MimException {
        RoleEntity operateur = userContext.getOperateur();
    
        if (!userContext.isClientMobile() && (operateur == null ||
                (operateur.getAgentPai() == null && operateur.getUniteGestion() == null))) {
            throw new MimException("CONF", 6);
        }
    
        if (!userContext.isClientMobile() && !operateur.isRoleBoolStatut()) {
            throw new MimException("CONF", 7);
        }
    
        boolean v1OK = userContext.isClientMobile()
                || hasRequiredRole(operateur, operationEntity.getTypeOpRoleV1());
    
        if (!v1OK) throw new MimException("CONF", 2, " ");
    
        // V2 role is optional
        String v2Role = operationEntity.getTypeOpRoleV2();
        boolean v2OK = (v2Role == null) || hasRequiredRole(operateur, v2Role);
    
        String statusCode = v2OK
                ? Constantes.Transaction.CodeStatut.Operation_terminee
                : Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire;
    
        tx.setStatusCode(statusCode);
    }
    
    private boolean hasRequiredRole(RoleEntity op, String expected) {
        boolean client = op.isRoleBoolClient();
        boolean backOffice = op.isRoleBoolBackOffice();
        boolean guichetier = op.isRoleBoolGuichetier();
        boolean caissier = op.isRoleBoolCaissier();
    
        return checkBooleanWithString(client, backOffice, guichetier, caissier, expected);
    }
    

    public boolean checkBooleanWithString(boolean isClient, boolean isBackoffice, boolean isGuichetier,
            boolean isCaissier, String s1) {

        if ("client".equals(s1)) {
            return isClient;
        } else if ("backoffice".equals(s1)) {
            return isBackoffice;
        } else if ("guichetier".equals(s1)) {
            return isGuichetier;
        } else if ("caissier".equals(s1)) {
            return isCaissier;
        } else {
            return false;
        }
    }


}
