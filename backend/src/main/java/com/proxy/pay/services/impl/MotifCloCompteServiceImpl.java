package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.MotifCloCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.MotifCloCompteRepository;

import com.proxy.pay.services.MotifCloCompteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class MotifCloCompteServiceImpl implements MotifCloCompteService  , UniquenessService <MotifCloCompteEntity, MotifCloCompteRepository> {

    @Autowired
    private MotifCloCompteRepository motifCloCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "motifCloCompte" ;
     

    @Override
    public MotifCloCompteEntity create(MotifCloCompteEntity e) throws Exception {
        // if (!motifCloCompteRepository.findByMotifCloCompteCode(entity.getMotifCloCompteCode()).isEmpty())
        //     throw new Exception("Code " +entity.getMotifCloCompteCode()+" dupliqué ");//+ entityName);
      
        
            validateUniqueFields(e, motifCloCompteRepository, Map.of(
                "motifCloCompteCode", "findByMotifCloCompteCode"

            ), entityName);
    
            return motifCloCompteRepository.save(e);
    }
    
    @Override
    public MotifCloCompteEntity update(Long id, MotifCloCompteEntity entity) throws Exception {
        // if (!motifCloCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!motifCloCompteRepository.findById(id).get().getMotifCloCompteCode().equals(entity.getMotifCloCompteCode())) &&
        // 		!motifCloCompteRepository.findByMotifCloCompteCode(entity.getMotifCloCompteCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getMotifCloCompteCode()+" dupliqué "); //+ entityName);
        

        
            validateUniqueFieldsOnUpdate(id, entity, motifCloCompteRepository, Map.of(
                "motifCloCompteCode", "findByMotifCloCompteCode"
               
            ), entityName);
    
        entity.setMotifCloCompteId(id);
        return motifCloCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!motifCloCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, motifCloCompteRepository,entityName);
         
            motifCloCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        motifCloCompteRepository.deleteMotifCloCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public MotifCloCompteEntity getOne(Long id) throws Exception {
        if (!motifCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return motifCloCompteRepository.findById(id).get();
    }


    @Override
    public List<MotifCloCompteEntity> getAll() {

        List<MotifCloCompteEntity> listActivite = new ArrayList<MotifCloCompteEntity>();
        motifCloCompteRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<MotifCloCompteEntity> getAll(Pageable pageable) {
		Page<MotifCloCompteEntity> profPage = motifCloCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}