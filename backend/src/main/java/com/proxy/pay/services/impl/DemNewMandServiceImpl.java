package com.proxy.pay.services.impl;

import java.io.FileReader;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DemNewMandEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.UserDTO;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DemNewMandRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemNewMandService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DemNewMandServiceImpl implements DemNewMandService {
    @Autowired
    private DemNewMandRepository demNewMandRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private PMRepository pmRepository;

    @Autowired
    private ModeOuvCompteRepository modeOuvCompteRepository;

    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;
    @Autowired
    private StatutDemandeRepository statutDemOuvCompteMandRepository;
    @Autowired
    private PPService ppService;
    @Autowired
    private PMService pmService;
    @Autowired
    private CompteService compteService;
    @Autowired
    private WalletService walletService;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    private WalletRepository walletRepository;
    
    @Autowired
    StatutDemandeRepository repo;

    @Autowired
    private DocInYRepository docInYRepository;

    @Autowired
    private CompteRepository compteRepository;

    
    @Autowired
    private NotificationService notificationService;
    


    // @Value("${entity.name.partenaire}")
    private String entityName = "DemNewMand";

    @Autowired
    KeyCloakService keyCloakService;
    
    private CSVReader csvReader;

    @Transactional
    @Override
    public DemNewMandEntity create(DemNewMandEntity entity) throws Exception {

        return demNewMandRepository.save(entity);
    }

    // Java code to illustrate reading a
    // all data at once
    public static List<String[]> readAllDataAtOnce(String file) {
        List<String[]> allData = null;
        try {

            CSVParser parser = new CSVParserBuilder().withSeparator(';').build();
            FileReader filereader = new FileReader(file);
            CSVReader csvReader = new CSVReaderBuilder(filereader)
                    .withSkipLines(1)
                    .withCSVParser(parser)
                    .build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return allData;
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demNewMandRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        demNewMandRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public DemNewMandEntity getOne(Long id) throws Exception {
        if (!demNewMandRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demNewMandRepository.findById(id).get();
    }

    @Override
    public List<DemNewMandEntity> getAll() {

        List<DemNewMandEntity> listDemNewMand = new ArrayList<DemNewMandEntity>();
        demNewMandRepository.findAll().forEach(listDemNewMand::add);
        return listDemNewMand;
    }

    @Override
    public Page<DemNewMandEntity> getAll(Pageable pageable) {
        Page<DemNewMandEntity> profPage = demNewMandRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Override
    public DemNewMandEntity update(Long id, DemNewMandEntity entity) throws Exception {
        // TODO Auto-generated method stub
        return null;
    }


    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemNewMandEntity updateStatutDemNewMand(

            Long statutDemOuvCompteMandId,
            Long demOuvCompteMandId) throws Exception {
        StatutDemandeEntity statutDem = null;

        DemNewMandEntity dem = null;

        try {

            if (!statutDemOuvCompteMandRepository.findById(statutDemOuvCompteMandId).isPresent())
                throw new Exception("Unable to find statutDemwith id " + statutDemOuvCompteMandId);

            statutDem = statutDemOuvCompteMandRepository.getById(statutDemOuvCompteMandId);
            dem = demNewMandRepository.getById(demOuvCompteMandId);

            dem.setStatutDemande (statutDem);

        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return dem;

    }







    @Override
    public boolean isBlackListed(String codePiece, String numPiece) throws Exception {
        // TODO Auto-generated method stub
        return false;
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemNewMandEntity addFereignKDemNewMand(
            Long statutDemOuvCompteMandId,
            Long uniteGestionId,
            Long compteId,
            String typePersonne,
            Long idFkTitu,
            Long ppIdFkOldMand,
            Long demNewMandId

    ) throws Exception {

        StatutDemandeEntity statutDemNewMand = null;
        UniteGestionEntity uniteGestion = null;
        PPEntity personnep = null;
        PPEntity ppOldMand = null;
        CompteEntity compte = null;

        PMEntity personnem = null;

        DemNewMandEntity demNewMand = null;

        try {
            if (typePersonne.equals("P")) {
                if (!ppRepository.findById(idFkTitu).isPresent())
                    throw new Exception("Unable to find personne physique with id " + idFkTitu);

            }
            if (typePersonne.equals("M")) {
                if (!pmRepository.findById(idFkTitu).isPresent())
                    throw new Exception("Unable to find personne morale with id " + idFkTitu);
            }

            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
                throw new Exception("Unable to find  uniteGestion with id " + uniteGestionId);

            if (!statutDemOuvCompteMandRepository.findById(statutDemOuvCompteMandId).isPresent())
                throw new Exception("Unable to find statutDemNewMand with id " + statutDemOuvCompteMandId);

            if (!compteRepository.findById(compteId).isPresent()) {
                throw new Exception("Unable to find compte with id " + compteId);
            } else {

                compte = compteRepository.getById(compteId);

                DemNewMandEntity dem = demNewMandRepository.findFirstByCompte_CompteRib(compte.getCompteRib());

                if ( dem !=null && !dem.getStatutDemande().getStatutDemandeCode().equals(Constantes.MILLIMES_DEMANDE_DEPOSEE)
                                   ){
                    demNewMand = demNewMandRepository.getById(demNewMandId);
                   log.info("Une demande existe déja");
                   throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.DEMANDE_EXISTANTE);
                }

            }

            if (!ppRepository.findById(ppIdFkOldMand).isPresent())
                throw new Exception("Unable to find personne physique with id " +
                        ppIdFkOldMand);

            if (typePersonne.equals("P")) {
                personnep = ppRepository.getById(idFkTitu);
            }
            if (typePersonne.equals("M")) {
                personnem = pmRepository.getById(idFkTitu);

            }
            uniteGestion = uniteGestionRepository.getById(uniteGestionId);
            statutDemNewMand = statutDemOuvCompteMandRepository.getById(statutDemOuvCompteMandId);
            demNewMand = demNewMandRepository.getById(demNewMandId);
            ppOldMand = ppRepository.getById(ppIdFkOldMand);

            if (typePersonne.equals("M"))
                demNewMand.setPmTitu(personnem);
            if (typePersonne.equals("P"))
                demNewMand.setPpTitu(personnep);

            demNewMand.setUniteGestion(uniteGestion);
            demNewMand.setCompte(compte);
            demNewMand.setPpOldMand(ppOldMand);
            demNewMand.setStatutDemande(statutDemNewMand);

        } catch (SQLException sqlException) {
            // System.out.println(sqlException.getMessage());
        }

        return demNewMand;

    }

    private DemNewMandEntity resolveDemNewMand(DemNewMandEntity dem) throws MimException {
        if (dem != null && dem.getDemNewMandId() != null) {
            // Optional<DemNewMandEntity> optionalDemNewMand =
            // demNewMandRepository.findById(dem.getDemNewMandId());
            // return optionalDemNewMand.orElseThrow(() -> new BusinessException("Demande
            // non trouvé"));
            return resolveDemNewMandById(dem.getDemNewMandId());
        }
        return null;
    }

    private DemNewMandEntity resolveDemNewMandById(Long id) throws MimException {
        if (id != null) {
            Optional<DemNewMandEntity> optionalDemNewMand = demNewMandRepository.findById(id);
            return optionalDemNewMand.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }
 
    @Autowired
    DocInYRepository docInYRepo;

    @Autowired
    private DocInYServiceImpl docInYService;

    @Override
    public DemNewMandEntity validate(Long id) throws MimException {

        DemNewMandEntity dem = resolveDemNewMandById(id);
        log.info(dem.toString());
        if (dem.getStatutDemande()!=null 
        && Constantes.MILLIMES_DEMANDE_DEPOSEE.equals( dem.getStatutDemande().getStatutDemandeCode() ) ){


            log.info("Demande traitée");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.DEMANDE_TRAITEE);

        }

        List<DemOuvCompteMandDocEntity> docs = dem.getDemOuvCompteMandDocs();

        /// rechercher les docs du compte concernant le mand (num compte , old mand) -->
        /// set fk compte to null

        CompteEntity compte=dem.getCompte();
        WalletEntity wallet= walletRepository.findFirstByCompte(compte);



        List<DocInYEntity> docInYs = docInYRepo
            .findAllByCompteyAndComptey_StatutCompte_StatutCompteCodeNot(compte, "FERME")
            .orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));

        
        for (int i = 0; i < docInYs.size(); i++) {
            DocInYEntity doc = docInYs.get(i);
            if (doc.getPersonnepMand()!=null 
            && doc.getPersonnepMand().getPpId()== dem.getPpOldMand().getPpId() ){
                doc.setPersonnepMand(null);

                if (doc.getPersonnepTitu()==null)
                    doc.setComptey(null);
                docInYRepository.save(doc);
            }
        }

        // CompteEntity cpte=docInY.getComptey();
        // WalletEntity wallet = cpte.getWallet();

        // inserer les docs du newMand avec le id compte
        DemOuvCompteMandDocEntity demOuvCompteMandDoc = null;
        DocInYEntity dociny = null;
        PPEntity ppNewMand=ppService.findBypNoPieceIdentite(dem.getNewMandPpTypePieceIdentNo() ,dem.getNewMandPpTypePieceIdentCode());
        if (ppNewMand==null)throw new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE);
        Long ppMandId=ppNewMand.getPpId();
        for (int j = 0; j < docs.size(); j++) {
            try {
                demOuvCompteMandDoc = docs.get(j);
               

                dociny = DocInYEntity.builder()
                        .docInImageScanPath(demOuvCompteMandDoc.getDocInImageScanPath())
                        .docInDateEffet(LocalDate.now())
                        .docInDateDelivrance(LocalDate.now())
                        .savedFileName(demOuvCompteMandDoc.getDocInx().getDocInCode())
                        .build();

               docInYRepository.save(dociny);
                docInYService.addFereignKDocInY(
                        demOuvCompteMandDoc.getDocInx().getDocInId(),
                         -1L,
                         Constantes.MILLIMES_PERSONNE_PHYSIQUE,
                         ppMandId,
                compte.getCompteId(),
                dociny.getDocInId());

            } catch (Exception e) {
                log.error("DocinY "
                        + ((demOuvCompteMandDoc != null)
                                ? demOuvCompteMandDoc.getDocInx().getDocInId().toString()
                                : "")
                        + " insertion error: " + e.getMessage());

            }
        }
//mettre à jour le wallet avec email et tel  de gestion et de sécurité, notification 
//creation d'un nouveau utilisateur keycloak avec un  passwd update request

    wallet.setWalletGesNoTelSecours(dem.getDemNewMandSecMobile());
    wallet.setWalletEmailSecours(dem.getDemNewMandSecEmail());
    wallet.setWalletNoTelGestion(dem.getDemNewMandGesMobile());
    wallet.setWalletEmailGestion(dem.getDemNewMandGesEmail());
    walletRepository.save(wallet);
    createKcUserByWalletAndPP(wallet,ppNewMand);

//update demNewMand status
        // dem.setDemNewMand(dema.getDemNewMandId());
        // dem.setDemNewMandId(id);
        StatutDemandeEntity statut;

        statut = repo.findFirstByStatutDemandeCode(Constantes.MILLIMES_DEMANDE_DEPOSEE);

        try {
            dem = updateStatutDemNewMand( statut.getStatutDemandeId(),dem.getDemNewMandId());
        } catch (Exception e) {
            log.info("Erreur lors de la mise à jour du statut de la demande");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.STATUT_ERR);
        }
        return demNewMandRepository.save(dem);
    }

    void createKcUserByWalletAndPP(WalletEntity w,PPEntity pp){
        UserDTO userDTO= UserDTO.builder().userName(w.getWalletNoTelGestion())
                .firstname(pp.getPpNom())
                .lastName(pp.getPpPrenom())
                .emailId(w.getWalletEmailGestion())
                .build();

        String motDePasse = Tools.generatePassword();

        CredentialRepresentation credential= Credentials
                        .createPasswordCredentials(motDePasse);
        UserRepresentation user = new UserRepresentation();
            
        user.setUsername(userDTO.getUserName());
        user.setFirstName(userDTO.getFirstname());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmailId());
        user.setCredentials(Collections.singletonList(credential));
        user.setEnabled(true);
        createUser(user, Optional.empty());
    
        NotificationEntity notif = NotificationEntity.builder()
                    .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                    .message("Pour se connecter utiliser votre numéro de téléphone et le mot de passe: "
                            + motDePasse+ "\n" + " http://localhost:8080/realms/millime/account")
                    .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_EMAIL)
                    .destinataire(w.getWalletEmailGestion())
                    .build();
        notificationService.processTask(notif, null);
                    
    }


    public String createUser(UserRepresentation user, Optional<String> groupId) {

        UsersResource usersRessource = keyCloakService.getInstance(); // realmResource.users();
        String userId = null;

        try (javax.ws.rs.core.Response response = usersRessource.create(user);) {

            // 409 => conflict user already exists / mail already exists ...
            if (response.getStatus() == 409) {
                // treatKeycloakError(response);
                log.info("Mim user creation failure, existing keycloak user  ");
                return null;
            } else if (response.getStatus() != 201) {
                throw new RuntimeException(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + ": keycloak status is "
                        + response.getStatus());
            }
            userId = CreatedResponseUtil.getCreatedId(response);
            UserResource userResource = usersRessource.get(userId);
            if (groupId.isPresent())
                userResource.joinGroup(groupId.get());
          //  log.info("Created userId {} and affected to group {} ", userId, groupId);
         //   userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"), passwordResetLifeSpanSeconds);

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