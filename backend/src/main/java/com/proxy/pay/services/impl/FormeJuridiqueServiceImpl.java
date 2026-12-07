package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.FormeJuridiqueEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.FormeJuridiqueRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.services.FormeJuridiqueService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class FormeJuridiqueServiceImpl implements FormeJuridiqueService , UniquenessService <FormeJuridiqueEntity, FormeJuridiqueRepository> {

    @Autowired
    private FormeJuridiqueRepository formeJuridiqueRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "formeJuridique" ;
     

    @Override
    public FormeJuridiqueEntity create(FormeJuridiqueEntity e) throws Exception {
        // if (!formeJuridiqueRepository.findByFormeJuridiqueCode(entity.getFormeJuridiqueCode()).isEmpty())
        //     throw new Exception("Code " +entity.getFormeJuridiqueCode()+" dupliqué ");//+ entityName);
      

        validateUniqueFields(e, formeJuridiqueRepository, Map.of(
            "formeJuridiqueCode", "findByFormeJuridiqueCode"
    
        ), entityName);
        return formeJuridiqueRepository.save(e);
    }
    
    @Override
    public FormeJuridiqueEntity update(Long id, FormeJuridiqueEntity entity) throws Exception {
        // if (!formeJuridiqueRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!formeJuridiqueRepository.findById(id).get().getFormeJuridiqueCode().equals(entity.getFormeJuridiqueCode())) &&
        // 		!formeJuridiqueRepository.findByFormeJuridiqueCode(entity.getFormeJuridiqueCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getFormeJuridiqueCode()+" dupliqué "); //+ entityName);
       


        validateUniqueFieldsOnUpdate(id, entity, formeJuridiqueRepository, Map.of(
            "formeJuridiqueCode", "findByFormeJuridiqueCode"
           
        ), entityName);
        entity.setFormeJuridiqueId(id);
        return formeJuridiqueRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!formeJuridiqueRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
       try {
            validateEntityExists(id, formeJuridiqueRepository,entityName);
            formeJuridiqueRepository.deleteById(id);
        return true;
       } catch (DataIntegrityViolationException e) {
           // Catch constraint violation and throw MimException with CRUD 3
           throw new MimException("CRUD", 3);
       }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        formeJuridiqueRepository.deleteFormeJuridiqueByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public FormeJuridiqueEntity getOne(Long id) throws Exception {
        if (!formeJuridiqueRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return formeJuridiqueRepository.findById(id).get();
    }


    @Override
    public List<FormeJuridiqueEntity> getAll() {

        List<FormeJuridiqueEntity> listFormeJuridique = new ArrayList<FormeJuridiqueEntity>();
        formeJuridiqueRepository.findAll().forEach(listFormeJuridique::add);
        return listFormeJuridique;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<FormeJuridiqueEntity> getAll(Pageable pageable) {
		Page<FormeJuridiqueEntity> profPage = formeJuridiqueRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}