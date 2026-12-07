package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.AgregateurEntity;
import com.proxy.pay.entities.TypeReclamEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.AgregateurRepository;
import com.proxy.pay.repositories.TypeReclamRepository;
import com.proxy.pay.services.AgregateurService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class AgregateurServiceImpl implements AgregateurService , UniquenessService <AgregateurEntity, AgregateurRepository> {

    @Autowired
    private AgregateurRepository agregateurRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "agregateur" ;
     

    @Override
    public AgregateurEntity create(AgregateurEntity e) throws Exception {
        // if (!agregateurRepository.findByAgregateurCode(entity.getAgregateurCode()).isEmpty())
        //     throw new Exception("Code " +entity.getAgregateurCode()+" dupliqué ");//+ entityName);
      
            validateUniqueFields(e, agregateurRepository, Map.of(
                "agregateurCode", "findByAgregateurCode"
        
            ), entityName);

        return agregateurRepository.save(e);
    }
    
    @Override
    public AgregateurEntity update(Long id, AgregateurEntity entity) throws Exception {
        // if (!agregateurRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!agregateurRepository.findById(id).get().getAgregateurCode().equals(entity.getAgregateurCode())) &&
        // 		!agregateurRepository.findByAgregateurCode(entity.getAgregateurCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getAgregateurCode()+" dupliqué "); //+ entityName);
        
    

            validateUniqueFieldsOnUpdate(id, entity, agregateurRepository, Map.of(
                "agregateurCode", "findByAgregateurCode"
        
               
            ), entityName);
        entity.setAgregateurId(id);
        return agregateurRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!agregateurRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, agregateurRepository,entityName); 
            agregateurRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        agregateurRepository.deleteAgregateurByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public AgregateurEntity getOne(Long id) throws Exception {
        if (!agregateurRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return agregateurRepository.findById(id).get();
    }


    @Override
    public List<AgregateurEntity> getAll() {

        List<AgregateurEntity> listAgregateur = new ArrayList<AgregateurEntity>();
        agregateurRepository.findAll().forEach(listAgregateur::add);
        return listAgregateur;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<AgregateurEntity> getAll(Pageable pageable) {
		Page<AgregateurEntity> profPage = agregateurRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}