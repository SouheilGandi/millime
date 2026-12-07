package com.proxy.pay.services.impl;

import java.util.*;
import java.sql.SQLException;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.TypeOpSwitchEntity;
import com.proxy.pay.entities.StatutOperationEntity;


import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.OperationRepository;

import com.proxy.pay.repositories.StatutOperationRepository;
import com.proxy.pay.repositories.TypeOpSwitchRepository;
import com.proxy.pay.services.OperationService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;

@Service
public class OperationServiceImpl implements OperationService , UniquenessService <TypeOpEntity, OperationRepository> {

    @Autowired
    private OperationRepository operationRepository;
    @Autowired
    private StatutOperationRepository statutOperationRepository;

    // @Value("${entity.name.partenaire}")
     private  String entityName = "operation" ;
     

    @Override
    public TypeOpEntity create(TypeOpEntity e) throws Exception {
        // if (!operationRepository.findByOperationCode(entity.getOperationCode()).isEmpty())
        //     throw new Exception("Code " +entity.getOperationCode()+" dupliqué ");//+ entityName);
      
            

            validateUniqueFields(e, operationRepository, Map.of(
                "operationCode", "findByOperationCode"
        
            ), entityName);

        // if(e.getStatutOperation().getOperation()==null)
        //     e.getStatutOperation().setOperation(new ArrayList<TypeOpEntity>());
    
        return operationRepository.save(e);
    }
    
    @Override
    public TypeOpEntity update(Long id, TypeOpEntity entity) throws Exception {
        // if (!operationRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!operationRepository.findById(id).get().getOperationCode().equals(entity.getOperationCode())) &&
        // 		!operationRepository.findByOperationCode(entity.getOperationCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getOperationCode()+" dupliqué "); //+ entityName);
        
            validateUniqueFieldsOnUpdate(id, entity, operationRepository, Map.of(
                "operationCode", "findByOperationCode"
               
            ), entityName);
        entity.setOperationId(id);
        return operationRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!operationRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, operationRepository,entityName);  
            operationRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        operationRepository.deleteOperationByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeOpEntity getOne(Long id) throws Exception {
        if (!operationRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return operationRepository.findById(id).get();
    }


    @Override
    public List<TypeOpEntity> getAll() {

        List<TypeOpEntity> listOperation = new ArrayList<TypeOpEntity>();
        operationRepository.findAll().forEach(listOperation::add);
        return listOperation;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeOpEntity> getAll(Pageable pageable) {
		Page<TypeOpEntity> profPage = operationRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Transactional(  rollbackFor  = SQLException.class)
    @Override
    public TypeOpEntity addForeignKeys (Long statutOperationId, Long typeOpSwitchId, Long operationId)  throws Exception {

    StatutOperationEntity statut = null ;
    TypeOpEntity op = null ;
    
    try{
        if (!statutOperationRepository.findById(statutOperationId).isPresent())
        	throw new Exception("Unable to find  Statut Operation with id " + statutOperationId);
        
        if (!operationRepository.findById(operationId).isPresent())
            throw new Exception("Unable to find operation with id " +operationId );

       
        

        statut = statutOperationRepository.getOne(statutOperationId);
        op = operationRepository.getOne(operationId);
        
        op.setStatutOperation(statut);
       

        //ppRepository.save(pp);
    }
    catch(SQLException sqlException){
        System.out.println(sqlException.getMessage());
    }

        return op;

    }



  
}