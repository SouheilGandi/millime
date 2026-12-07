package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.MotifRejetEntity;
import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.TypeOpSwitchEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.MotifRejetRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TypeOpSwitchRepository;
import com.proxy.pay.services.TypeOpSwitchService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.SQLException;



@Service
public class TypeOpSwitchServiceImpl implements TypeOpSwitchService, UniquenessService <TypeOpSwitchEntity, TypeOpSwitchRepository> {

    @Autowired
    private TypeOpSwitchRepository typeOpSwitchRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "typeOpSwitch" ;





    @Transactional
    @Override
    public TypeOpSwitchEntity create(TypeOpSwitchEntity e) throws Exception {

        validateUniqueFields(e, typeOpSwitchRepository, Map.of(
                "typeOpSwitchPaiCode", "findByTypeOpSwitchPaiCode"
        ), entityName);

        List<TypeOpEntity> managedOps = new ArrayList<>();

        if (e.getTypeOps() != null) {
            for (TypeOpEntity op : e.getTypeOps()) {
                TypeOpEntity managedOp = operationRepository.findById(op.getOperationId())
                        .orElseThrow(() -> new Exception("Operation not found"));

                managedOp.setTypeOpSwitch(e); // 🔥 owning side
                managedOps.add(managedOp);
            }
        }

        e.setTypeOps(managedOps);

        return typeOpSwitchRepository.save(e);
    }
    public TypeOpSwitchEntity update(Long id, TypeOpSwitchEntity entity) throws Exception {
        // if (!typeOpSwitchRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);  
      
        validateUniqueFieldsOnUpdate(id, entity, typeOpSwitchRepository, Map.of(
            "typeOpSwitchPaiCode", "findByTypeOpSwitchPaiCode"
           
        ), entityName);
        entity.setTypeOpSwitchId(id);
        return typeOpSwitchRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!typeOpSwitchRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
        validateEntityExists(id, typeOpSwitchRepository,entityName);  
        typeOpSwitchRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        typeOpSwitchRepository.deleteTypeOpSwitchByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeOpSwitchEntity getOne(Long id) throws Exception {
        if (!typeOpSwitchRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return typeOpSwitchRepository.findById(id).get();
    }


    @Override
    public List<TypeOpSwitchEntity> getAll() {

        List<TypeOpSwitchEntity> listTypeOpSwitch = new ArrayList<TypeOpSwitchEntity>();
        typeOpSwitchRepository.findAll().forEach(listTypeOpSwitch::add);
        return listTypeOpSwitch;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeOpSwitchEntity> getAll(Pageable pageable) {
		Page<TypeOpSwitchEntity> profPage = typeOpSwitchRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Autowired
    SwitchRepository switchPaiRepository;

    @Autowired
    OperationRepository operationRepository;

    @Transactional( rollbackFor  = SQLException.class)
    @Override
    public  TypeOpSwitchEntity addFereignKTypeOpSwitch (
     Long switchPaiId,
   //  Long operationId,
     Long typeOpSwitchId)  throws Exception {
 
         SwitchEntity cAgentPais=null;
        // TypeOpEntity op=null;
         TypeOpSwitchEntity typeOpSwitch=null;
            
         try{
             if (!switchPaiRepository.findById(switchPaiId).isPresent())
               throw new Exception("Unable to find  switchPai with id " + switchPaiId);
              
            
            //  if (!operationRepository.findById(operationId).isPresent())
            //        throw new Exception("Unable to find niveauCompte with id " + operationId);
     
           
             typeOpSwitch = typeOpSwitchRepository.getById(typeOpSwitchId);
 
             cAgentPais= switchPaiRepository.getById(switchPaiId);
            // op=operationRepository.getById(operationId);
 
           
             typeOpSwitch.setSwitchPai(cAgentPais);
            // typeOpSwitch.setTypeOp(op);
 
 
 
   
       }
       catch(SQLException sqlException){
          System.out.println(sqlException.getMessage());
       }
   
           return typeOpSwitch;
   
     }




  
}