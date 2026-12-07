package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutCaisseEntity;
import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.repositories.StatutCaisseRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DeviseService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.UniquenessService;
import com.proxy.pay.config.ExceptionConstantes;


import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CaisseServiceImpl implements CaisseService , UniquenessService <CaisseEntity, CaisseRepository>{
    @Autowired
    private DeviseRepository deviseRepository;

    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    @Autowired
    private CaisseRepository caisseRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private StatutCaisseRepository statutCaisseRepository;    

    private String entityName = "caisse";

    @Override
    public CaisseEntity create(CaisseEntity e) throws Exception {

        System.out.println("caisse service create called");
      
      
        validateUniqueFields(e, caisseRepository, Map.of(
            "caisseCode", "findByCaisseCode"
    
        ), entityName);
      
        return caisseRepository.save(e);
    }

    @Override
    public CaisseEntity update(Long id, CaisseEntity pp) throws Exception {
        // if (!caisseRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);

            validateUniqueFieldsOnUpdate(id, pp, caisseRepository, Map.of(
                "caisseCode", "findByCaisseCode"
               
            ), entityName);
      
      
            pp.setCaisseId(id);

        return caisseRepository.save(pp);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        // if (!caisseRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);

     try {
            validateEntityExists(id, caisseRepository,entityName);  
            caisseRepository.deleteById(id);
        return true;
     } catch (DataIntegrityViolationException e) {
         // Catch constraint violation and throw MimException with CRUD 3
         throw new MimException("CRUD", 3);
     }
    }

    @Override
    public CaisseEntity getOne(Long id) throws Exception {
        if (!caisseRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return caisseRepository.findById(id).get();
    }

    @Override
    public List<CaisseEntity> getAll() {

        List<CaisseEntity> listCaisse = new ArrayList<CaisseEntity>();
        caisseRepository.findAll().forEach(listCaisse::add);
        return listCaisse;
    }

    @Override
    public Page<CaisseEntity> getAll(Pageable pageable) {
        Page<CaisseEntity> personnePPage = caisseRepository.findAll(pageable);
        return new PageImpl<>(personnePPage.getContent(), pageable, personnePPage.getTotalElements());

    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public CaisseEntity addFereignKCaisse(Long deviseId, Long uniteGestionId, Long statutId, Long caisseId)
            throws Exception {

        DeviseEntity devise = null;
        UniteGestionEntity uniteGestion;        
        CaisseEntity cc = null;
        StatutCaisseEntity statut=null;

        try {
            if (!deviseRepository.findById(deviseId).isPresent())
                throw new Exception("Unable to find  Nationalite with id " + deviseId);

            if (!caisseRepository.findById(caisseId).isPresent())
                throw new Exception("Unable to find Caisse with id " + caisseId);

            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
                throw new Exception("Unable to find unite gestion with id " +uniteGestionId );
            
            if (!statutCaisseRepository.findById(statutId).isPresent())
                throw new Exception("Unable to find statut with id " +statutId );
         
            devise = deviseRepository.getOne(deviseId);
            uniteGestion = uniteGestionRepository.getOne(uniteGestionId);
       
            cc = caisseRepository.getOne(caisseId);
            statut = statutCaisseRepository.getOne(statutId);

            cc.setDevise(devise);
            cc.setUniteGestion(uniteGestion);
            cc.setStatutCaisse(statut);

            // ppRepository.save(pp);
        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return cc;

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        caisseRepository.deleteCaisseByIds(Arrays.asList(ids));
        return true;

    } 

    @Override
    public void ajouterValeurACaisseSolde(RoleEntity role, BigDecimal amount) throws MimException {
        if (role == null || amount == null) {
            log.info("role and amount must not be null");          
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }
 
        // Subtract the amount from caisseSolde
        BigDecimal newSolde = role.getCaisse().getCaisseSolde().subtract(amount);

        // Check if the newSolde exceeds zero (becomes positive)
        if (newSolde.compareTo(BigDecimal.ZERO) > 0) {
            log.info("Le solde de caisse est insuffisant ");          
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.SOLDE_CAISSE_INSUFFISANT);        
        }

        Map<String, Object> props=KeycloakHelper.getCurrentUser();
        log.info("notifying" + props.get("preferred_username").toString());
        // Ensure the newSolde is within the bounds of caisseFondsRoulementMin and caisseFondsRoulementMax
        if (newSolde.compareTo(role.getCaisse().getCaisseFondsRoulementMin().multiply(BigDecimal.valueOf(-1L))) >= 0) {

                NotificationEntity notif = NotificationEntity.builder()
                        .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message("Fonds de Roulement Min Atteint: "+  String.format("%.3f", newSolde.multiply(BigDecimal.valueOf(-0.001)).floatValue())) 

                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
                        .destinataire(props.get("preferred_username").toString() ) 
                        .build();
                notificationService.processTask(notif, null);
        }        
        if (newSolde.compareTo(role.getCaisse().getCaisseFondsRoulementMax().multiply(BigDecimal.valueOf(-1L))) < 0) {

            NotificationEntity notif = NotificationEntity.builder()
            .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
            .message("Fonds de Roulement Max Atteint: "+  String.format("%.3f", newSolde.multiply(BigDecimal.valueOf(-0.001)).floatValue()) )
            .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
            .destinataire(props.get("preferred_username").toString() ) 
            .build();
            notificationService.processTask(notif, null);
        }
        role.getCaisse() .setCaisseSolde(newSolde);//.multiply(BigDecimal.valueOf(-1L)));
    }


    @Override
    public void ajouterValeurACaisseSolde(CaisseEntity caisse, BigDecimal amount) throws MimException {
        if (caisse == null || amount == null) {
            log.info("caisse and amount must not be null");          
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }
 
        // Subtract the amount from caisseSolde
        BigDecimal newSolde = caisse.getCaisseSolde().subtract(amount);

        // Check if the newSolde exceeds zero (becomes positive)
        if (newSolde.compareTo(BigDecimal.ZERO) > 0) {
            log.info("Le solde de caisse est insuffisant ");          
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.SOLDE_CAISSE_INSUFFISANT);        
        }

        //Map<String, Object> props=KeycloakHelper.getCurrentUser();
        log.info("Entring ATM transaction " );
        // Ensure the newSolde is within the bounds of caisseFondsRoulementMin and caisseFondsRoulementMax
        if (newSolde.compareTo(caisse.getCaisseFondsRoulementMin().multiply(BigDecimal.valueOf(-1L))) >= 0) {

                NotificationEntity notif = NotificationEntity.builder()
                        .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message("Fonds de Roulement Min Atteint: "+  String.format("%.3f", newSolde.multiply(BigDecimal.valueOf(-0.001)).floatValue())) 

                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
                        .destinataire(Constantes.MILLIMES_NOTIFICATION_DESTINATAIRE_ADMIN) 
                        .build();
                notificationService.processTask(notif, null);
        }        
        if (newSolde.compareTo(caisse.getCaisseFondsRoulementMax().multiply(BigDecimal.valueOf(-1L))) < 0) {

            NotificationEntity notif = NotificationEntity.builder()
            .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
            .message("Fonds de Roulement Max Atteint: "+  String.format("%.3f", newSolde.multiply(BigDecimal.valueOf(-0.001)).floatValue()) )
            .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
            .destinataire(Constantes.MILLIMES_NOTIFICATION_DESTINATAIRE_ADMIN ) 
            .build();
            notificationService.processTask(notif, null);
        }
        caisse.setCaisseSolde(newSolde);//.multiply(BigDecimal.valueOf(-1L)));
    }


}



 