package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.services.StatutCompteService;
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
public class StatutCompteServiceImpl implements StatutCompteService , UniquenessService <StatutCompteEntity, StatutCompteRepository>{

    @Autowired
    private StatutCompteRepository statutCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutCompte" ;
     

    @Override
    public StatutCompteEntity create(StatutCompteEntity e) throws Exception {
        // if (!statutCompteRepository.findByStatutCompteCode(entity.getStatutCompteCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutCompteCode()+" dupliqué ");//+ entityName);
      

            validateUniqueFields(e, statutCompteRepository, Map.of(
                "statutCompteCode", "findByStatutCompteCode"
        
            ), entityName);


        return statutCompteRepository.save(e);
    }
    
    @Override
    public StatutCompteEntity update(Long id, StatutCompteEntity entity) throws Exception {
        // if (!statutCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutCompteRepository.findById(id).get().getStatutCompteCode().equals(entity.getStatutCompteCode())) &&
        // 		!statutCompteRepository.findByStatutCompteCode(entity.getStatutCompteCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutCompteCode()+" dupliqué "); //+ entityName);
    

            validateUniqueFieldsOnUpdate(id, entity, statutCompteRepository, Map.of(
                "statutCompteCode", "findByStatutCompteCode"
               
            ), entityName);
       
        entity.setStatutCompteId(id);
        return statutCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
         try {
            validateEntityExists(id, statutCompteRepository,entityName);  
            statutCompteRepository.deleteById(id);
        return true;
         } catch (DataIntegrityViolationException e) {
             // Catch constraint violation and throw MimException with CRUD 3
             throw new MimException("CRUD", 3);
         }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutCompteRepository.deleteStatutCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutCompteEntity getOne(Long id) throws Exception {
        if (!statutCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutCompteRepository.findById(id).get();
    }


    @Override
    public List<StatutCompteEntity> getAll() {

        List<StatutCompteEntity> listStatutCompte = new ArrayList<StatutCompteEntity>();
        statutCompteRepository.findAll().forEach(listStatutCompte::add);
        return listStatutCompte;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutCompteEntity> getAll(Pageable pageable) {
		Page<StatutCompteEntity> profPage = statutCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}