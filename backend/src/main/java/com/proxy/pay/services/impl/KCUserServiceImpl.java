package com.proxy.pay.services.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.ClientScopeRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.enums.RoleEnum;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.AgentModel;
import com.proxy.pay.models.CaisseModel;
import com.proxy.pay.models.RoleDto;
import com.proxy.pay.models.Status;
import com.proxy.pay.models.UniteGestionModel;
import com.proxy.pay.models.UserKcDTO;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.KCUserService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.RoleService;

// import com.wevioo.dhex.keycloak.client.ParametrageClient;
// import com.wevioo.dhex.keycloak.common.ApplicationConstants;
// import com.wevioo.dhex.keycloak.domain.RoleDto;
// import com.wevioo.dhex.keycloak.domain.Status;
// import com.wevioo.dhex.keycloak.domain.StructureSubtype;
// import com.wevioo.dhex.keycloak.domain.StructureType;
// import com.wevioo.dhex.keycloak.domain.UserDTO;
// import com.wevioo.dhex.keycloak.enumeration.RoleEnum;
// import com.wevioo.dhex.keycloak.exception.BadRequestException;
// import com.wevioo.dhex.keycloak.exception.InternalErrorException;
// import com.wevioo.dhex.keycloak.exception.PermissionDeniedException;
// import com.wevioo.dhex.keycloak.exception.RestException;
// import com.wevioo.dhex.keycloak.helper.KeycloakHelper;
// import com.wevioo.dhex.keycloak.helper.KeycloakHelper.UserRoleDesc;
// import com.wevioo.dhex.keycloak.rest.parametrage.TypePartner;
// import com.wevioo.dhex.keycloak.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class KCUserServiceImpl implements KCUserService {

	@Autowired
	KeyCloakService keyCloakService;

	@Autowired
	NotificationService notificationService;

	@Autowired
	RoleService roleService;

	@Autowired
	UniteGestionRepository uniteGestionRepository;
	@Autowired
	CaisseRepository caisseRepository;

	@Autowired
	AgentRepository agentRepository;

	@Autowired
	RoleRepository roleRepository;

	@Override
	public String createOrUpdate(UserKcDTO userKcDTO, KeycloakAuthenticationToken token) throws MimException {

		if (userKcDTO == null){
			log.info("Opération createOrUpdate non réussit");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
		}
		UniteGestionModel ugModel = userKcDTO.getUniteGestion();
		UniteGestionEntity ug = null;
		AgentModel agentModel = userKcDTO.getAgent();
		String codeAgent=userKcDTO.getAgentPaiCodeRegulateur();
		AgentEntity agent = null;
		CaisseModel caisseModel = userKcDTO.getCaisse();
		CaisseEntity caisse=null;
		UniteGestionEntity ug2=null;
		if (userKcDTO.getId() != null) {
			RoleEntity r = roleRepository.findFirstByRoleMatricule(userKcDTO.getMatricule());
			if (r != null) {
				if (ugModel != null) {
					ug = UniteGestionEntity.builder().uniteGestionCode(ugModel.getUniteGestionCode())
							.uniteGestionDsg(ugModel.getUniteGestionDsg())
							.uniteGestionId(ugModel.getUniteGestionId()).build();										
					ug2 = uniteGestionRepository
							.findFirstByUniteGestionCode(ugModel.getUniteGestionCode());
         		if ( r.getUniteGestion()==null || !ugModel.getUniteGestionCode().equals(r.getUniteGestion().getUniteGestionCode())    )	{

					Integer employeeCount = roleRepository
									.countByUniteGestion_UniteGestionCode(ugModel.getUniteGestionCode());
					userKcDTO.setMatricule(ugModel.getUniteGestionCode() + (employeeCount + 1));
					r.setRoleMatricule(ugModel.getUniteGestionCode() + (employeeCount + 1));				
				}



					
					userKcDTO.setAgence(ug2.getAgence().getAgenceDsg());
					userKcDTO.setCodeAgence(ug2.getAgence().getAgenceCodeRegulateur());

					caisseModel = userKcDTO.getCaisse();
					// caisse = CaisseEntity.builder().caisseCode(caisseModel.getCaisseCode())
					// 		.caisseDsg(caisseModel.getCaisseDsg())
					// 		.caisseId(caisseModel.getCaisseId()).build();
					if ( r.getCaisse()==null || !caisseModel.getCaisseCode().equals(r.getCaisse().getCaisseCode())    )	{

						 caisse =caisseRepository.findFirstByCaisseCode(caisseModel.getCaisseCode()).orElseThrow(() ->{
							log.info("Caisse non trouvée");
							return new MimException("BUSINESS", ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE);
						});
					}
						//caisse=caisseRepository.findFirstByCaisseCode(caisseModel.getCaisseCode());
	
				} else if (codeAgent != null) {
					agent = agentRepository.findFirstByAgentPaiCodeRegulateur(codeAgent);

				}
				List<String> rolesName = userKcDTO.getRealmRoles().stream().map(RoleDto::getName)
						.collect(Collectors.toList());

				r.setRoleNom(userKcDTO.getFirstname());
				r.setRolePrenom(userKcDTO.getLastname());
				r.setRoleMatricule(userKcDTO.getMatricule().toUpperCase());
				r.setRoleBoolCaissier(rolesName.contains("caissier"));
				r.setRoleBoolGuichetier(rolesName.contains("guichetier"));
				r.setRoleBoolBackOffice(rolesName.contains("juridique"));

				r.setRoleBoolStatut(userKcDTO.getStatut() == Status.ACTIF);


				//if (ug != null && ug.getUniteGestionId() != null)
					r.setUniteGestion(ug2);
				//if (caisse != null && caisse.getCaisseId() != null)
					r.setCaisse(caisse);
				//if (agent != null && agent.getAgentPaiId() != null)
					r.setAgentPai(agent);
				try {
					roleService.update(r.getRoleId(), r);
				} catch (Exception e) {
					log.info("Erreur dans la maj");
				}
			}
			updateUser(userKcDTO.getId(), userKcDTO);
			return updateUserRealmRoles(userKcDTO);
		}

		agent = agentRepository.findFirstByAgentPaiCodeRegulateur(userKcDTO.getAgentPaiCodeRegulateur());
		Integer employeeCount = null;
		String code=null;
		String type=null;

		if (agent != null) {
			employeeCount = roleRepository
					.countByAgentPai(agent);
			code=agent.getAgentPaiCodeRegulateur();
			type=agent.getCategorieAgentPai().getCategorieAgentPaiCode().substring(0, 1);
		} else {
			code=userKcDTO.getUniteGestion().getUniteGestionCode();
			employeeCount = roleRepository
					.countByUniteGestion_UniteGestionCode(code);
			
		}
		String matricule=generateMatricule(type,  code,employeeCount+1) ;

		//userKcDTO.setMatricule(userKcDTO.getMatricule() + (employeeCount + 1));
		userKcDTO.setMatricule( matricule.toUpperCase() );
		userKcDTO.setUsername( matricule );

		UserRepresentation userRepresentation = userKcDtoToUserRepresentation(userKcDTO);
		userRepresentation.setRequiredActions(Arrays.asList("UPDATE_PASSWORD"));
		String userId = createOrUpdate(userRepresentation, token);

		List<String> rolesName = userKcDTO.getRealmRoles().stream().map(RoleDto::getName).collect(Collectors.toList());

		Map<String, String> mapNameToRoleId = getAvailableRealmRoles(token).stream()
				.collect(Collectors.toMap(RoleDto::getName, RoleDto::getId));

		// Assuming rolesName is a List<String> containing role names
		List<String> roleIds = rolesName.stream()
				.map(mapNameToRoleId::get) // Map each role name to its corresponding role ID
				.filter(Objects::nonNull) // Filter out nulls in case a role name doesn't match
				.collect(Collectors.toList());

		// Update user realm roles using the collected role IDs
		keyCloakService.updateUserRealmRoles(userId, roleIds, token);

		if (ugModel != null)
			ug = UniteGestionEntity.builder().uniteGestionCode(ugModel.getUniteGestionCode())
					.uniteGestionDsg(ugModel.getUniteGestionDsg())
					.uniteGestionId(ugModel.getUniteGestionId()).build();

		caisseModel = userKcDTO.getCaisse();
		caisse = null;
		if (caisseModel != null)
			caisse = CaisseEntity.builder().caisseCode(caisseModel.getCaisseCode())
					.caisseDsg(caisseModel.getCaisseDsg())
					.caisseId(caisseModel.getCaisseId()).build();

		RoleEntity role = RoleEntity.builder()
				.roleNom(userKcDTO.getFirstname())
				.rolePrenom(userKcDTO.getLastname())
				.roleMatricule(userKcDTO.getMatricule())
				.roleBoolCaissier(rolesName.contains("caissier"))
				.roleBoolGuichetier(rolesName.contains("guichetier"))
				.roleBoolStatut(userKcDTO.getStatut() == Status.ACTIF)
				.uniteGestion(ug)
				.caisse(caisse)
				.agentPai(agent)
				.build();

		try {
			roleService.create(role);
		} catch (Exception e) {
			log.info("Erreur de creation du role "+ userKcDTO.getFirstname());
		}
		return userId;
	}

	public String generateMatricule(String type, String code, int sequence) throws MimException {
        // Vérification et formatage du code (4 chiffres, complété par des zéros si nécessaire)
        //String formattedCode = String.format("%04d", code);
		String formattedCode=null;
		if (code==null ){
			log.info("Code matricule nul");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
		}
		if ( code.length()<4)
		  formattedCode =  StringUtils.leftPad( code,4,"0" );
		else
		  formattedCode =  code.substring(0, 4);

        // Vérification et formatage du numéro d'ordre (3 chiffres, complété par des zéros si nécessaire)
        String formattedSequence = String.format("%03d", sequence);

        // Construction du matricule
        return type + formattedCode + formattedSequence;
    }

	String updateUserRealmRoles(UserKcDTO userKcDTO) {
		List<String> rolesName = userKcDTO.getRealmRoles().stream().map(RoleDto::getName).collect(Collectors.toList());
		Map<String, String> mapNameToRoleId = getAvailableRealmRoles(null).stream()
				.collect(Collectors.toMap(RoleDto::getName, RoleDto::getId));

		// Assuming rolesName is a List<String> containing role names
		List<String> roleIds = rolesName.stream()
				.map(mapNameToRoleId::get) // Map each role name to its corresponding role ID
				.filter(Objects::nonNull) // Filter out nulls in case a role name doesn't match
				.collect(Collectors.toList());

		// Update user realm roles using the collected role IDs
		keyCloakService.updateUserRealmRoles(userKcDTO.getId(), roleIds, null);

		// try {
		// roleService.update(role);
		// } catch (Exception e) {
		// log.info("Erreur de creation");
		// }
		return userKcDTO.getId();
	}

	public String createOrUpdate(UserRepresentation userRepresentation, KeycloakAuthenticationToken token) {

		UsersResource usersRessource = keyCloakService.getInstance(); // realmResource.users();
		String userId = null;

		// createUser(user, Optional.empty());
		try (javax.ws.rs.core.Response response = usersRessource.create(userRepresentation);) {

			// 409 => conflict user already exists / mail already exists ...
			if (response.getStatus() == 409) {
				// treatKeycloakError(response);
				log.info("Mim user creation failure, existing keycloak user  ");
				
				throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE);
				//was //return null
			} else if (response.getStatus() != 201) {
				throw new RuntimeException(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + ": keycloak status is "
						+ response.getStatus());

			}
			log.info("Mim user creation success: "+userRepresentation.getCredentials().get(0).getValue() );

			userId = CreatedResponseUtil.getCreatedId(response);
			NotificationEntity notif = NotificationEntity.builder()
					.subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
					.message("Connectez vous et changer votre mot de passe: "
							+ userRepresentation.getCredentials().get(0).getValue() + "\n"
							+ " http://localhost:8080/realms/millime/account")
					.methode(Constantes.MILLIMES_NOTIFICATION_METHODE_EMAIL)
					.destinataire(userRepresentation.getEmail())
					.build();
			
			notificationService.processTask(notif, null);

			UserResource userResource = usersRessource.get(userId);
			return userId;

		} catch (Exception e) {
			log.info("Create keycloak user failed: " + userRepresentation != null ? userRepresentation.getUsername()
					: "empty user");

			if (userId != null)
				return userId;
			else
				return "";

		}

	}

	public void deleteUser(String userId) {
		UsersResource usersResource = keyCloakService.getInstance();
		usersResource.get(userId)
				.remove();
	}

	RoleDto keyclockRepToRoleDto(RoleRepresentation roleRep) {
		RoleDto res = new RoleDto();

		res.setId(roleRep.getId());
		res.setName(roleRep.getName());
		return res;
	}

	@Override
	public List<RoleDto> getAvailableRealmRoles(KeycloakAuthenticationToken token) {

		List<String> availableRoles = RoleEnum.getRoleNames();

		return keyCloakService.getAllRealmRoles().stream()
				.filter(role -> availableRoles.contains(role.getName().toUpperCase()))
				.map(roleRep -> keyclockRepToRoleDto(roleRep))
				.sorted(Comparator.comparing(RoleDto::getName)) // Sorting based on the name of RoleDto
				.collect(Collectors.toList());

		// return keyCloakService.getAllRealmRoles().stream().map(roleRep ->
		// keyclockRepToRoleDto(roleRep))
		// .collect(Collectors.toList());

		// if (hasRole(token, RoleEnum.ADMIN_PARTENAIRE.name()))
		// return List
		// .of(keycloakHelper.findRealmRoleByName(RoleEnum.CHARGE_SAISIE_PARTENAIRE.name()).get(),
		// keycloakHelper.findRealmRoleByName(RoleEnum.REPORTEUR_PARTENAIRE.name()).get())
		// .stream().map(r -> keyclockRepToRoleDto(r)).collect(Collectors.toList());

		// return List.of();
	}

	public String updateUser(String userId, UserKcDTO userKcDTO) {

		UserRepresentation userRepresentation = userKcDtoToUserRepresentation(userKcDTO);
		UsersResource usersResource = keyCloakService.getInstance();
		usersResource.get(userId).update(userRepresentation);
		return userId;
	}

	@Override
	public List<UserKcDTO> findAllVisibleToUser(KeycloakAuthenticationToken token) {

		// Keycloak keycloakConnectedUserClient = Keycloak.getInstance(authServerUrl,
		// realm, keycloakClientId,
		// token.getAccount().getKeycloakSecurityContext().getTokenString());

		UsersResource usersResource = keyCloakService.getInstance();
		return usersResource.list().stream().map(userRep -> keyclockRepToUserDto(userRep))
				.collect(Collectors.toList());

	}

	@Override
	public List<UserKcDTO> findAllVisibleToUser() {

    UsersResource usersResource = keyCloakService.getInstance();

    return usersResource.list().stream()
        .map(this::keyclockRepToUserDto)
        .collect(Collectors.toList());
}

	@Override
	public List<UserKcDTO> findUsersFilterByAttr( String attributeName, String attributeValue) {

    UsersResource usersResource = keyCloakService.getInstance();

    return usersResource.list().stream()
        .filter(userRep -> userRep.getAttributes() != null 
            && userRep.getAttributes().containsKey(attributeName) 
            && userRep.getAttributes().get(attributeName).contains(attributeValue))
        .map(this::keyclockRepToUserDto)
        .collect(Collectors.toList());
}


	UserRepresentation userKcDtoToUserRepresentation(UserKcDTO userKcDto) {
		UserRepresentation user = new UserRepresentation();

		if (userKcDto.getId() == null) {
			String motDePasse = Tools.generatePassword();
			CredentialRepresentation credential = Credentials
					.createPasswordCredentials(motDePasse);
			user.setCredentials(Collections.singletonList(credential));
		} else
			user.setId(userKcDto.getId());

		user.setFirstName(userKcDto.getFirstname());
		user.setLastName(userKcDto.getLastname());
		user.setUsername(userKcDto.getUsername());
		///user.setUsername(userKcDto.getMatricule());

		user.setEmail(userKcDto.getEmail());
		user.setEnabled(userKcDto.getStatut() == Status.ACTIF);

		Map<String, List<String>> attributes = new HashMap<>();

		// be careful using list.of() some values are optional and might cause NPE
		attributes.put("agence", userKcDto.getAgence() != null ? List.of(userKcDto.getAgence()) : List.of());
		attributes.put("codeAgence",
				userKcDto.getCodeAgence() != null ? List.of(userKcDto.getCodeAgence()) : List.of());
		
		String type=userKcDto.getMatricule().substring(0, 1);		
		attributes.put("agent", userKcDto.getAgentPaiCodeRegulateur() != null ? List.of(type+userKcDto.getAgentPaiCodeRegulateur()) : List.of());
		attributes.put("codeAgent", userKcDto.getAgentPaiCodeRegulateur() != null ? List.of(userKcDto.getAgentPaiCodeRegulateur()) : List.of());


		attributes.put("codeInstitution",
				userKcDto.getCodeInstitution() != null ? List.of(userKcDto.getCodeInstitution()) : List.of());
		attributes.put("institution",
				userKcDto.getInstitution() != null ? List.of(userKcDto.getInstitution()) : List.of());
		attributes.put("matricule", userKcDto.getMatricule() != null ? List.of(userKcDto.getMatricule()) : List.of());
		attributes.put("mobile", userKcDto.getMobile() != null ? List.of(userKcDto.getMobile()) : List.of());

		user.setAttributes(attributes);

		return user;
	}

	UserKcDTO keyclockRepToUserDto(UserRepresentation userRep) {
		UserKcDTO user = new UserKcDTO();

		user.setId(userRep.getId());
		user.setStatut(userRep.isEnabled() ? Status.ACTIF : Status.INACTIF);
		user.setFirstname(userRep.getFirstName());
		user.setLastname(userRep.getLastName());
		user.setUsername(userRep.getUsername());
		user.setEmail(userRep.getEmail());

		user.setRealmRoles(
				keyCloakService.getUserRoles(userRep.getId(), Optional.ofNullable(null))
						.stream()
						.map(roleRep -> new RoleDto(roleRep.getName()))
						.collect(Collectors.toList()));

		Map<String, List<String>> attributes = userRep.getAttributes();
		if (attributes != null && attributes.size() > 1) {
			user.setAgence(getAttributeValue(attributes, "agence"));
			user.setCodeAgence(getAttributeValue(attributes, "codeAgence"));
			user.setCodeInstitution(getAttributeValue(attributes, "codeInstitution"));
			user.setInstitution(getAttributeValue(attributes, "institution"));
			user.setMatricule(getAttributeValue(attributes, "matricule"));
			user.setMobile(getAttributeValue(attributes, "mobile"));


			user.setAgentPaiCodeRegulateur(getAttributeValue(attributes, "codeAgent"));

			RoleEntity r = null;
			if (user.getMatricule() != null) {
				r = roleRepository.findFirstByRoleMatricule(user.getMatricule());
				if (r != null && r.getUniteGestion() != null)
					user.setUniteGestion(UniteGestionModel.builder()
							.uniteGestionCode(r.getUniteGestion()
									.getUniteGestionCode())
							.build());

				if (r != null && r.getCaisse() != null)
					user.setCaisse(CaisseModel.builder()
							.caisseCode(r.getCaisse()
									.getCaisseCode())
							.build());

			}
		}

		// if (userRep.getRealmRoles()!=null)
		// user.setRealmRoles(
		// // userRep.getRealmRoles() .stream()
		// // .map(rep->new RoleDto(rep))
		// // .filter(Objects::nonNull)
		// // .collect(Collectors.toList())
		// userRep.getRealmRoles()
		// .stream()
		// .map(this::convertToRoleDto)
		// .flatMap(Stream::ofNullable)
		// .collect(Collectors.toList())
		// );

		// user.setCin(getSingleStringUserAttribute(userRep, "cin"));
		// user.setPhoneNumber(getSingleStringUserAttribute(userRep, "phone"));
		// user.setSocialId(getSingleStringUserAttribute(userRep, "identifiantS"));
		// if (null != getSingleStringUserAttribute(userRep, "natureStructure")) {
		// user.setStructureType(StructureType.valueOf(getSingleStringUserAttribute(userRep,
		// "natureStructure")));
		// }
		// if (null != getSingleStringUserAttribute(userRep, TYPE_STRUCTURE)) {
		// user.setStructureSubtype(StructureSubtype.valueOf(getSingleStringUserAttribute(userRep,
		// TYPE_STRUCTURE)));
		// }
		// if (null != user.getStructureType() &&
		// user.getStructureType().equals(StructureType.SOTUGAR))
		// user.setSotugarFunction(getSingleStringUserAttribute(userRep,
		// POSTE_PARTNER_CODE_USER_ATTRIBUTE));
		// else
		// user.setPartnerCode(getSingleStringUserAttribute(userRep,
		// POSTE_PARTNER_CODE_USER_ATTRIBUTE));

		return user;

	}

	private String getAttributeValue(Map<String, List<String>> attributes, String key) {
		List<String> values = attributes.get(key);
		return (values != null && !values.isEmpty()) ? values.get(0) : null;
	}

	private RoleDto convertToRoleDto(String role) {
		try {
			// Assuming RoleDto constructor can throw an exception or handle invalid role
			// names
			return new RoleDto(role);
		} catch (Exception e) {
			// Handle the exception or return null based on the exception type
			// Log the error or handle it accordingly
			return null;
		}

	}

	/**
	 * {@inheritDoc}.
	 */
	// @Override
	// public List<UserDTO> findAllUsersGroup(KeycloakAuthenticationToken token,
	// String group) {
	// Keycloak keycloakConnectedUserClient = Keycloak.getInstance(authServerUrl,
	// realm, keycloakClientId,
	// token.getAccount().getKeycloakSecurityContext().getTokenString());
	// log.info("Get users list by group {}", group);
	// RealmResource realmResource = keycloakConnectedUserClient.realm(realm);
	// UsersResource usersRessource = realmResource.users();
	// // if (ApplicationConstants.SOTUGAR_GROUP.equals(group)) {
	// // return usersRessource.list().stream().map(userRep ->
	// keyclockRepToUserDto(userRep))
	// // .collect(Collectors.toList());
	// // } else {
	// return usersRessource.list().stream().filter(
	// el -> null != getUsersGroup(el, realmResource) && getUsersGroup(el,
	// realmResource).equals(group))
	// .map(userRep -> keyclockRepToUserDto(userRep)).collect(Collectors.toList());
	// //}

	// }

	/**
	 * @param user
	 * @param realmResource
	 * @return
	 */
	private String getUsersGroup(UserRepresentation user, RealmResource realmResource) {
		List<GroupRepresentation> groups = realmResource.users().get(user.getId()).groups();
		if (!CollectionUtils.isEmpty(groups)) {
			log.info("L'utilisateur {} apartient au groupe {}", user.getId(), groups.get(0).getName());
			return groups.get(0).getName();
		}
		return null;
	}

	@Override
	public UserKcDTO getById(String id, KeycloakAuthenticationToken token) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'getById'");
	}

	/*
	 * Note: this does not rely on keycloak permission checking because we want part
	 * of our system to see all the users even if the connected user does not have
	 * that permission
	 */
	// @Override
	// public List<UserDTO> findByCriteria(RoleEnum role) {
	// return keycloakHelper.findUsersByCriteria(role.name()).stream().map(u ->
	// keyclockRepToUserDto(u))
	// .collect(Collectors.toList());

	// }

	// @Override
	// public UserDTO getById(String id, KeycloakAuthenticationToken token) {
	// Keycloak keycloakConnectedUserClient = Keycloak.getInstance(authServerUrl,
	// realm, keycloakClientId,
	// token.getAccount().getKeycloakSecurityContext().getTokenString());

	// RealmResource realmResource = keycloakConnectedUserClient.realm(realm);
	// UsersResource usersRessource = realmResource.users();

	// UserResource test = usersRessource.get(id);

	// if (null == test) {
	// log.error("fail");
	// }
	// UserRepresentation user = test.toRepresentation();

	// UserRoleDesc roles = keycloakHelper.getUserRealmRoles(id);

	// UserDTO userDto = keyclockRepToUserDto(user);

	// List<String> allowedRoles = getAvailableRealmRoles(token).stream().map(role
	// -> role.getId())
	// .collect(Collectors.toList());

	// userDto.setAvailableRealmRoles(roles.getAvailable().stream()
	// .map(r -> lockRole(allowedRoles,
	// keyclockRepToRoleDto(r))).collect(Collectors.toList()));

	// userDto.setRealmRoles(roles.getAll().stream().map(r -> lockRole(allowedRoles,
	// keyclockRepToRoleDto(r)))
	// .collect(Collectors.toList()));

	// userDto.setGroup(getUsersGroup(user, realmResource));

	// return userDto;

	// }

	/*
	 * Note: this does not rely on keycloak permission checking because we want part
	 * of our system to see all the users even if the connected user does not have
	 * that permission
	 */
	// @Override
	// public UserDTO getByUserName(String userName, KeycloakAuthenticationToken
	// token) {

	// Optional<UserRepresentation> user =
	// keycloakHelper.getUserByUserName(userName);

	// if (!user.isPresent())
	// throw new RestException(HttpStatus.NOT_FOUND,
	// ApplicationConstants.ERROR_USER_NOT_FOUND, "user not found");

	// UserRepresentation userValue = user.get();
	// UserRoleDesc roles = keycloakHelper.getUserRealmRoles(userValue.getId());
	// UserDTO userDto = keyclockRepToUserDto(userValue);

	// List<String> allowedRoles = getAvailableRealmRoles(token).stream().map(role
	// -> role.getId())
	// .collect(Collectors.toList());

	// userDto.setAvailableRealmRoles(roles.getAvailable().stream()
	// .map(r -> lockRole(allowedRoles,
	// keyclockRepToRoleDto(r))).collect(Collectors.toList()));

	// userDto.setRealmRoles(roles.getAll().stream().map(r -> lockRole(allowedRoles,
	// keyclockRepToRoleDto(r)))
	// .collect(Collectors.toList()));

	// return userDto;

	// }

	/**
	 * fill the lock attribute of role
	 */
	// private RoleDto lockRole(List<String> allowedRoles, RoleDto role) {

	// role.setLocked(!allowedRoles.contains(role.getId()));

	// return role;
	// }

	/**
	 * {@inheritDoc}.
	 */
	// @Override
	// public String createOrUpdate(UserDTO userDTO, KeycloakAuthenticationToken
	// token) {

	// Map<String, Object> otherClaims =
	// token.getAccount().getKeycloakSecurityContext().getToken().getOtherClaims();

	// String creatorNatureStructure = (String)
	// otherClaims.get(NATURE_STRUCTURE_USER_ATTRIBUTE);

	// String creatorPosteOrPartnerCode = (String)
	// otherClaims.get(POSTE_PARTNER_CODE_USER_ATTRIBUTE);

	// String userNameConnected =
	// token.getAccount().getKeycloakSecurityContext().getToken().getName();

	// // user connected id from keycloak
	// String userConnectedId =
	// token.getAccount().getKeycloakSecurityContext().getToken().getSubject();

	// if (creatorNatureStructure == null || creatorPosteOrPartnerCode == null)
	// throw new InternalErrorException(String.format("invalid user: missing %s or
	// %s claim in token",
	// NATURE_STRUCTURE_USER_ATTRIBUTE, POSTE_PARTNER_CODE_USER_ATTRIBUTE));

	// validateUserDto(userDTO);
	// Keycloak keycloakConnectedUserClient = Keycloak.getInstance(authServerUrl,
	// realm, keycloakClientId,
	// token.getAccount().getKeycloakSecurityContext().getTokenString());

	// RealmResource realmResource = keycloakConnectedUserClient.realm(realm);
	// UsersResource usersRessource = realmResource.users();

	// UserResource userConnectRessource = usersRessource.get(userConnectedId);

	// if (null == userConnectRessource) {
	// log.error("Cannot get user connected informations {} ", userNameConnected);
	// throw new BadRequestException(ApplicationConstants.ERROR_USER_NOT_FOUND,
	// ApplicationConstants.ERROR_USER_NOT_FOUND_MSG);
	// }
	// UserRepresentation userConnected = userConnectRessource.toRepresentation();
	// UserRepresentation user = userDtoToKeyclockRep(userDTO,
	// creatorNatureStructure, creatorPosteOrPartnerCode);

	// Optional<String> groupName;
	// String natureStructure;
	// String posteOrPartnerCode;
	// if (creatorNatureStructure.equals(NATURE_STRUCTURE_SOTUGAR)) {

	// if (!hasRole(token, RoleEnum.ADMIN_SOTUGAR.name()))
	// throw new PermissionDeniedException(String.format("Role %s required !",
	// RoleEnum.ADMIN_SOTUGAR.name()));
	// String g = getUsersGroup(userConnected, realmResource);
	// if (null == g) {
	// throw new
	// BadRequestException(ApplicationConstants.INVALID_GROUP_CONNECTED_USER,
	// ApplicationConstants.INVALID_GROUP_CONNECTED_USER_MSG);
	// }
	// groupName = Optional.of(g);
	// natureStructure = creatorNatureStructure;
	// posteOrPartnerCode = g;

	// } else {
	// if (!hasRole(token, RoleEnum.ADMIN_PARTENAIRE.name()))
	// throw new PermissionDeniedException("role " +
	// RoleEnum.ADMIN_PARTENAIRE.name() + " required");
	// String g = getUsersGroup(userConnected, realmResource);
	// if (null == g) {
	// throw new
	// BadRequestException(ApplicationConstants.INVALID_GROUP_CONNECTED_USER,
	// ApplicationConstants.INVALID_GROUP_CONNECTED_USER_MSG);
	// }
	// groupName = Optional.of(g);
	// natureStructure = NATURE_STRUCTURE_PARTNER;
	// posteOrPartnerCode = creatorPosteOrPartnerCode;
	// }

	// if (natureStructure.equals(NATURE_STRUCTURE_PARTNER)) {
	// // we deduce the right StructureSubtype for the new user
	// StructureSubtype partnerType = null;
	// TypePartner parametrageType =
	// parametrageClient.getPartnersByKey(posteOrPartnerCode).getType();
	// switch (parametrageType) {
	// case BANQUES:
	// partnerType = StructureSubtype.BANQUES;
	// break;
	// case LEASING:
	// partnerType = StructureSubtype.LEASING;
	// break;
	// case SICARS:
	// partnerType = StructureSubtype.SICARS;
	// break;
	// default:
	// throw new InternalErrorException(String.format("Invalid partnerType %s for
	// partnerkey %s",
	// parametrageType, userDTO.getPartnerCode()));
	// }

	// user.getAttributes().put(TYPE_STRUCTURE, wrapInList(partnerType.toString()));

	// }

	// String userId;
	// if (userDTO.getId() == null) {
	// log.info("Creating a new user {}", userDTO.getEmail());
	// user.getAttributes().put(NATURE_STRUCTURE_USER_ATTRIBUTE,
	// wrapInList(natureStructure));
	// user.getAttributes().put(POSTE_PARTNER_CODE_USER_ATTRIBUTE,
	// wrapInList(posteOrPartnerCode));

	// userId = keycloakHelper.createUser(user,
	// groupName.map(group -> keycloakHelper.getGroupByName(group).getId()));
	// keycloakHelper.assignRealmManagementClientRoleToUser("query-users", userId);

	// } else {
	// log.info("Updating user {}", userDTO.getEmail());
	// UserRepresentation oldUser = keycloakHelper.getUserById(userDTO.getId());
	// String oldUserNatureStructure =
	// oldUser.getAttributes().get(NATURE_STRUCTURE_USER_ATTRIBUTE).get(0);
	// String oldUserPosteOrPartnerCode =
	// oldUser.getAttributes().get(POSTE_PARTNER_CODE_USER_ATTRIBUTE).get(0);

	// if (creatorNatureStructure.equals(NATURE_STRUCTURE_PARTNER)) {
	// if (oldUserNatureStructure.equals(NATURE_STRUCTURE_SOTUGAR))
	// // can't update a sotugar user
	// throw new PermissionDeniedException(PERMISSION_DENIED_MSG);

	// if (!oldUserPosteOrPartnerCode.equals(creatorPosteOrPartnerCode))
	// // if the connected user belongs to a partner the updated user should belong
	// to
	// // the same partner
	// throw new PermissionDeniedException(PERMISSION_DENIED_MSG);
	// }

	// user.getAttributes().put(NATURE_STRUCTURE_USER_ATTRIBUTE,
	// wrapInList(natureStructure));
	// user.getAttributes().put(POSTE_PARTNER_CODE_USER_ATTRIBUTE,
	// wrapInList(posteOrPartnerCode));

	// // NOTE: in order to allow the api to be used by admin users we must take
	// into
	// // account group changes
	// // in the following update code which we do not do right now.
	// keycloakHelper.updateUser(user);
	// userId = userDTO.getId();
	// }

	// List<String> roles =
	// userDTO.getRealmRoles().stream().map(RoleDto::getId).collect(Collectors.toList());

	// this.updateUserRealmRoles(userId, roles, token);

	// return userId;
	// }

	// private List<String> wrapInList(String thing) {
	// if (thing == null)
	// return new ArrayList<>();
	// return List.of(thing);
	// }

	// @Override
	// public String createGroupForPartner(String partnerCode,
	// KeycloakAuthenticationToken token) {

	// if (!hasRole(token, RoleEnum.ADMIN_SOTUGAR.name()))
	// throw new PermissionDeniedException("role " + RoleEnum.ADMIN_SOTUGAR.name() +
	// " required");

	// String groupId = keycloakHelper.createGroup(partnerCode);

	// // we need 2 polices per group:
	// // a group policy created for this group that gives permission to members of
	// // this group only
	// // a role policy that gives permission to users having the partner_admin role

	// String groupPolicyId = keycloakHelper.createGroupPolicy(groupId,
	// partnerCode);
	// String hasPartnerAdminRolePolicyId =
	// keycloakHelper.getPolicyByName(HAS_PARTNER_ADMIN_ROLE_POLICY_NAME);

	// keycloakHelper.assignPolicesToGroupPermission(List.of(groupPolicyId,
	// hasPartnerAdminRolePolicyId), groupId,
	// "manage-members");

	// return groupId;
	// }

	// /**
	// * return only the list of roles that the connected user can map (give or
	// * revoke) to a user, assuming that the connected user has management rights
	// * over the user. Note that this is fundamentally a guess there is no *hard*
	// * guarantee that those roles are available to be mapped but it is fine,
	// * keycloak will do the real checks when we do the actual role mapping
	// */
	// @Override
	// public List<RoleDto> getAvailableRealmRoles(KeycloakAuthenticationToken
	// token) {
	// if (hasRole(token, RoleEnum.ADMIN_SYSTEME.name()))
	// return keycloakHelper.getAllRealmRoles().stream().map(roleRep ->
	// keyclockRepToRoleDto(roleRep))
	// .collect(Collectors.toList());

	// if (hasRole(token, RoleEnum.ADMIN_PARTENAIRE.name()))
	// return List
	// .of(keycloakHelper.findRealmRoleByName(RoleEnum.CHARGE_SAISIE_PARTENAIRE.name()).get(),
	// keycloakHelper.findRealmRoleByName(RoleEnum.REPORTEUR_PARTENAIRE.name()).get())
	// .stream().map(r -> keyclockRepToRoleDto(r)).collect(Collectors.toList());

	// return List.of();
	// }

	// @Override
	// public void updateUserRealmRoles(String userId, List<String> roles,
	// KeycloakAuthenticationToken token) {
	// List<RoleRepresentation> existantRoles = keycloakHelper.getUserRoles(userId,
	// Optional.of(token));

	// List<String> rolesToAdd = roles.stream()
	// .filter(roleId -> existantRoles.stream().noneMatch(existantRole ->
	// existantRole.getId().equals(roleId)))
	// .collect(Collectors.toList());

	// List<String> rolesToRemove = existantRoles.stream()
	// .filter(existantRole -> !roles.contains(existantRole.getId()))
	// // ignore offline_access and uma_authorization
	// .filter(role -> !role.getName().equals("offline_access") &&
	// !role.getName().equals("uma_authorization"))
	// .map(role -> role.getId()).collect(Collectors.toList());

	// keycloakHelper.addRoles(userId, rolesToAdd, Optional.of(token));

	// keycloakHelper.removeRoles(userId, rolesToRemove, Optional.of(token));

	// }

	// @Override
	// public void changeUserPassword(String userId, String newPassword,
	// KeycloakAuthenticationToken token) {
	// keycloakHelper.changeUserPassword(userId, newPassword, token);
	// }

	// RoleDto keyclockRepToRoleDto(RoleRepresentation roleRep) {
	// RoleDto res = new RoleDto();

	// res.setId(roleRep.getId());
	// res.setName(roleRep.getName());
	// return res;
	// }

	// UserRepresentation userDtoToKeyclockRep(UserDTO userDto, String
	// structureType, String poste) {
	// UserRepresentation user = new UserRepresentation();
	// if (userDto.getStatus().equals(Status.ACTIF))
	// user.setEnabled(true);
	// else if (userDto.getStatus().equals(Status.INACTIF))
	// user.setEnabled(false);
	// user.setId(userDto.getId());
	// user.setUsername(userDto.getFirstname().concat(".").concat(userDto.getLastname()));
	// user.setFirstName(userDto.getFirstname());
	// user.setLastName(userDto.getLastname());
	// user.setEmail(userDto.getEmail());

	// Map<String, List<String>> attributes = new HashMap<>();

	// // be careful using list.of() some values are optional and might cause NPE
	// attributes.put("cin", userDto.getCin() != null ? List.of(userDto.getCin()) :
	// List.of());
	// attributes.put("phone", userDto.getPhoneNumber() != null ?
	// List.of(userDto.getPhoneNumber()) : List.of());
	// attributes.put("identifiantS", userDto.getSocialId() != null ?
	// List.of(userDto.getSocialId()) : List.of());

	// if (structureType.equals(StructureType.SOTUGAR.name())) {
	// attributes.put(POSTE_PARTNER_CODE_USER_ATTRIBUTE, poste != null ?
	// List.of(poste) : List.of());
	// attributes.put(TYPE_STRUCTURE,
	// userDto.getStructureSubtype() != null ?
	// List.of(userDto.getStructureSubtype().name()) : List.of());
	// }

	// user.setAttributes(attributes);
	// return user;
	// }

	// void validateUserDto(UserDTO userDto) {
	// if (userDto.getFirstname() == null || userDto.getLastname() == null ||
	// userDto.getEmail() == null
	// || userDto.getSocialId() == null || userDto.getStructureSubtype() == null)
	// throw new BadRequestException(ApplicationConstants.ERROR_INVALID_USER,
	// "invalid user");

	// // if (userDto.getStructureType() == StructureType.SOTUGAR &&
	// userDto.getSotugarFunction() == null)
	// // throw new BadRequestException(ApplicationConstants.ERROR_INVALID_USER,
	// "invalid user");

	// }

	// String getSingleStringUserAttribute(UserRepresentation userRep, String
	// attributeName) {
	// if (null != userRep.getAttributes()) {
	// List<String> att = userRep.getAttributes().get(attributeName);
	// if (att != null && !att.isEmpty())
	// return att.get(0);
	// }

	// return null;
	// }

	// boolean hasRole(KeycloakAuthenticationToken token, String role) {
	// return token.getAccount().getRoles().contains(role);
	// }

	// @Override
	// public String createOrUpdate(UserDTO userDTO, KeycloakAuthenticationToken
	// token) {
	// // TODO Auto-generated method stub
	// throw new UnsupportedOperationException("Unimplemented method
	// 'createOrUpdate'");
	// }

}
