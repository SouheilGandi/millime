package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CategorieAgentPaiRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.services.ProfessionService;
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
public class ProfessionServiceImpl implements ProfessionService  , UniquenessService <ProfessionEntity, ProfessionRepository>{

    @Autowired
    private ProfessionRepository professionRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "profession" ;
     

    @Override
    public ProfessionEntity create(ProfessionEntity e) throws Exception {
        // if (!professionRepository.findByProfessionCode(entity.getProfessionCode()).isEmpty())
        //     // // throw new Exception("Code " +entity.getProfessionCode()+" dupliqué ");//+ entityName);
    
       
            validateUniqueFields(e, professionRepository, Map.of(
                "professionCode", "findByProfessionCode"
        
            ), entityName);
            
            return professionRepository.save(e);
    }
    
    @Override
    public ProfessionEntity update(Long id, ProfessionEntity entity) throws Exception {
        // if (!professionRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!professionRepository.findById(id).get().getProfessionCode().equals(entity.getProfessionCode())) &&
        // 		!professionRepository.findByProfessionCode(entity.getProfessionCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getProfessionCode()+" dupliqué "); //+ entityName);
        
       

        validateUniqueFieldsOnUpdate(id, entity, professionRepository, Map.of(
            "professionCode", "findByProfessionCode"
           
        ), entityName);
        entity.setProfessionId(id);
        return professionRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!professionRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
       
       try {
        validateEntityExists(id, professionRepository,entityName);
        professionRepository.deleteById(id);
        return true;
       } catch (DataIntegrityViolationException e) {
           // Catch constraint violation and throw MimException with CRUD 3
           throw new MimException("CRUD", 3);
       }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        professionRepository.deleteProfessionByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ProfessionEntity getOne(Long id) throws Exception {
        if (!professionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return professionRepository.findById(id).get();
    }


    @Override
    public List<ProfessionEntity> getAll() {

        List<ProfessionEntity> listProfession = new ArrayList<ProfessionEntity>();
        professionRepository.findAll().forEach(listProfession::add);
        return listProfession;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<ProfessionEntity> getAll(Pageable pageable) {
		Page<ProfessionEntity> profPage = professionRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}