package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.StatutOperationEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.StatutOperationRepository;
import com.proxy.pay.services.StatutOperationService;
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
public class StatutOperationServiceImpl implements StatutOperationService , UniquenessService <StatutOperationEntity, StatutOperationRepository> {

    @Autowired
    private StatutOperationRepository statutOperationRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutOperation" ;
     

    @Override
    public StatutOperationEntity create(StatutOperationEntity e) throws Exception {
        // if (!statutOperationRepository.findByStatutOperationCode(entity.getStatutOperationCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutOperationCode()+" dupliqué ");//+ entityName);
      
            validateUniqueFields(e, statutOperationRepository, Map.of(
                "statutOperationCode", "findByStatutOperationCode"
        
            ), entityName);
        
        
            return statutOperationRepository.save(e);
    }
    
    @Override
    public StatutOperationEntity update(Long id, StatutOperationEntity entity) throws Exception {
        // if (!statutOperationRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutOperationRepository.findById(id).get().getStatutOperationCode().equals(entity.getStatutOperationCode())) &&
        // 		!statutOperationRepository.findByStatutOperationCode(entity.getStatutOperationCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutOperationCode()+" dupliqué "); //+ entityName);
        
       

            validateUniqueFieldsOnUpdate(id, entity, statutOperationRepository, Map.of(
                "statutOperationCode", "findByStatutOperationCode"
               
            ), entityName);
      
      

        entity.setStatutOperationId(id);
        return statutOperationRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutOperationRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
       try {
        validateEntityExists(id, statutOperationRepository,entityName);  
        statutOperationRepository.deleteById(id);
        return true;
       } catch (DataIntegrityViolationException e) {
           // Catch constraint violation and throw MimException with CRUD 3
           throw new MimException("CRUD", 3);
       }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutOperationRepository.deleteStatutOperationByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutOperationEntity getOne(Long id) throws Exception {
        if (!statutOperationRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutOperationRepository.findById(id).get();
    }


    @Override
    public List<StatutOperationEntity> getAll() {

        List<StatutOperationEntity> listStatutOperation = new ArrayList<StatutOperationEntity>();
        statutOperationRepository.findAll().forEach(listStatutOperation::add);
        return listStatutOperation;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutOperationEntity> getAll(Pageable pageable) {
		Page<StatutOperationEntity> profPage = statutOperationRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}