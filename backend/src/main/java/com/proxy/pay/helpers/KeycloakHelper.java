package com.proxy.pay.helpers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.ws.rs.ClientErrorException;
import javax.ws.rs.core.Response;

import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.keycloak.KeycloakPrincipal;
import org.keycloak.KeycloakSecurityContext;
import org.keycloak.OAuth2Constants;
import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.ClientResource;
import org.keycloak.admin.client.resource.GroupResource;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.ScopePermissionResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.IDToken;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.ClientScopeRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.ManagementPermissionReference;
import org.keycloak.representations.idm.ManagementPermissionRepresentation;
import org.keycloak.representations.idm.ProtocolMapperRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.authorization.DecisionStrategy;
import org.keycloak.representations.idm.authorization.GroupPolicyRepresentation;
import org.keycloak.representations.idm.authorization.Logic;
import org.keycloak.representations.idm.authorization.RolePolicyRepresentation;
import org.keycloak.representations.idm.authorization.ScopePermissionRepresentation;
import org.keycloak.representations.idm.authorization.UserPolicyRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.proxy.pay.exception.InternalErrorException;
import com.proxy.pay.exception.PermissionDeniedException;
import com.proxy.pay.exception.RestException;
import com.proxy.pay.services.KeyCloakService;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class KeycloakHelper {

	// @Value("${keycloak.auth-server-url}")
	private String authServerUrl;

	// @Value("${keycloak.realm}")
	private String realm;

	// @Value("${keycloakServiceClient.clientId}")
	private String clientId;

	// Get client secret from the Keycloak admin console (in the credential tab)
	// @Value("${keycloakServiceClient.clientSecret}")
	private String clientSecret;

	// @Value("${passwordResetLifeSpanSeconds}")
	private int passwordResetLifeSpanSeconds;

	private String realmManagementClientUUID;

	Keycloak keycloakServiceClient;

	@Autowired
	ObjectMapper objectMapper;

	// @PostConstruct
	// void init() {
	// keycloakServiceClient = KeycloakBuilder.builder().serverUrl(authServerUrl)
	// .grantType(OAuth2Constants.CLIENT_CREDENTIALS).realm(realm).clientId(clientId)
	// .clientSecret(clientSecret).resteasyClient(new
	// ResteasyClientBuilder().connectionPoolSize(10).build())
	// .build();

	// realmManagementClientUUID =
	// getSignleClientByClientId("realm-management").getId();

	// }

	

	@AllArgsConstructor
	@Getter
	@Setter
	@NoArgsConstructor
	public static class KeycloakErrorEntity {
		// different apis return different error entities ..., this is a sum of the ones
		// we use
		// some of them may be null

		public String errorMessage;

		@JsonProperty("error_description")
		public String errorDescription;
	}

	public String createUser(UserRepresentation user, Optional<String> groupId) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);
		UsersResource usersRessource = realmResource.users();
		String userId;
		try (Response response = usersRessource.create(user);) {

			// 409 => conflict user already exists / mail already exists ...
			if (response.getStatus() == 409) {
				treatKeycloakError(response);
			}
			if (response.getStatus() != 201)
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, null, null);

			userId = CreatedResponseUtil.getCreatedId(response);
		}

		UserResource userResource = usersRessource.get(userId);
		if (groupId.isPresent())
			userResource.joinGroup(groupId.get());
		log.info("Created userId {} and affected to group {} ", userId, groupId);
		// userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"),
		// passwordResetLifeSpanSeconds);

		return userId;
	}

	private void treatKeycloakError(Response response) {
		InputStream is = (InputStream) response.getEntity();
		try {

			String resString = new String(is.readAllBytes(), StandardCharsets.UTF_8);
			KeycloakErrorEntity res = objectMapper.readerFor(KeycloakErrorEntity.class).readValue(resString);

			String errMsg = null;

			if (res.getErrorMessage() != null)
				errMsg = res.getErrorMessage();
			else
				errMsg = res.getErrorDescription();

			throw new RestException(HttpStatus.BAD_REQUEST, "Keycloak Error", errMsg);

		} catch (IOException e) {
			throw new InternalErrorException("Error : " + e.getMessage());
		}
	}

	public String createGroup(String groupName) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);

		GroupRepresentation groupRep = new GroupRepresentation();
		groupRep.setName(groupName);
		String groupId;

		try (Response groupAddResponse = realmResource.groups().add(groupRep);) {

			if (groupAddResponse.getStatus() == 409) {
				treatKeycloakError(groupAddResponse);
			}

			groupId = CreatedResponseUtil.getCreatedId(groupAddResponse);
		}

		return groupId;

	}

	public void assignAdminToGroup(String adminId, String groupId) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		// create a User policy
		UserPolicyRepresentation userPolicyRepresentation = new UserPolicyRepresentation();
		userPolicyRepresentation.setDecisionStrategy(DecisionStrategy.UNANIMOUS);
		userPolicyRepresentation.setLogic(Logic.POSITIVE);
		userPolicyRepresentation.setName("user-policy-" + adminId);
		userPolicyRepresentation.setType("user");
		Set<String> upUsers = new HashSet<>();
		upUsers.add(adminId);
		userPolicyRepresentation.setUsers(upUsers);
		String userPolicyId;

		try (Response userPolicyAddResp = realmResource.clients().get(realmManagementClientUUID).authorization()
				.policies().user().create(userPolicyRepresentation);) {

			userPolicyId = userPolicyAddResp.readEntity(UserPolicyRepresentation.class).getId();

		}

		// assign manage-members permission for this group to the admin (using the newly
		// created user policy)
		GroupResource groupRes = realmResource.groups().group(groupId);
		groupRes.setPermissions(new ManagementPermissionRepresentation(true));

		ManagementPermissionReference permissions = groupRes.getPermissions();
		String manageMembersPermissionId = permissions.getScopePermissions().get("manage-members");

		ScopePermissionResource manageMembersResource = realmResource.clients().get(realmManagementClientUUID)
				.authorization().permissions().scope().findById(manageMembersPermissionId);

		ScopePermissionRepresentation manageMembersResourceRep = manageMembersResource.toRepresentation();
		manageMembersResourceRep.addPolicy(userPolicyId);
		manageMembersResource.update(manageMembersResourceRep);

	}

	public GroupRepresentation getGroupByName(String groupName) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);

		List<GroupRepresentation> groupsByName = realmResource.groups().groups().stream()
				.filter(g -> g.getName().equals(groupName)).collect(Collectors.toList());

		// we enforce that there exist one and only one group for each partner
		if (groupsByName.isEmpty()) {
			throw new InternalErrorException("group " + groupName + " does not exist");
		}
		if (groupsByName.size() > 1) {
			throw new InternalErrorException("more than one group with the name " + groupName);
		}

		return groupsByName.get(0);
	}

	public void assignRealmManagementClientRoleToUser(String roleName, String userId) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		ClientResource realmManagement = realmResource.clients().get(realmManagementClientUUID);

		RoleMappingResource userRoles = realmResource.users().get(userId).roles();
		RoleRepresentation newRole = realmManagement.roles().get(roleName).toRepresentation();

		userRoles.clientLevel(realmManagementClientUUID).add(List.of(newRole));

	}

	public String createGroupPolicy(String groupId, String groupName) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		GroupPolicyRepresentation groupPolicyRepresentation = new GroupPolicyRepresentation();
		groupPolicyRepresentation.addGroup(groupId);
		groupPolicyRepresentation.setName(groupName + "-group-policy");

		try (Response groupPolicyAddResp = realmResource.clients().get(realmManagementClientUUID).authorization()
				.policies().group().create(groupPolicyRepresentation);) {

			return groupPolicyAddResp.readEntity(GroupPolicyRepresentation.class).getId();

		}
	}

	public String createRealmRolePolicy(String role, String policyName) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		RolePolicyRepresentation rolePolicyRepresentation = new RolePolicyRepresentation();
		rolePolicyRepresentation.addRole(role);
		rolePolicyRepresentation.setName(policyName);

		try (Response groupPolicyAddResp = realmResource.clients().get(realmManagementClientUUID).authorization()
				.policies().role().create(rolePolicyRepresentation);) {
			// TODO change to the thing
			return CreatedResponseUtil.getCreatedId(groupPolicyAddResp);

		}
	}

	// FIXME: currently this replaces the old polices rather than add to them.
	public void assignPolicesToGroupPermission(List<String> policesId, String groupId, String groupPermissionName) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		GroupResource groupRes = realmResource.groups().group(groupId);
		if (!groupRes.getPermissions().isEnabled())
			groupRes.setPermissions(new ManagementPermissionRepresentation(true));

		ManagementPermissionReference permissions = groupRes.getPermissions();
		String manageMembersPermissionId = permissions.getScopePermissions().get(groupPermissionName);

		ScopePermissionResource manageMembersResource = realmResource.clients().get(realmManagementClientUUID)
				.authorization().permissions().scope().findById(manageMembersPermissionId);

		ScopePermissionRepresentation manageMembersResourceRep = manageMembersResource.toRepresentation();
		policesId.forEach(policyId -> manageMembersResourceRep.addPolicy(policyId));
		manageMembersResource.update(manageMembersResourceRep);
	}

	public String getPolicyByName(String policyName) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		return realmResource.clients().get(realmManagementClientUUID).authorization().policies().findByName(policyName)
				.getId();
	}

	public List<RoleRepresentation> getAllRealmRoles() {
		return keycloakServiceClient.realm(realm).roles().list();
	}

	public void addRoles(String userId, List<String> newRoleIds, Optional<KeycloakAuthenticationToken> token) {
		Keycloak keyclockClient;

		if (token.isPresent())
			keyclockClient = Keycloak.getInstance(authServerUrl, realm, clientId,
					token.get().getAccount().getKeycloakSecurityContext().getTokenString());
		else
			keyclockClient = keycloakServiceClient;

		RealmResource realmResource = keyclockClient.realm(realm);

		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();
		Map<String, RoleRepresentation> availableRolesById = roleScopeResource.listAvailable().stream()
				.collect(Collectors.toMap(role -> role.getId(), role -> role));

		List<RoleRepresentation> rolesToAdd = newRoleIds.stream().map(roleId -> {
			RoleRepresentation roleRep = availableRolesById.get(roleId);
			if (roleRep == null)
				throw new PermissionDeniedException(
						String.format("roleId:%s can't be added to user: %s", roleId, userId));
			return roleRep;
		}).collect(Collectors.toList());

		roleScopeResource.add(rolesToAdd);
	}

	public void removeRoles(String userId, List<String> roleIds, Optional<KeycloakAuthenticationToken> token) {
		Keycloak keyclockClient;

		if (token.isPresent())
			keyclockClient = Keycloak.getInstance(authServerUrl, realm, clientId,
					token.get().getAccount().getKeycloakSecurityContext().getTokenString());
		else
			keyclockClient = keycloakServiceClient;

		RealmResource realmResource = keyclockClient.realm(realm);

		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();

		Map<String, RoleRepresentation> existantRolesById = roleScopeResource.listAll().stream()
				.collect(Collectors.toMap(role -> role.getId(), role -> role));

		List<RoleRepresentation> rolesToAdd = roleIds.stream().map(roleId -> {
			RoleRepresentation roleRep = existantRolesById.get(roleId);
			if (roleRep == null)
				throw new PermissionDeniedException(
						String.format("roleId:%s can't be removed from user: %s", roleId, userId));
			return roleRep;
		}).collect(Collectors.toList());

		roleScopeResource.remove(rolesToAdd);

	}

	public List<RoleRepresentation> getUserRoles(String userId, Optional<KeycloakAuthenticationToken> token) {
		Keycloak keyclockClient;

		if (token.isPresent())
			keyclockClient = Keycloak.getInstance(authServerUrl, realm, clientId,
					token.get().getAccount().getKeycloakSecurityContext().getTokenString());
		else
			keyclockClient = keycloakServiceClient;

		RealmResource realmResource = keyclockClient.realm(realm);

		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();

		return roleScopeResource.listAll();
	}

	@AllArgsConstructor
	@Getter
	@Setter
	public static class UserRoleDesc {
		public List<RoleRepresentation> all;
		public List<RoleRepresentation> available;
	}

	public UserRoleDesc getUserRealmRoles(String userId) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		RoleScopeResource roleScopeResource = realmResource.users().get(userId).roles().realmLevel();

		List<RoleRepresentation> existantRoles = roleScopeResource.listAll();
		List<RoleRepresentation> availableRoles = roleScopeResource.listAvailable();

		return new UserRoleDesc(existantRoles, availableRoles);

	}

	public void updateUser(UserRepresentation user) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);
		try {
			realmResource.users().get(user.getId()).update(user);
		} catch (ClientErrorException e) {
			treatKeycloakError(e.getResponse());
		}

	}

	public UserRepresentation getUserById(String id) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);

		return realmResource.users().get(id).toRepresentation();
	}

	public Optional<UserRepresentation> getUserByUserName(String username) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		List<UserRepresentation> users = realmResource.users().search(username);

		if (users.size() > 1)
			throw new InternalErrorException("there should be only one user with username " + username);
		if (users.isEmpty())
			return Optional.empty();

		return Optional.of(users.get(0));
	}

	public List<UserRepresentation> findUsersByCriteria(String role) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);
		Set<UserRepresentation> usersByRole = realmResource.roles().get(role).getRoleUserMembers();
		return usersByRole.stream().collect(Collectors.toList());

	}

	public List<ClientScopeRepresentation> getClientScopeRepresentationByName(String name) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		return realmResource.clientScopes().findAll().stream().filter(cs -> cs.getName().equals(name))
				.collect(Collectors.toList());
	}

	public String createUserAttributeClientScope(String name, List<String> attributes) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		ClientScopeRepresentation clientScopeRepresentation = new ClientScopeRepresentation();

		clientScopeRepresentation.setName(name);
		clientScopeRepresentation.setProtocol("openid-connect");
		clientScopeRepresentation
				.setAttributes(Map.of("include.in.token.scope", "true", "display.on.consent.screen", "false"));

		List<ProtocolMapperRepresentation> protocolMappers = attributes.stream().map(att -> buildProtocolMapper(att))
				.collect(Collectors.toList());

		clientScopeRepresentation.setProtocolMappers(protocolMappers);

		try (Response resp = realmResource.clientScopes().create(clientScopeRepresentation);) {
			return CreatedResponseUtil.getCreatedId(resp);
		}

	}

	private ProtocolMapperRepresentation buildProtocolMapper(String attribute) {
		ProtocolMapperRepresentation protocolMapperRepresentation = new ProtocolMapperRepresentation();
		protocolMapperRepresentation.setName(attribute);
		protocolMapperRepresentation.setProtocolMapper("oidc-usermodel-attribute-mapper");

		Map<String, String> protocolMapperConfig = new HashMap<>();

		protocolMapperConfig.put("userinfo.token.claim", "true");
		protocolMapperConfig.put("user.attribute", attribute);
		protocolMapperConfig.put("id.token.claim", "true");
		protocolMapperConfig.put("access.token.claim", "true");
		protocolMapperConfig.put("claim.name", attribute);
		protocolMapperConfig.put("jsonType.label", "String");

		protocolMapperRepresentation.setConfig(protocolMapperConfig);
		protocolMapperRepresentation.setProtocol("openid-connect");

		return protocolMapperRepresentation;
	}

	public ClientRepresentation getSignleClientByClientId(String clientId) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		List<ClientRepresentation> clients = realmResource.clients().findByClientId(clientId);
		if (clients.size() != 1)
			throw new InternalErrorException(
					String.format("expected one client with clientId: %s, found %d", clientId, clients.size()));
		return clients.get(0);
	}

	public void assignClientScopeToClient(String clientScopeId, String clientUUID) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);
		realmResource.clients().get(clientUUID).addDefaultClientScope(clientScopeId);
	}

	public void createRealmRole(String roleName) {
		RealmResource realmResource = keycloakServiceClient.realm(realm);

		RoleRepresentation roleRepresentation = new RoleRepresentation();
		roleRepresentation.setClientRole(false);
		roleRepresentation.setComposite(false);
		roleRepresentation.setName(roleName);

		realmResource.roles().create(roleRepresentation);
	}

	public Optional<RoleRepresentation> findRealmRoleByName(String roleName) {
		try {

			RealmResource realmResource = keycloakServiceClient.realm(realm);

			return Optional.of(realmResource.roles().get(roleName).toRepresentation());

		} catch (Exception e) {
			log.error("An exception has been thrown when try to retrieve roles list", e);
			return Optional.empty();
		}
	}

	// NOTE: currently this replaces the old polices rather than add to them.
	public void assignPolicesToRolePermission(List<String> policesId, String roleName, String rolePermissionName) {

		RealmResource realmResource = keycloakServiceClient.realm(realm);

		RoleResource roleRes = realmResource.roles().get(roleName);
		if (!roleRes.getPermissions().isEnabled())
			roleRes.setPermissions(new ManagementPermissionRepresentation(true));

		ManagementPermissionReference permissions = roleRes.getPermissions();
		String manageMembersPermissionId = permissions.getScopePermissions().get(rolePermissionName);

		ScopePermissionResource manageMembersResource = realmResource.clients().get(realmManagementClientUUID)
				.authorization().permissions().scope().findById(manageMembersPermissionId);

		ScopePermissionRepresentation manageMembersResourceRep = manageMembersResource.toRepresentation();
		policesId.forEach(policyId -> manageMembersResourceRep.addPolicy(policyId));
		manageMembersResource.update(manageMembersResourceRep);

	}

	public void changeUserPassword(String userId, String newPassword, KeycloakAuthenticationToken token) {
		try {
			Keycloak keyclockClient = Keycloak.getInstance(authServerUrl, realm, clientId,
					token.getAccount().getKeycloakSecurityContext().getTokenString());

			RealmResource realmResource = keyclockClient.realm(realm);
			CredentialRepresentation cred = new CredentialRepresentation();
			cred.setTemporary(false);
			cred.setType("password");
			cred.setValue(newPassword);
			realmResource.users().get(userId).resetPassword(cred);
		} catch (ClientErrorException e) {
			treatKeycloakError(e.getResponse());
		}
	}

	@Autowired
	KeyCloakService service;

	public static Map<String, List<String>> getUserAttributes() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth == null || auth instanceof AnonymousAuthenticationToken) {
			return null;
		}

		Principal principal = null;
		Jwt jwt = null;

		// Determine the type of authentication and extract relevant information
		if (auth instanceof JwtAuthenticationToken) {
			jwt = ((JwtAuthenticationToken) auth).getToken();
		} else if (auth instanceof KeycloakAuthenticationToken) {
			principal = (Principal) ((KeycloakAuthenticationToken) auth).getPrincipal();
		}

		// Handle KeycloakPrincipal case
		if (principal instanceof KeycloakPrincipal<?>) {
			KeycloakPrincipal<?> kPrincipal = (KeycloakPrincipal<?>) principal;
			KeycloakSecurityContext securityContext = kPrincipal.getKeycloakSecurityContext();

			if (securityContext == null) {
				return null;
			}

			String username = securityContext.getToken().getPreferredUsername();
			List<UserRepresentation> userRepresentations = KeyCloakService.staticGetUser(username);

			if (userRepresentations != null && !userRepresentations.isEmpty()) {
				return userRepresentations.get(0).getAttributes();
			}
		}

		// Handle Jwt case
		if (jwt != null) {
			// Extract user ID or preferred username from the token
			String userId = jwt.getClaimAsString("sub");
			String username = jwt.getClaimAsString("preferred_username");

			// Fetch user information from Keycloak Admin API
			List<UserRepresentation> userRepresentations = null;

			if (username != null) {
				userRepresentations = KeyCloakService.staticGetUser(username);
			}

			if (userRepresentations != null && !userRepresentations.isEmpty()) {
				return userRepresentations.get(0).getAttributes();
			}
		}

		return null;
	}


    static public Map<String, Object> getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken) {
            Jwt jwt = (Jwt) ((JwtAuthenticationToken) authentication).getPrincipal();
            return jwt.getClaims(); // Returns all claims from the JWT (including user info)

            // Or, to get specific claims:
            // String username = jwt.getClaimAsString("preferred_username"); // Example: Keycloak username
            // String email = jwt.getClaimAsString("email"); // Example: user email
            // ... other claims

            // Example of a custom user object:
            /*
            User user = new User();
            user.setUsername(jwt.getClaimAsString("preferred_username"));
            user.setEmail(jwt.getClaimAsString("email"));
            // ... set other properties

            return user; // Return the custom User object
            */

        } else {
            // Handle cases where authentication is not a JWT (e.g., form login)
            // This might not be relevant if you're only using OAuth2
            return Map.of("message", "Authentication is not a JWT."); // Or throw an exception
        }
    }

	public static List<String> getUserRoleFromJWT( Jwt jwt) {
        // Extract "realm_access" as a Map
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");

        if (realmAccess == null || !realmAccess.containsKey("roles")) 
		 	return null;

			return  (List<String>) realmAccess.get("roles");

    }


}
