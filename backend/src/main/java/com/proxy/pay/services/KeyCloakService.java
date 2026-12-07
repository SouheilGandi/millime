package com.proxy.pay.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.KeycloakConfig;
import com.proxy.pay.models.UserDTO;

@AllArgsConstructor
@Service
@Slf4j
public class KeyCloakService {

  
    //@Value("${passwordResetLifeSpanSeconds}")
    //private int passwordResetLifeSpanSeconds=43200;

	public void updateUserRealmRoles(String userId, List<String> roles, KeycloakAuthenticationToken token) {

	//	List<RoleRepresentation> existantRoles = getUserRoles(userId, Optional.of(token));
        // Handling possible null values by using ofNullable
        List<RoleRepresentation> existantRoles = getUserRoles(userId, Optional.ofNullable(token));


		List<String> rolesToAdd = roles.stream()
				.filter(roleId -> existantRoles.stream().noneMatch(existantRole -> existantRole.getId().equals(roleId)))
				.collect(Collectors.toList());

		List<String> rolesToRemove = existantRoles.stream()
				.filter(existantRole -> !roles.contains(existantRole.getId()))
				// ignore offline_access and uma_authorization
				.filter(role -> !role.getName().equals("offline_access") && !role.getName().equals("uma_authorization") && !role.getName().equals("default-roles-millime") )
				.map(role -> role.getId()).collect(Collectors.toList());

                addRoles(userId, rolesToAdd, Optional.ofNullable(token));

		removeRoles(userId, rolesToRemove,Optional.ofNullable(token));
       

	}

    public void addRoles(String userId, List<String> newRoleIds, Optional<KeycloakAuthenticationToken> token) {


		RealmResource realmResource = KeycloakConfig.getInstance().realm(KeycloakConfig.realm);

		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();
		Map<String, RoleRepresentation> availableRolesById = roleScopeResource.listAvailable().stream()
				.collect(Collectors.toMap(role -> role.getId(), role -> role));

		List<RoleRepresentation> rolesToAdd = newRoleIds.stream().map(roleId -> {
			RoleRepresentation roleRep = availableRolesById.get(roleId);
			if (roleRep == null)
                try {
                    throw new MimException("KEYCLOAK",1);
                } catch (MimException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
						//String.format("roleId:%s can't be added to user: %s", roleId, userId));
			return roleRep;
		}).collect(Collectors.toList());

		roleScopeResource.add(rolesToAdd);
	}

	public void removeRoles(String userId, List<String> roleIds, Optional<KeycloakAuthenticationToken> token) {

		RealmResource realmResource = KeycloakConfig.getInstance().realm(KeycloakConfig.realm);
		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();

		Map<String, RoleRepresentation> existantRolesById = roleScopeResource.listAll().stream()
				.collect(Collectors.toMap(role -> role.getId(), role -> role));

		List<RoleRepresentation> rolesToAdd = roleIds.stream().map(roleId -> {
			RoleRepresentation roleRep = existantRolesById.get(roleId);
			if (roleRep == null)
                try {
                    throw new MimException("KEYCLOAK",1);
                } catch (MimException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
						//String.format("roleId:%s can't be removed from user: %s", roleId, userId));
			return roleRep;
		}).collect(Collectors.toList());

		roleScopeResource.remove(rolesToAdd);

	}

	public List<RoleRepresentation> getUserRoles(String userId, Optional<KeycloakAuthenticationToken> token) {

         
		RealmResource realmResource = KeycloakConfig.getInstance().realm(KeycloakConfig.realm);
        //keyclockClient.realm(realm);

		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();

		return roleScopeResource.listAll();
	}


    ///creation utilisateur v2 
    public String createUser(UserRepresentation user, Optional<String> groupId) {

        // RealmResource realmResource = keycloakServiceClient.realm(realm);
        UsersResource usersRessource = getInstance(); // realmResource.users();
        String userId = null;
        // usersRessource.search(@QueryParam("email")"noreply@example.com");
        // List<UserRepresentation> search(@QueryParam("username") String username,
        // @QueryParam("exact") Boolean exact);
        try (javax.ws.rs.core.Response response = usersRessource.create(user);) {

            // 409 => conflict user already exists / mail already exists ...
            if (response.getStatus() == 409) {
                // treatKeycloakError(response);
                log.info("Create keycloak user failure ");
                return null;
            } else if (response.getStatus() != 201) {
                throw new RuntimeException(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + ": keycloak status is "
                        + response.getStatus());

            }

            userId = CreatedResponseUtil.getCreatedId(response);

            UserResource userResource = usersRessource.get(userId);
            if (groupId.isPresent())
                userResource.joinGroup(groupId.get());
            log.info("Created userId {} and affected to group {} ", userId, groupId);
       //     userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"),43200);// passwordResetLifeSpanSeconds);

            return userId;

        } catch (Exception e) {
            log.info("Create keycloak user failed: " + user != null ? user.getUsername() : "empty user");

            if (userId != null)
                return userId;
            else
                return "";

        }
    }


    public Response addUser(UserDTO userDTO) {
        CredentialRepresentation credential = Credentials
                .createPasswordCredentials(userDTO.getPassword());
        UserRepresentation user = new UserRepresentation();
        user.setUsername(userDTO.getUserName());
        user.setFirstName(userDTO.getFirstname());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmailId());
        user.setCredentials(Collections.singletonList(credential));
        user.setEnabled(true);

        UsersResource instance = getInstance();
        System.out.println("Before response");

        Response response = instance.create(user);
        System.out.println("After response" + response);
        return response;
    }

    public static List<UserRepresentation> staticGetUser(String userName) {
        UsersResource usersResource = staticGetInstance();
        List<UserRepresentation> user = usersResource.search(userName, true);
        return user;

    }

    public List<UserRepresentation> getUser(String userName) {
        UsersResource usersResource = getInstance();
        List<UserRepresentation> user = usersResource.search(userName, true);
        return user;

    }

    public void updateUser(String userId, UserDTO userDTO) {
        CredentialRepresentation credential = Credentials
                .createPasswordCredentials(userDTO.getPassword());

        UserRepresentation user = new UserRepresentation();
        user.setUsername(userDTO.getUserName());
        user.setFirstName(userDTO.getFirstname());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmailId());
        user.setCredentials(Collections.singletonList(credential));

        UsersResource usersResource = getInstance();
        usersResource.get(userId).update(user);
    }

    public void deleteUser(String userId) {
        UsersResource usersResource = getInstance();
        usersResource.get(userId)
                .remove();
    }

    public void sendVerificationLink(String userId) {
        UsersResource usersResource = getInstance();
        usersResource.get(userId)
                .sendVerifyEmail();
    }

    public void sendResetPassword(String userId) {
        UsersResource usersResource = getInstance();

        usersResource.get(userId)
                .executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"));
    }

    public static UsersResource staticGetInstance() {
        return KeycloakConfig.getInstance().realm(KeycloakConfig.realm).users();
    }

    public UsersResource getInstance() {
        return KeycloakConfig.getInstance().realm(KeycloakConfig.realm).users();
    }


	public List<RoleRepresentation> getAllRealmRoles() {
		return KeycloakConfig.getInstance().realm(KeycloakConfig.realm).roles().list();
	}


 public  Map<String, List<String>> getUserAttributes( String login ) {
        UsersResource usersResource = getInstance();
        List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);

        UserRepresentation userCheck = users.get(0);
        if (userCheck!=null)
            return userCheck.getAttributes() ;


        return null;
    }


    public  String getUserAttribute( String login,String attr ) {



    //     log.info("Searching by username: {} (exact {})", login, true);
    // List<UserRepresentation> users = keycloak.realm("millime")
    //   .users()
    //   .searchByUsername(login, true);

    // log.info("Users found by username {}", users.stream()
    //   .map(user -> user.getUsername())
    //   .collect(Collectors.toList()));


        UsersResource usersResource = getInstance();
       // List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);
        List<UserRepresentation> users=usersResource.searchByUsername(login, true);

        if (users.size()!=1)
            return null;
        UserRepresentation userCheck = users.get(0);
        if (userCheck!=null){
            Map<String, List<String>> attributes = userCheck.getAttributes();
            if (attributes != null && attributes.size() != 0){
                return (attributes.get(attr) != null) ? attributes.get(attr).get(0) : null;
        }

    }

        return null;
    
    
}



    public  void  setUserAttribute( String login,String attr, String value ) {

        UsersResource usersResource = getInstance();
        List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);

        UserRepresentation userCheck = users.get(0);

        if (userCheck==null)
            return;

      if ( attr != null && userCheck != null) {
        Map<String, List<String>> attributes = userCheck.getAttributes();
        if (attributes == null) {
            attributes = new HashMap<>();
        }

        attributes.put(attr, List.of(value));
        userCheck.setAttributes(attributes);
    }
        String userID = userCheck.getId();
        UserResource userResource =   usersResource.get (userID); //realm("MYREALM").users().get(userID);
                                                
        userResource.update(userCheck); // if you changed any other values on the user

    }


    public void changeUserPasswordAndPin( String login, 
                                    String newPassword, 
                                    String pin,
                                    KeycloakAuthenticationToken token, 

                                    @Nullable Boolean... temp) {
        
        Boolean[] tempo = Optional.ofNullable(temp).orElse(new Boolean[1]);     
        UsersResource usersResource = getInstance();
        List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);

        UserRepresentation userCheck = users.get(0);

        // if (pin != null &&userCheck!=null)
        // userCheck.setAttributes(  userCheck.getAttributes() );

      // Check for null values and add the attribute
      if (pin != null && userCheck != null) {
        Map<String, List<String>> attributes = userCheck.getAttributes();
        if (attributes == null) {
            attributes = new HashMap<>();
        }

        attributes.put("pin", List.of(pin));
        userCheck.setAttributes(attributes);
    }
        String userID = userCheck.getId();
        UserResource userResource =   usersResource.get (userID); //realm("MYREALM").users().get(userID);

        if (newPassword != null && newPassword.length()!= 0){
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(tempo[0]);   
            userResource.resetPassword(credential); // resets the password
 
        }

        log.info("Updating user, temporary pass is "+tempo[0]);
        userResource.update(userCheck); // if you changed any other values on the user


    }

    public void changeUserPassword( String login, 
                                    String newPassword, 
                                    KeycloakAuthenticationToken token, 

                                    @Nullable Boolean... temp) {
        
        Boolean[] tempo = Optional.ofNullable(temp).orElse(new Boolean[1]);
     
        UsersResource usersResource = getInstance();

        List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);

        UserRepresentation userCheck = users.get(0);
        String userID = userCheck.getId();
        UserResource userResource =   usersResource.get (userID); //realm("MYREALM").users().get(userID);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(newPassword);
        credential.setTemporary(tempo[0]);

        log.info("Updating user, temp pass is "+tempo[0]);
        userResource.update(userCheck); // if you changed any other values on the user
        userResource.resetPassword(credential); // resets the password

    }
 
    public String getUserIdFromLogin ( String login ) {
        
     
        UsersResource usersResource = getInstance();

        List<UserRepresentation> users=usersResource.search(login, null, null, null, 0, 12);

        UserRepresentation userCheck = users.get(0);
        return userCheck.getId();
        //UserResource userResource =   usersResource.get (userID); //realm("MYREALM").users().get(userID);


    }

}
