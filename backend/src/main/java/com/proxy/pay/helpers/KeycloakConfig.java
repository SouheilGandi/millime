package com.proxy.pay.helpers;

import javax.ws.rs.client.ClientBuilder;

import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;

public class KeycloakConfig {


// keycloak.realm=millime
// keycloak.resource=app-back
// keycloak.auth-server-url=http://localhost:8080/auth
// keycloak.ssl-required=external
// keycloak.public-client=true
// keycloak.use-resource-role-mappings = true
// #keycloak.bearer-only= true
// keycloak.cors = true

    static Keycloak keycloak = null;
    //@Value( "${keycloak.auth-server-url}" )
    final static String serverUrl="http://localhost:8080/";
    public final static String realm = "millime";
    final static String clientId = "app-back";
    final static String clientSecret = "fizM3yvYbnXV9iYsmxfrvEr2kaGDrfsm";// "6ee3be62-27ed-4430-aaf9-b2c0af7950c9";
    final static String userName = "test-admin";
    final static String password = "12345aA@";


    public KeycloakConfig() {
    }

    public static Keycloak getInstance() {
        if (keycloak == null) {


   
  
            keycloak = KeycloakBuilder.builder()
                    .serverUrl(serverUrl)
                    .realm(realm)
                    .grantType(OAuth2Constants.PASSWORD)
                    .username(userName)
                    .password(password)
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .resteasyClient(ClientBuilder.newBuilder().build())
                    .build();
        }
        return keycloak;
    }
}
