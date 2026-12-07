package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.MotifOppEntity;
import com.proxy.pay.entities.MotifRejetEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.MotifOppRepository;
import com.proxy.pay.repositories.MotifRejetRepository;
import com.proxy.pay.services.MotifRejetService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class MotifRejetServiceImpl implements MotifRejetService , UniquenessService <MotifRejetEntity, MotifRejetRepository> {

    @Autowired
    private MotifRejetRepository motifRejetRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "MotifRejet" ;
     

    @Override
    public MotifRejetEntity create(MotifRejetEntity e) throws Exception {
        // if (!motifRejetRepository.findByMotifRejetCode(entity.getMotifRejetCode()).isEmpty())
        //     throw new Exception("Code " +entity.getMotifRejetCode()+" dupliqué ");//+ entityName);
      
        
            validateUniqueFields(e, motifRejetRepository, Map.of(
                "motifRejetCode", "findByMotifRejetCode"

            ), entityName);
        
        
            return motifRejetRepository.save(e);
    }
    
    @Override
    public MotifRejetEntity update(Long id, MotifRejetEntity entity) throws Exception {
        // if (!motifRejetRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!motifRejetRepository.findById(id).get().getMotifRejetCode().equals(entity.getMotifRejetCode())) &&
        // 		!motifRejetRepository.findByMotifRejetCode(entity.getMotifRejetCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getMotifRejetCode()+" dupliqué "); //+ entityName);
        
            validateUniqueFieldsOnUpdate(id, entity, motifRejetRepository, Map.of(
                "motifRejetCode", "findByMotifRejetCode"
               
            ), entityName);
    
        entity.setMotifRejetId(id);
        return motifRejetRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!motifRejetRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
          try {
            validateEntityExists(id, motifRejetRepository,entityName);   
            motifRejetRepository.deleteById(id);
        return true;
          } catch (DataIntegrityViolationException e) {
              // Catch constraint violation and throw MimException with CRUD 3
              throw new MimException("CRUD", 3);
          }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        motifRejetRepository.deleteMotifRejetByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public MotifRejetEntity getOne(Long id) throws Exception {
        if (!motifRejetRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return motifRejetRepository.findById(id).get();
    }


    @Override
    public List<MotifRejetEntity> getAll() {

        List<MotifRejetEntity> listMotifRejet = new ArrayList<MotifRejetEntity>();
        motifRejetRepository.findAll().forEach(listMotifRejet::add);
        return listMotifRejet;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<MotifRejetEntity> getAll(Pageable pageable) {
		Page<MotifRejetEntity> profPage = motifRejetRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}