package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.StatutOperationEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.StatutOperationRepository;
import com.proxy.pay.services.StatutDemandeService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class StatutDemandeServiceImpl implements StatutDemandeService , UniquenessService <StatutDemandeEntity, StatutDemandeRepository>{

    @Autowired
    private StatutDemandeRepository statutDemandeRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutDemande" ;
     

    @Override
    public StatutDemandeEntity create(StatutDemandeEntity e) throws Exception {
        // if (!statutDemandeRepository.findByStatutDemandeCode(entity.getStatutDemandeCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutDemandeCode()+" dupliqué ");//+ entityName);
      

      
            validateUniqueFields(e, statutDemandeRepository, Map.of(
                "statutDemandeCode", "findByStatutDemandeCode"
        
            ), entityName);


        return statutDemandeRepository.save(e);
    }
    
    @Override
    public StatutDemandeEntity update(Long id, StatutDemandeEntity entity) throws Exception {
        // if (!statutDemandeRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutDemandeRepository.findById(id).get().getStatutDemandeCode().equals(entity.getStatutDemandeCode())) &&
        // 		!statutDemandeRepository.findByStatutDemandeCode(entity.getStatutDemandeCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutDemandeCode()+" dupliqué "); //+ entityName);
    
    
            validateUniqueFieldsOnUpdate(id, entity, statutDemandeRepository, Map.of(
                "statutDemandeCode", "findByStatutDemandeCode"
               
            ), entityName);
      


        entity.setStatutDemandeId(id);
        return statutDemandeRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutDemandeRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
try {

            validateEntityExists(id, statutDemandeRepository,entityName);  
            statutDemandeRepository.deleteById(id);
        return true;
} catch (DataIntegrityViolationException e) {
    // Catch constraint violation and throw MimException with CRUD 3
    throw new MimException("CRUD", 3);
}
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutDemandeRepository.deleteStatutDemandeByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutDemandeEntity getOne(Long id) throws Exception {
        if (!statutDemandeRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutDemandeRepository.findById(id).get();
    }


    @Override
    public List<StatutDemandeEntity> getAll() {

        List<StatutDemandeEntity> listActivite = new ArrayList<StatutDemandeEntity>();
        statutDemandeRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutDemandeEntity> getAll(Pageable pageable) {
		Page<StatutDemandeEntity> profPage = statutDemandeRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}