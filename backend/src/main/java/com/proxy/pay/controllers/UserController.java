package com.proxy.pay.controllers;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.ResetPasswordRequest;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.AESEncryptionUtility;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.KeycloakConfig;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.UserDTO;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.RoleService;
import com.proxy.pay.services.WalletService;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.CharacterPredicates;
import org.apache.commons.text.RandomStringGenerator;
import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.ws.rs.core.Response;

@Slf4j
@RestController
@RequestMapping(path = "/api/user")
public class UserController {

    @Autowired
    KeyCloakService service;

    @Autowired
    WalletService walletService;
    @Autowired
    AgentRepository agentRepository;
    @Autowired
    PPRepository ppRepository;
    @Autowired
	RoleService roleService;

    @Autowired
    private NotificationService notificationService;

    @PostMapping(path = "/{id}/reset-password")
    public void changeUserPassword(@PathVariable(name = "id") String userId,
            @RequestBody ResetPasswordRequest resetPasswordRequest,
            @AuthenticationPrincipal KeycloakAuthenticationToken token) {
        String motDePasseMand;
        if (resetPasswordRequest.isTemporaire()) {
            RandomStringGenerator generator = new RandomStringGenerator.Builder()
                    .withinRange('0', 'z')
                    .filteredBy(CharacterPredicates.DIGITS, CharacterPredicates.LETTERS)
                    .build();
            motDePasseMand = Tools.generatePassword();// generator.generate(10);
        } else {
            motDePasseMand = resetPasswordRequest.getNewPassword();
        }
        log.info(motDePasseMand);
        if (resetPasswordRequest.getPin() != null)
            try {
                // String id =String.format("%010d", userId);

                resetPasswordRequest.setPin(
                        AESEncryptionUtility.encrypt(
                                userId + resetPasswordRequest.getPin() + resetPasswordRequest.getOldPassword()));
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        if (resetPasswordRequest.getNewPassword() != null
                && !resetPasswordRequest.getNewPassword().equals(resetPasswordRequest.getOldPassword())) {
            if (resetPasswordRequest.getPin() == null)
                service.changeUserPassword(userId, motDePasseMand, token, resetPasswordRequest.isTemporaire());
            else
                service.changeUserPasswordAndPin(userId, motDePasseMand, resetPasswordRequest.getPin(), token,
                        resetPasswordRequest.isTemporaire());
        } else {
            service.setUserAttribute(userId, "pin", resetPasswordRequest.getPin());

            if (resetPasswordRequest.isNotifByMAIL()) {
                WalletEntity wallet = walletService.getWalletByNoTelGestion(userId);
                NotificationEntity notif = NotificationEntity.builder()
                        .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message(Constantes.MILLIMES_NOTIFICATION_MDP + motDePasseMand)
                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_EMAIL)
                        .destinataire(wallet.getWalletEmailSecours() == null ? wallet.getWalletEmailGestion()
                                : wallet.getWalletEmailSecours())
                        .build();
                notificationService.process(notif);
            }
            if (resetPasswordRequest.isNotifBySMS()) {
                WalletEntity wallet = walletService.getWalletByNoTelGestion(userId);
                NotificationEntity notif = NotificationEntity.builder()
                        .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message(Constantes.MILLIMES_NOTIFICATION_MDP + motDePasseMand)
                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_SMS)
                        .destinataire(wallet.getWalletGesNoTelSecours()).build();
                notificationService.process(notif);
            }
        }
    }

    @PostMapping
    public ResponseEntity<Object> addUser(@RequestBody UserDTO userDTO) throws MimException {

        // Response response = service.addUser(userDTO);//v1
        UsersResource usersResource = keyCloakService.getInstance(); // realmResource.users();
        RealmResource realmResource = KeycloakConfig.getInstance().realm(KeycloakConfig.realm);

        CredentialRepresentation credential = Credentials
                .createPasswordCredentials(userDTO.getPassword());
        UserRepresentation user = new UserRepresentation();
        user.setUsername(userDTO.getUserName());
        user.setFirstName(userDTO.getFirstname());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmailId());
        user.setCredentials(Collections.singletonList(credential));
        user.setEnabled(true);

        user.setRequiredActions(Arrays.asList("UPDATE_PASSWORD"));
        if (List.of("N4", "N5").contains(userDTO.getLevel()))
            addAttributes(userDTO, user);
        // user.setRealmRoles(List.of("caissier","guichetier"));
        String response = createUser(user, Optional.empty()); // v2 28 dec 22

        // Assign role to user
        if (List.of("N4", "N5").contains(userDTO.getLevel())) {
            RoleRepresentation role1 = realmResource.roles().get("caissier").toRepresentation();
            RoleRepresentation role2 = realmResource.roles().get("guichetier").toRepresentation();
            RoleRepresentation role3 = realmResource.roles().get("agent").toRepresentation();
            usersResource.get(response).roles().realmLevel().add(Arrays.asList(role1, role2, role3));

        }


        return ResponseEntity.status(HttpStatus.OK).body(userDTO);

        // return "User Added Successfully.";
    }

    UserRepresentation addAttributes(UserDTO userDTO, UserRepresentation user) throws MimException {
        Map<String, List<String>> attributes = new HashMap<>();

        // // be careful using list.of() some values are optional and might cause NPE
        // attributes.put("agence", userDTO.getAgence() != null ?
        // List.of(userDTO.getAgence()) : List.of());
        // attributes.put("codeAgence",
        // userDTO.getCodeAgence() != null ? List.of(userKcDto.getCodeAgence()) :
        // List.of());
        PPEntity pp = ppRepository.findByPpNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(userDTO.getNumPieceId(),
                userDTO.getCodePieceId());
        if (pp == null){
            log.info("pp agent nul");          

            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.OP_ERR," ");
        }
        AgentEntity ag = agentRepository.findFirstByPersonnep(pp);
        if (ag == null){
        log.info("Agent nul");          
        throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.OP_ERR," ");
        }
            RoleEntity role = RoleEntity.builder()
            .roleNom(userDTO.getFirstname())
            .rolePrenom(userDTO.getLastName())
            .roleMatricule(userDTO.getUserName())
            .roleBoolCaissier(true)
            .roleBoolGuichetier(true)
            .roleBoolStatut(true)
            // .uniteGestion(ug)rolesName
            // .caisse(caisse)
            .agentPai(ag)
            .build();
        try {
                roleService.create(role);
        } catch (Exception e) {
                log.info("Erreur de creation du role "+ userDTO.getFirstname());
        }

        char type = ag.getCategorieAgentPai().getCategorieAgentPaiCode().charAt(0);
        attributes.put("agent", List.of(type + ag.getAgentPaiCodeRegulateur()));
        attributes.put("codeAgent", List.of(ag.getAgentPaiCodeRegulateur()));

        attributes.put("codeInstitution",
                userDTO.getCodeInstitution() != null
                        ? List.of(StringUtils.leftPad(userDTO.getCodeInstitution(), 3, "0"))
                        : List.of());
        attributes.put("institution",
                userDTO.getInstitution() != null ? List.of(userDTO.getInstitution()) : List.of());
        attributes.put("matricule", List.of(userDTO.getUserName()));
        // attributes.put("mobile", userDTO.getMobile() != null ?
        // List.of(userDTO.getMobile()) : List.of());

        user.setAttributes(attributes);
        return user;

    }

    @GetMapping(path = "/{userName}")
    public List<UserRepresentation> getUser(@PathVariable("userName") String userName) {
        List<UserRepresentation> user = service.getUser(userName);
        return user;
    }

    @PutMapping(path = "/update/{userId}")
    public String updateUser(@PathVariable("userId") String userId, @RequestBody UserDTO userDTO) {
        service.updateUser(userId, userDTO);
        return Constantes.MILLIMES_MESSAGE_USER_UPDATE;
    }

    @DeleteMapping(path = "/delete/{userId}")
    public String deleteUser(@PathVariable("userId") String userId) {
        service.deleteUser(userId);
        return Constantes.MILLIMES_MESSAGE_USER_DELETED;
    }

    @GetMapping(path = "/verification-link/{userId}")
    public String sendVerificationLink(@PathVariable("userId") String userId) {
        service.sendVerificationLink(userId);
        return Constantes.MILLIMES_MESSAGE_USER_EMAIL_VERIF;
    }

    @GetMapping(path = "/reset-password/{userId}")
    public String sendResetPassword(@PathVariable("userId") String userId) {
        service.sendResetPassword(userId);
        return Constantes.MILLIMES_MESSAGE_USER_RESET_PWD;
    }

    @Autowired
    KeyCloakService keyCloakService;

    @Value("${passwordResetLifeSpanSeconds}")
    private int passwordResetLifeSpanSeconds;

    public String createUser(UserRepresentation user, Optional<String> groupId) {

        // RealmResource realmResource = keycloakServiceClient.realm(realm);
        UsersResource usersRessource = keyCloakService.getInstance(); // realmResource.users();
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
            // userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"),
            // passwordResetLifeSpanSeconds);

            return userId;

        } catch (Exception e) {
            log.info("Create keycloak user failed: " + user != null ? user.getUsername() : "empty user");

            if (userId != null)
                return userId;
            else
                return "";

        }
    }

}
