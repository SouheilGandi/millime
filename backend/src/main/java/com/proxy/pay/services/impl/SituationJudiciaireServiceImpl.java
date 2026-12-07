package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.FormeJuridiqueEntity;
import com.proxy.pay.entities.SituationJudiciaireEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.FormeJuridiqueRepository;
import com.proxy.pay.repositories.SituationJudiciaireRepository;
import com.proxy.pay.services.SituationJudiciaireService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;

@Service
public class SituationJudiciaireServiceImpl implements SituationJudiciaireService , UniquenessService <SituationJudiciaireEntity, SituationJudiciaireRepository> {

    @Autowired
    private SituationJudiciaireRepository situationJudiciaireRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "situationJudiciaire" ;
     

    @Override
    public SituationJudiciaireEntity create(SituationJudiciaireEntity e) throws Exception {
        // if (!situationJudiciaireRepository.findBySituationJudiciaireCode(entity.getSituationJudiciaireCode()).isEmpty())
        //     throw new Exception("Code " +entity.getSituationJudiciaireCode()+" dupliqué ");//+ entityName);
      
// 


        validateUniqueFields(e, situationJudiciaireRepository, Map.of(
            "situationJudiciaireCode", "findBySituationJudiciaireCode"
    
        ), entityName);
        return situationJudiciaireRepository.save(e);
    }
    
    @Override
    public SituationJudiciaireEntity update(Long id, SituationJudiciaireEntity entity) throws Exception {
        // if (!situationJudiciaireRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!situationJudiciaireRepository.findById(id).get().getSituationJudiciaireCode().equals(entity.getSituationJudiciaireCode())) &&
        // 		!situationJudiciaireRepository.findBySituationJudiciaireCode(entity.getSituationJudiciaireCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getSituationJudiciaireCode()+" dupliqué "); //+ entityName);
        
       
        validateUniqueFieldsOnUpdate(id, entity, situationJudiciaireRepository, Map.of(
            "situationJudiciaireCode", "findBySituationJudiciaireCode"
           
        ), entityName);
        entity.setSituationJudiciaireId(id);
        return situationJudiciaireRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!situationJudiciaireRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
           try {
             validateEntityExists(id, situationJudiciaireRepository,entityName);
            situationJudiciaireRepository.deleteById(id);
        return true;
           } catch (DataIntegrityViolationException e) {
               // Catch constraint violation and throw MimException with CRUD 3
               throw new MimException("CRUD", 3);
           }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        situationJudiciaireRepository.deleteSituationJudiciaireByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public SituationJudiciaireEntity getOne(Long id) throws Exception {
        if (!situationJudiciaireRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return situationJudiciaireRepository.findById(id).get();
    }


    @Override
    public List<SituationJudiciaireEntity> getAll() {

        List<SituationJudiciaireEntity> listSituationJudiciaire = new ArrayList<SituationJudiciaireEntity>();
        situationJudiciaireRepository.findAll().forEach(listSituationJudiciaire::add);
        return listSituationJudiciaire;
    }


	
	@Override
	public Page<SituationJudiciaireEntity> getAll(Pageable pageable) {
		Page<SituationJudiciaireEntity> profPage = situationJudiciaireRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}