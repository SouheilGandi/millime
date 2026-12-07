package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.PaysEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.PaysRepository;
import com.proxy.pay.services.PaysService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class PaysServiceImpl implements PaysService, UniquenessService <PaysEntity, PaysRepository> {

    @Autowired
    private PaysRepository paysRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "pays" ;
     

    @Override
    public PaysEntity create(PaysEntity e) throws Exception {
        // if (!paysRepository.findByPaysCode2(e.getPaysCode2()).isEmpty())
        //         throw new MimException("CRUD", 
        //         ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getPaysCode2()     );
        
        // if (!paysRepository.findByPaysCode3(e.getPaysCode3()).isEmpty())
        //         throw new MimException("CRUD", 
        //         ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getPaysCode3()     );


    validateUniqueFields(e, paysRepository, Map.of(
            "paysCode2", "findByPaysCode2",
            "paysCode3", "findByPaysCode3"
        ), entityName);


        return paysRepository.save(e);
    }
    
    @Override
    public PaysEntity update(Long id, PaysEntity entity) throws Exception {
        // if (!paysRepository.findById(id).isPresent())
        //     throw new MimException("CRUD", 
        //     ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
        //     entityName, 
        //     id.toString()     );


        // if ((!paysRepository.findById(id).get().getPaysCode2().equals(entity.getPaysCode2())) &&
        // 		!paysRepository.findByPaysCode2(entity.getPaysCode2()).isEmpty() )
        //         throw new MimException("CRUD", 
        //         ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, entity.getPaysCode2()     );
        
        // if ((!paysRepository.findById(id).get().getPaysCode3().equals(entity.getPaysCode3())) &&
        // 		!paysRepository.findByPaysCode3(entity.getPaysCode3()).isEmpty() )
        //         throw new MimException("CRUD", 
        //         ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, entity.getPaysCode3()     );
        
                validateUniqueFieldsOnUpdate(id, entity, paysRepository, Map.of(
                    "paysCode2", "findByPaysCode2",
                    "paysCode3", "findByPaysCode3"
                ), "pays");
        entity.setPaysId(id);
        return paysRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        validateEntityExists(id, paysRepository, "pays");

        paysRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        paysRepository.deletePaysByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public PaysEntity getOne(Long id) throws Exception {
        if (!paysRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return paysRepository.findById(id).get();
    }


    @Override
    public List<PaysEntity> getAll() {

        List<PaysEntity> listPays = new ArrayList<PaysEntity>();
        paysRepository.findAll().forEach(listPays::add);
        return listPays;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<PaysEntity> getAll(Pageable pageable) {
		Page<PaysEntity> profPage = paysRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}