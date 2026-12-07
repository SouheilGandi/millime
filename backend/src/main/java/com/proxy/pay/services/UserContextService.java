package com.proxy.pay.services;

import java.util.List;
import java.util.Map;


import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.repositories.RoleRepository;



@Service
@RequiredArgsConstructor
public class UserContextService {

    private final RoleRepository roleRepository;
    private final WalletService walletService;

    public UserContext resolve() throws MimException {
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();

        boolean isClientMobile = isClientMobile(attributes);
        String matricule = isClientMobile ? null : getMatricule(attributes);
        RoleEntity operateur = isClientMobile ? null : roleRepository.findFirstByRoleMatricule(matricule);

        if (!isClientMobile && operateur == null)
            throw new MimException("CONF", 6);

        AgentEntity agent = operateur != null ? operateur.getAgentPai() : null;
        WalletEntity walletAgent = null;

        if (agent != null) {
            walletAgent = walletService.getWalletByCodeAndNumId(
                    agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
                    agent.getPersonnep().getPpNoPieceIdentite());
        }

        return UserContext.builder()
                .isClientMobile(isClientMobile)
                .matricule(matricule)
                .operateur(operateur)
                .agent(agent)
                .walletAgent(walletAgent)
                .build();
    }

    private boolean isClientMobile(Map<String, List<String>> attributes) {
        return attributes == null || attributes.isEmpty() || attributes.get("pin") != null;
    }

    private String getMatricule(Map<String, List<String>> attributes) throws MimException {
        List<String> values = attributes.get("matricule");
        if (values == null || values.isEmpty())
            throw new MimException("CONF", 6);
        return values.get(0);
    }
}
