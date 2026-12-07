package com.proxy.pay.services;

import java.util.List;

import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.keycloak.representations.idm.UserRepresentation;

import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.RoleDto;
import com.proxy.pay.models.UserKcDTO;

// import com.wevioo.dhex.keycloak.domain.RoleDto;
// import com.wevioo.dhex.keycloak.domain.UserDTO;
// import com.wevioo.dhex.keycloak.enumeration.RoleEnum;

public interface KCUserService {

	List<UserKcDTO> findAllVisibleToUser(KeycloakAuthenticationToken token);
	List<UserKcDTO> findAllVisibleToUser();

	 List<UserKcDTO> findUsersFilterByAttr(String string, String attrValue);


	

	// String createGroupForPartner(String partnerCode, KeycloakAuthenticationToken token);

	String createOrUpdate(UserRepresentation userDTO, KeycloakAuthenticationToken token);
	String createOrUpdate(UserKcDTO userKcDTO, KeycloakAuthenticationToken token) throws MimException;

	public String updateUser(String userId, UserKcDTO userDTO);

	List<RoleDto> getAvailableRealmRoles(KeycloakAuthenticationToken token);

	UserKcDTO getById(String id, KeycloakAuthenticationToken token);

	// //List<RoleDto> getAvailableRealmRoles(KeycloakAuthenticationToken token);



	// void updateUserRealmRoles(String userId, List<String> roleIds, KeycloakAuthenticationToken token);

	// UserDTO getByUserName(String userName, KeycloakAuthenticationToken token);

	// //List<UserDTO> findByCriteria(RoleEnum role);

	// void changeUserPassword(String userId, String newPassword, KeycloakAuthenticationToken token);

	//List<UserDTO> findAllUsersGroup(KeycloakAuthenticationToken token, String group);

}
