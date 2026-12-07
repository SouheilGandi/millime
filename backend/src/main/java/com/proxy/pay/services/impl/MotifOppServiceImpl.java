package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.MotifOppEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.MotifOppRepository;
import com.proxy.pay.services.MotifOppService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class MotifOppServiceImpl implements MotifOppService , UniquenessService <MotifOppEntity, MotifOppRepository>{

    @Autowired
    private MotifOppRepository motifOppRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "motifOpp" ;
     

    @Override
    public MotifOppEntity create(MotifOppEntity e) throws Exception {
        // if (!motifOppRepository.findByMotifOppCode(entity.getMotifOppCode()).isEmpty())
        //     throw new Exception("Code " +entity.getMotifOppCode()+" dupliqué ");//+ entityName);
      
      
      
            validateUniqueFields(e, motifOppRepository, Map.of(
                "motifOppCode", "findByMotifOppCode"

            ), entityName);
            return motifOppRepository.save(e);
    }
    
    @Override
    public MotifOppEntity update(Long id, MotifOppEntity entity) throws Exception {
        // if (!motifOppRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!motifOppRepository.findById(id).get().getMotifOppCode().equals(entity.getMotifOppCode())) &&
        // 		!motifOppRepository.findByMotifOppCode(entity.getMotifOppCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getMotifOppCode()+" dupliqué "); //+ entityName);
        

            validateUniqueFieldsOnUpdate(id, entity, motifOppRepository, Map.of(
                "motifOppCode", "findByMotifOppCode"
               
            ), entityName);
    
    
        entity.setMotifOppId(id);
        return motifOppRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!motifOppRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
        validateEntityExists(id, motifOppRepository,entityName);    
        motifOppRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        motifOppRepository.deleteMotifOppByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public MotifOppEntity getOne(Long id) throws Exception {
        if (!motifOppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return motifOppRepository.findById(id).get();
    }


    @Override
    public List<MotifOppEntity> getAll() {

        List<MotifOppEntity> listMotifOpp = new ArrayList<MotifOppEntity>();
        motifOppRepository.findAll().forEach(listMotifOpp::add);
        return listMotifOpp;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<MotifOppEntity> getAll(Pageable pageable) {
		Page<MotifOppEntity> profPage = motifOppRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}