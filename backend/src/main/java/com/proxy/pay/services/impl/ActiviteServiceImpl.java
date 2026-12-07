package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ActiviteRepository;
import com.proxy.pay.services.ActiviteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class ActiviteServiceImpl implements ActiviteService {

    @Autowired
    private ActiviteRepository activiteRepository;
    private  String entityName = "activite" ;
     
    @Override
    public ActiviteEntity create(ActiviteEntity e) throws Exception {
        
        if (!activiteRepository.findByActiviteCode(e.getActiviteCode()).isEmpty())
         throw new MimException("CRUD", 
            ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getActiviteCode()     );
      
        return activiteRepository.save(e);
    }
    
    @Override
    public ActiviteEntity update(Long id, ActiviteEntity e) throws Exception {
        if (!activiteRepository.findById(id).isPresent()){
            
            throw new MimException("CRUD", 
                                        ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                                        entityName, 
                                        id.toString()     );
        }
          
        if ((!activiteRepository.findById(id).get().getActiviteCode().equals(e.getActiviteCode())) &&
        		!activiteRepository.findByActiviteCode(e.getActiviteCode()).isEmpty() )

            throw new MimException("CRUD", 
                ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE,entityName,e.getActiviteCode()     );     
    
        e.setActiviteId(id);
        return activiteRepository.save(e);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!activiteRepository.findById(id).isPresent())

        throw new MimException("CRUD", 
                                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, entityName, 
                                    id.toString()     );
        
        activiteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        activiteRepository.deleteActiviteByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public ActiviteEntity getOne(Long id) throws Exception {
        if (!activiteRepository.findById(id).isPresent())
            throw new MimException("CRUD", 
                                            ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                                            entityName, 
                                            id.toString()     );
        return activiteRepository.findById(id).get();
    }


    @Override
    public List<ActiviteEntity> getAll() {

        List<ActiviteEntity> listActivite = new ArrayList<ActiviteEntity>();
        activiteRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }
	
	@Override
	public Page<ActiviteEntity> getAll(Pageable pageable) {
		Page<ActiviteEntity> profPage = activiteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}  
}