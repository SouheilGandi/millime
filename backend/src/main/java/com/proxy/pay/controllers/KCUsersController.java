package com.proxy.pay.controllers;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.models.GenericCreateResponse;
import com.proxy.pay.models.RoleDto;
import com.proxy.pay.models.UserKcDTO;
import com.proxy.pay.services.KCUserService;

import lombok.extern.slf4j.Slf4j;

// import com.wevioo.dhex.keycloak.domain.GenericCreateResponse;
// import com.wevioo.dhex.keycloak.domain.ResetPasswordRequest;
// import com.wevioo.dhex.keycloak.domain.RoleDto;
// import com.wevioo.dhex.keycloak.domain.UserDTO;
// import com.wevioo.dhex.keycloak.enumeration.RoleEnum;
// import com.wevioo.dhex.keycloak.service.UserService;

@RequestMapping(value = "/kcusers", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@RestController
@CrossOrigin
@Slf4j
public class KCUsersController {

	@Autowired
	private KCUserService userService;

	@GetMapping(path = "/users")
	public ResponseEntity<List<UserKcDTO>> findAllVisibleToUser(
			@AuthenticationPrincipal KeycloakAuthenticationToken token) {

		return ResponseEntity.ok(userService.findAllVisibleToUser(token));

	}

    @PreAuthorize("hasRole('agent')  ||  hasRole('agence')  ||  hasRole('backoffice')")
	@GetMapping(path = "/usersByAttr")
	public ResponseEntity<List<UserKcDTO>> findUsersFilterBy(@AuthenticationPrincipal Jwt jwt) {

		// Map<String, Object> allClaims = jwt.getClaims();
		// String attrValue = (String) allClaims.get("codeAgent");

		String agentAgenceBackoffice=null;
		List<String> roles =KeycloakHelper.getUserRoleFromJWT(jwt);

		if (roles.contains("agence") || roles.contains("backoffice"))
			agentAgenceBackoffice="codeAgence";
		if (roles.contains("agent"))
			agentAgenceBackoffice="codeAgent";

		if (roles.contains("backoffice"))
		  return ResponseEntity.ok(userService.findAllVisibleToUser());


		//List<String> roles = jwt.getClaimAsStringList("realm_access");

		String attrValue=KeycloakHelper.getUserAttributes().get(agentAgenceBackoffice).get(0);


		return ResponseEntity.ok(userService.findUsersFilterByAttr(agentAgenceBackoffice,attrValue));

	}
	
	// @PostMapping(path = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
	// @ResponseBody
	// public ResponseEntity<String> createUser(@RequestBody UserKcDTO userDTO,
	// 		@AuthenticationPrincipal KeycloakAuthenticationToken token) {
	// 	return ResponseEntity.ok(userService.createOrUpdate(userDTO, token));
		
	// }


	@PostMapping(path = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public GenericCreateResponse createUser(@RequestBody UserKcDTO userDTO,
			@AuthenticationPrincipal KeycloakAuthenticationToken token) throws MimException {
		return new GenericCreateResponse(userService.createOrUpdate(userDTO, token));
	}


	// @GetMapping(path = "/users/group/{group}")
	// public ResponseEntity<List<UserDTO>> findAllUsersGroup(@AuthenticationPrincipal KeycloakAuthenticationToken token,
	// 		@PathVariable("group") String group) {

	// 	return ResponseEntity.ok(userService.findAllUsersGroup(token, group));

	// }

	// @GetMapping(path = "/users/all/")
	// public List<UserDTO> findByCriteria(@RequestParam RoleEnum role) {
	// 	return userService.findByCriteria(role);
	// }

	@GetMapping(path = "/users/{id}")
	public ResponseEntity getById(@PathVariable(name = "id") String id,
			@AuthenticationPrincipal KeycloakAuthenticationToken token) {
		return ResponseEntity.ok(userService.getById(id, token));
	}

	// @GetMapping(path = "/users/byUserName/{username}/")
	// public ResponseEntity getByUserName(@PathVariable(name = "username") String username,
	// 		@AuthenticationPrincipal KeycloakAuthenticationToken token) {
	// 	return ResponseEntity.ok(userService.getByUserName(username, token));
	// }


	// @PostMapping(path = "/group")
	// public GenericCreateResponse createGroup(@RequestParam String partnerCode,
	// 		@AuthenticationPrincipal KeycloakAuthenticationToken token) {
	// 	return new GenericCreateResponse(userService.createGroupForPartner(partnerCode, token));
	// }

	@GetMapping(path = "/roles")
	public List<RoleDto> getAvailableRealmRoles(@AuthenticationPrincipal KeycloakAuthenticationToken token) {
		return userService.getAvailableRealmRoles(token);
	}

	// @PostMapping(path = "/users/{id}/roles")
	// public void createOrUpdateUserRealmRoles(@PathVariable(name = "id") String userId,
	// 		@RequestParam(required = false) List<String> roleIds,
	// 		@AuthenticationPrincipal KeycloakAuthenticationToken token) {
	// 	if (roleIds == null)
	// 		roleIds = new ArrayList<>();
	// 	userService.updateUserRealmRoles(userId, roleIds, token);
	// }

	// @PostMapping(path = "/users/{id}/reset-password")
	// public void changeUserPassword(@PathVariable(name = "id") String userId,
	// 		@RequestBody ResetPasswordRequest resetPasswordRequest,
	// 		@AuthenticationPrincipal KeycloakAuthenticationToken token) {
	// 	userService.changeUserPassword(userId, resetPasswordRequest.getNewPassword(), token);
	// }
}
