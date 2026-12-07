package com.proxy.pay.security;

import feign.RequestInterceptor;
import org.keycloak.KeycloakSecurityContext;
//import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * @author Zied BEN ROMDHANE
 *
 * pour l'ingerction de bearer dans les appels de open fiegn
 */
public class RequestIntercepterClass {

    // @Bean
    // @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    // public RequestInterceptor requestIntercepter() {
    //     return resquestTemplate -> {
    //         KeycloakSecurityContext securityContext = getKeycloakSecurityContext();
    //        // System.out.println("test");
    //         resquestTemplate.header("Authorization", "Bearer " + securityContext.getTokenString());
    //     };
    // }

    // private KeycloakSecurityContext getKeycloakSecurityContext() {
    //     Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    //     if (authentication == null) {
    //         throw new IllegalStateException("cannot set authorisation");
    //     } else if (!KeycloakAuthenticationToken.class.isAssignableFrom(authentication.getClass())) {
    //         throw new IllegalStateException("cannot set authorisation");
    //     } else {
    //         KeycloakAuthenticationToken token = (KeycloakAuthenticationToken) authentication;
    //         KeycloakSecurityContext context = token.getAccount().getKeycloakSecurityContext();
    //         return context;
    //     }
    // }


}
