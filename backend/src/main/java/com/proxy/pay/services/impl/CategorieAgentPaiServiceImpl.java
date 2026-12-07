package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CategorieAgentPaiRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CategorieAgentPaiService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class CategorieAgentPaiServiceImpl implements CategorieAgentPaiService , UniquenessService <CategorieAgentPaiEntity, CategorieAgentPaiRepository>{

    @Autowired
    private CategorieAgentPaiRepository categorieAgentPaiRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "categorieAgentPai" ;
     

    @Override
    public CategorieAgentPaiEntity create(CategorieAgentPaiEntity e) throws Exception {
        
     
            validateUniqueFields(e, categorieAgentPaiRepository, Map.of(
                "categorieAgentPaiCode", "findByCategorieAgentPaiCode"
        
            ), entityName);
            
     
            return categorieAgentPaiRepository.save(e);
    }
    
    @Override
    public CategorieAgentPaiEntity update(Long id, CategorieAgentPaiEntity entity) throws Exception {
        // if (!categorieAgentPaiRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!categorieAgentPaiRepository.findById(id).get().getCategorieAgentPaiCode().equals(entity.getCategorieAgentPaiCode())) &&
        // 		!categorieAgentPaiRepository.findByCategorieAgentPaiCode(entity.getCategorieAgentPaiCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getCategorieAgentPaiCode()+" dupliqué "); //+ entityName);
        
    
        validateUniqueFieldsOnUpdate(id, entity, categorieAgentPaiRepository, Map.of(
            "categorieAgentPaiCode", "findByCategorieAgentPaiCode"
           
        ), entityName);



        entity.setCategorieAgentPaiId(id);
        return categorieAgentPaiRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!categorieAgentPaiRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
try {
            validateEntityExists(id, categorieAgentPaiRepository,entityName);

            categorieAgentPaiRepository.deleteById(id);
        return true;
} catch (DataIntegrityViolationException e) {
    // Catch constraint violation and throw MimException with CRUD 3
    throw new MimException("CRUD", 3);
}
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        categorieAgentPaiRepository.deleteCategorieAgentPaiByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public CategorieAgentPaiEntity getOne(Long id) throws Exception {
        if (!categorieAgentPaiRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return categorieAgentPaiRepository.findById(id).get();
    }


    @Override
    public List<CategorieAgentPaiEntity> getAll() {

        List<CategorieAgentPaiEntity> listCategorieAgentPai = new ArrayList<CategorieAgentPaiEntity>();
        categorieAgentPaiRepository.findAll().forEach(listCategorieAgentPai::add);
        return listCategorieAgentPai;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<CategorieAgentPaiEntity> getAll(Pageable pageable) {
		Page<CategorieAgentPaiEntity> profPage = categorieAgentPaiRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}