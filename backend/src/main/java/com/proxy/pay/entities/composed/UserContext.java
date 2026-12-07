package com.proxy.pay.entities.composed;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.WalletEntity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserContext {
    private boolean isClientMobile;
    private String matricule;
    private RoleEntity operateur;
    private AgentEntity agent;
    private WalletEntity walletAgent;
}

