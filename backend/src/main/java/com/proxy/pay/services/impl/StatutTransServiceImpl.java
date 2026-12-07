package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.services.StatutTransService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class StatutTransServiceImpl implements StatutTransService , UniquenessService <StatutTransEntity, StatutTransRepository> {

    @Autowired
    private StatutTransRepository statutTransRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutTrans" ;
     

    @Override
    public StatutTransEntity create(StatutTransEntity e) throws Exception {
        // if (!statutTransRepository.findByStatutTransCode(entity.getStatutTransCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutTransCode()+" dupliqué ");//+ entityName);
      
        validateUniqueFields(e, statutTransRepository, Map.of(
            "statutTransCode", "findByStatutTransCode"
    
        ), entityName);

      
            return statutTransRepository.save(e);
    }
    
    @Override
    public StatutTransEntity update(Long id, StatutTransEntity entity) throws Exception {
        // if (!statutTransRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutTransRepository.findById(id).get().getStatutTransCode().equals(entity.getStatutTransCode())) &&
        // 		!statutTransRepository.findByStatutTransCode(entity.getStatutTransCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutTransCode()+" dupliqué "); //+ entityName);
            validateUniqueFieldsOnUpdate(id, entity, statutTransRepository, Map.of(
                "statutTransCode", "findByStatutTransCode"
               
            ), entityName);
    
        entity.setStatutTransId(id);
        return statutTransRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutTransRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, statutTransRepository,entityName);  
          
            statutTransRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutTransRepository.deleteStatutTransByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutTransEntity getOne(Long id) throws Exception {
        if (!statutTransRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutTransRepository.findById(id).get();
    }


    @Override
    public List<StatutTransEntity> getAll() {

        List<StatutTransEntity> listStatutTrans = new ArrayList<StatutTransEntity>();
        statutTransRepository.findAll().forEach(listStatutTrans::add);
        return listStatutTrans;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutTransEntity> getAll(Pageable pageable) {
		Page<StatutTransEntity> profPage = statutTransRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}