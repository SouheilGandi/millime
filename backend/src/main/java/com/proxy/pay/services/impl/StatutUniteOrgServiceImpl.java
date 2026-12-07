package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.StatutUniteOrgEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.StatutUniteOrgRepository;
import com.proxy.pay.services.StatutUniteOrgService;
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
public class StatutUniteOrgServiceImpl implements StatutUniteOrgService  , UniquenessService <StatutUniteOrgEntity, StatutUniteOrgRepository>{

    @Autowired
    private StatutUniteOrgRepository statutUniteOrgRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutUniteOrg" ;
     

    @Override
    public StatutUniteOrgEntity create(StatutUniteOrgEntity e) throws Exception {
        // if (!statutUniteOrgRepository.findByStatutUniteOrgCode(entity.getStatutUniteOrgCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutUniteOrgCode()+" dupliqué ");//+ entityName);
      

            validateUniqueFields(e, statutUniteOrgRepository, Map.of(
                "statutUniteOrgCode", "findByStatutUniteOrgCode"
        
            ), entityName);
    


        return statutUniteOrgRepository.save(e);
    }
    
    @Override
    public StatutUniteOrgEntity update(Long id, StatutUniteOrgEntity entity) throws Exception {
        // if (!statutUniteOrgRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutUniteOrgRepository.findById(id).get().getStatutUniteOrgCode().equals(entity.getStatutUniteOrgCode())) &&
        // 		!statutUniteOrgRepository.findByStatutUniteOrgCode(entity.getStatutUniteOrgCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutUniteOrgCode()+" dupliqué "); //+ entityName);
        

            validateUniqueFieldsOnUpdate(id, entity, statutUniteOrgRepository, Map.of(
                "statutUniteOrgCode", "findByStatutUniteOrgCode"
               
            ), entityName);
       
        entity.setStatutUniteOrgId(id);
        return statutUniteOrgRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutUniteOrgRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
try {
            validateEntityExists(id, statutUniteOrgRepository,entityName);  
            statutUniteOrgRepository.deleteById(id);
        return true;
} catch (DataIntegrityViolationException e) {
    // Catch constraint violation and throw MimException with CRUD 3
    throw new MimException("CRUD", 3);
}
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutUniteOrgRepository.deleteStatutUniteOrgByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutUniteOrgEntity getOne(Long id) throws Exception {
        if (!statutUniteOrgRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutUniteOrgRepository.findById(id).get();
    }


    @Override
    public List<StatutUniteOrgEntity> getAll() {

        List<StatutUniteOrgEntity> listStatutUniteOrg = new ArrayList<StatutUniteOrgEntity>();
        statutUniteOrgRepository.findAll().forEach(listStatutUniteOrg::add);
        return listStatutUniteOrg;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutUniteOrgEntity> getAll(Pageable pageable) {
		Page<StatutUniteOrgEntity> profPage = statutUniteOrgRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}