package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.StatutCaisseEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutCaisseRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.services.StatutCaisseService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class StatutCaisseServiceImpl implements StatutCaisseService , UniquenessService <StatutCaisseEntity, StatutCaisseRepository> {

    @Autowired
    private StatutCaisseRepository statutCaisseRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "activite" ;
     

    @Override
    public StatutCaisseEntity create(StatutCaisseEntity e) throws Exception {
        // if (!activiteRepository.findByStatutCaisseCode(entity.getStatutCaisseCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutCaisseCode()+" dupliqué ");//+ entityName);
      


        validateUniqueFields(e, statutCaisseRepository, Map.of(
            "statutCaisseCode", "findByStatutCaisseCode"
    
        ), entityName);

        return statutCaisseRepository.save(e);
    }
    
    @Override
    public StatutCaisseEntity update(Long id, StatutCaisseEntity entity) throws Exception {
        // if (!statutCaisseRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutCaisseRepository.findById(id).get().getStatutCaisseCode().equals(entity.getStatutCaisseCode())) &&
        // 		!statutCaisseRepository.findByStatutCaisseCode(entity.getStatutCaisseCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutCaisseCode()+" dupliqué "); //+ entityName);
        
            validateUniqueFieldsOnUpdate(id, entity, statutCaisseRepository, Map.of(
                "statutCaisseCode", "findByStatutCaisseCode"
               
            ), entityName);
        entity.setStatutCaisseId(id);
        return statutCaisseRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutCaisseRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
         
            validateEntityExists(id, statutCaisseRepository,entityName);  
            statutCaisseRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutCaisseRepository.deleteStatutCaisseByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutCaisseEntity getOne(Long id) throws Exception {
        if (!statutCaisseRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutCaisseRepository.findById(id).get();
    }


    @Override
    public List<StatutCaisseEntity> getAll() {

        List<StatutCaisseEntity> listStatutCaisse = new ArrayList<StatutCaisseEntity>();
        statutCaisseRepository.findAll().forEach(listStatutCaisse::add);
        return listStatutCaisse;
    }
	
	@Override
	public Page<StatutCaisseEntity> getAll(Pageable pageable) {
		Page<StatutCaisseEntity> profPage = statutCaisseRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}