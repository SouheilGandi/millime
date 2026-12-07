package com.proxy.pay.helpers;

import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.config.ExceptionConstantes;


import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Mim {

   
    static RoleRepository _roleRepository;

    static EntityManager _entityManager;
    

    static void init(EntityManager entityManager){

        if (_entityManager==null)
            _entityManager=entityManager;
            
        RepositoryFactorySupport factory = new JpaRepositoryFactory(entityManager);
        
        if (_roleRepository==null)
         _roleRepository = factory.getRepository(RoleRepository.class);        

    }

    public static RoleEntity getRole(EntityManager entityManager) throws MimException{
        if (entityManager==null){
            log.info("EntityManager Nul");
            throw new MimException("CONF", ExceptionConstantes.CONF.NO_ENTITY_MANAGER );
        }

        if ( _entityManager ==null || _roleRepository==null)
            init(entityManager);
        RoleEntity operateur = null;
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
        if (attributes == null || attributes.size() == 0 || attributes.get("pin") != null)
            return null;

        if (attributes.get("matricule") == null)
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF );


        String matricule = attributes.get("matricule").get(0);

       
        operateur = _roleRepository.findFirstByRoleMatricule(matricule);
        if (operateur == null)
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF );
        
        CaisseEntity caisse = operateur.getCaisse();
        AgentEntity agentPai = operateur.getAgentPai();
        UniteGestionEntity ug = operateur.getUniteGestion(); 
        
        if (ug==null  && agentPai == null){
            log.info("Ug et agent nuls");
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF );
        }

        return operateur;
    }
    
    
    public static UniteGestionEntity getUG(EntityManager entityManager) throws MimException{

        if (entityManager==null){
            log.info("EntityManager Nul");
            throw new MimException("CONF", ExceptionConstantes.CONF.NO_ENTITY_MANAGER );
        }
        if ( _entityManager ==null || _roleRepository==null)
            init(entityManager);

        RoleEntity operateur = getRole(entityManager);       
        UniteGestionEntity ug = operateur.getUniteGestion();
         if (ug==null){
            log.info("UG Nulle");
            throw new MimException("CONF", ExceptionConstantes.CONF.UG_NON_CONFIGUREE );
        }        
        return ug;
    }
    public static CaisseEntity getCaisse(EntityManager entityManager)throws MimException{

        if (entityManager==null){
            log.info("EntityManager Nul");
            throw new MimException("CONF", ExceptionConstantes.CONF.NO_ENTITY_MANAGER );
        }
        if ( _entityManager ==null || _roleRepository==null)
            init(entityManager);

        RoleEntity operateur = getRole(entityManager);
        CaisseEntity caisse = operateur.getCaisse();
        if (caisse==null){
            log.info("Caisse non configurée");    
            throw new MimException("CONF", ExceptionConstantes.CONF.CAISSE_NON_CONFIGUREE );
         }                           
    
                                        
        return caisse;
    }
    
    public static AgentEntity getAgent(EntityManager entityManager)throws MimException{

        if (entityManager==null){
            log.info("EntityManager Nul");
            throw new MimException("CONF", ExceptionConstantes.CONF.NO_ENTITY_MANAGER );
        }
        if ( _entityManager ==null || _roleRepository==null)
            init(entityManager);

        RoleEntity operateur = getRole(entityManager);
        if (operateur == null) 
                return null;
        AgentEntity agentPai = operateur.getAgentPai();
        
        if (agentPai==null){
            log.info("Agent non configuré");    
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF );
                                        
        }
        
        return agentPai;
    }
    
    public static class TransactionInfo {
    
        public static float getSoldeBeforeFirstTransaction(List<Transaction2Model> transactions) {
            if (transactions.isEmpty()) {
                return 0; // or throw an exception, depending on your requirements
            }
    
            Transaction2Model firstTransaction = transactions.get(0);
            return firstTransaction.getCodeOperation().equals("cashin")
                    ? firstTransaction.getSoldeBeneficiaireAvant()
                    : firstTransaction.getSoldeAvant();
        }
    
        public static float getSoldeAfterLastTransaction(List<Transaction2Model> transactions) {
            if (transactions.isEmpty()) {
                return 0; // or throw an exception, depending on your requirements
            }
    
            Transaction2Model lastTransaction = transactions.get(transactions.size() - 1);
            return lastTransaction.getCodeOperation().equals("cashin")
                    ? lastTransaction.getSoldeBeneficiaireApres()
                    : lastTransaction.getSoldeApres();
        }
    
        public static float getSumOfNegativeMontant(List<Transaction2Model> transactions) {
            return transactions.stream()
                    .filter(transaction -> transaction.getMontant() < 0)
                    .map(Transaction2Model::getMontant)
                    .reduce(0f, Float::sum);
        }
    
        public static float getSumOfPositiveMontant(List<Transaction2Model> transactions) {
            return transactions.stream()
                    .filter(transaction -> transaction.getMontant() > 0)
                    .map(Transaction2Model::getMontant)
                    .reduce(0f, Float::sum);
        }
    
        // Other methods...

    }
    





}
