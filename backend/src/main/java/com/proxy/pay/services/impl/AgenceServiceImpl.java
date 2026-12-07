package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;


import com.proxy.pay.entities.AgenceEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.StatutUniteOrgEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.StatutUniteOrgRepository;
import com.proxy.pay.services.AgenceService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AgenceServiceImpl implements AgenceService , UniquenessService <AgenceEntity, AgenceRepository> {

    @Autowired
    private AgenceRepository agenceRepository;
    
    @Autowired
    private InsFinRepository insFinRepository;

        
    @Autowired
    private StatutUniteOrgRepository statutUniteOrgRepository;
    
    // @Value("${entity.name.partenaire}")
     private  String entityName = "agence" ;
    private static final String STATUT_CLOTURE_CODE = "CLOTURE"; // or "CLOTURE" or whatever your code is
    private static final String STATUT_ACTIVE_CODE = "ACTIVE";  // or "ACTIVE" or whatever your code is

    @Override
    public AgenceEntity create(AgenceEntity e) throws Exception {
        // if (!agenceRepository.findByAgenceCodeRegulateur(entity.getAgenceCodeRegulateur()).isEmpty())
        //     throw new Exception("Code " +entity.getAgenceCodeRegulateur()+" dupliqué ");//+ entityName);
      
        
            validateUniqueFields(e, agenceRepository, Map.of(
                "agenceCodeRegulateur", "findByAgenceCodeRegulateur"
        
            ), entityName);
            
    
            return agenceRepository.save(e);
    }
    
    @Transactional( rollbackFor  = SQLException.class)
    @Override
    public AgenceEntity addFereignInsFin (Long insFinId,Long statutId, Long agenceId) throws Exception{

        InsFinEntity insFin = null ;
        AgenceEntity ag = null ;
        StatutUniteOrgEntity statut=null;
           
        try{
        if (!insFinRepository.findById(insFinId).isPresent())
        	throw new Exception("Unable to find   Ins. Fin. with id " + insFinId);
        
        if (!agenceRepository.findById(agenceId).isPresent())
            throw new Exception("Unable to find agence with id " + agenceId);
          
        if (!statutUniteOrgRepository.findById(statutId).isPresent())
            throw new Exception("Unable to find statut with id " + statutId);
                   
         insFin = insFinRepository.getById(insFinId);
         statut = statutUniteOrgRepository.getById(statutId);
        
         ag = agenceRepository.getById(agenceId);
        
         ag.setInsFin(insFin);
         ag.setStatut(statut);

       

        //ppRepository.save(pp);
    }
    catch(SQLException sqlException){
       // System.out.println(sqlException.getMessage());
    }

        return ag;

    }



    @Override
    public AgenceEntity update(Long id, AgenceEntity entity) throws Exception {
        if (!agenceRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!agenceRepository.findById(id).get().getAgenceCodeRegulateur().equals(entity.getAgenceCodeRegulateur())) &&
        		!agenceRepository.findByAgenceCodeRegulateur(entity.getAgenceCodeRegulateur()).isEmpty() )
            throw new Exception("Code " +entity.getAgenceCodeRegulateur()+" dupliqué "); //+ entityName);
        
    
        entity.setAgenceId(id);
        return agenceRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!agenceRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            agenceRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        agenceRepository.deleteAgenceByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public AgenceEntity getOne(Long id) throws Exception {
        if (!agenceRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return agenceRepository.findById(id).get();
    }


    @Override
    public List<AgenceEntity> getAll() {

        List<AgenceEntity> listAgence = new ArrayList<AgenceEntity>();
        agenceRepository.findAll().forEach(listAgence::add);
        updateExpiredAgences(listAgence);

        return listAgence;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
    @Transactional
    @Override
    public void updateExpiredAgences(List<AgenceEntity> agences) {
        LocalDate today = LocalDate.now();

        // Get the "Clôture" statut from database - now handling List
        List<StatutUniteOrgEntity> statutClotureeList = statutUniteOrgRepository.findByStatutUniteOrgCode(STATUT_CLOTURE_CODE);

        if (statutClotureeList == null || statutClotureeList.isEmpty()) {
            // Log warning and return without updating
            System.out.println("Warning: Statut 'Clôture' not found with code: " + STATUT_CLOTURE_CODE);
            return;
        }

        // Get the first statut from the list (should be only one if code is unique)
        StatutUniteOrgEntity statutCloturee = statutClotureeList.get(0);

        List<AgenceEntity> agencesToUpdate = new ArrayList<>();

        for (AgenceEntity agence : agences) {
            // Check if closing date is in the past AND current statut is not already "Clôture"
            if (agence.getAgenceCloDate() != null &&
                    agence.getAgenceCloDate().isBefore(today) &&
                    (agence.getStatut() == null || !STATUT_CLOTURE_CODE.equals(agence.getStatut().getStatutUniteOrgCode()))) {

                agence.setStatut(statutCloturee);
                agencesToUpdate.add(agence);
            }
        }

        // Save only if there are agences to update
        if (!agencesToUpdate.isEmpty()) {
            agenceRepository.saveAll(agencesToUpdate);
        }
    }
	
	@Override
	public Page<AgenceEntity> getAll(Pageable pageable) {
		Page<AgenceEntity> profPage = agenceRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}