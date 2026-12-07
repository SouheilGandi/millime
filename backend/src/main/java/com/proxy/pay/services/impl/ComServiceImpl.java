package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.config.Constantes.Transaction;
import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.CritereEntity;
import com.proxy.pay.entities.StatutComEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.TypeComEntity;
import com.proxy.pay.entities.TypeWalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.StatutComRepository;
import com.proxy.pay.repositories.TypeComRepository;
import com.proxy.pay.repositories.TypeWalletRepository;
import com.proxy.pay.services.ComService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ComServiceImpl implements ComService {

    @Autowired
    private ComRepository comRepository;
    @Autowired
    private StatutComRepository statutComRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // @Value("${entity.name.partenaire}")
     private  String entityName = "com" ;

    private StatutComEntity resolveStatutCom(StatutComEntity statut) throws MimException {
        if (statut != null && statut.getStatutComId() != null) {
            Optional<StatutComEntity> optionalStatutCom = statutComRepository.findById(statut.getStatutComId());
            return optionalStatutCom.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }


    @Transactional
    @Override
    public ComEntity create(ComEntity com) throws Exception {
        if (com == null) {
             throw new  MimException ("valeur facturier critère nulle");
        }
        StatutComEntity statutCom = resolveStatutCom(com.getStatutCom());
        ComEntity managedCom;

        com.setStatutCom(statutCom);

        managedCom = entityManager.merge(com);
        return managedCom;
     
    }
     
    // @Override
    // public ComEntity create(ComEntity entity) throws Exception {

    //   if (entity.getComMajorant() > Transaction.Commissions.COM_MAJORANT_MAX)
    //   throw new Exception("Majorant supérieur à la limite");
    //     return comRepository.save(entity);
    // }
    
    @Override
    public ComEntity update(Long id, ComEntity entity) throws Exception {
        if (!comRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            
       if (entity.getComMajorant() > Transaction.Commissions.COM_MAJORANT_MAX)
            throw new Exception("Majorant supérieur à la limite");
        
    
        entity.setComId(id);
        return comRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!comRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            comRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        comRepository.deleteComByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ComEntity getOne(Long id) throws Exception {
        if (!comRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return comRepository.findById(id).get();
    }


    @Override
    public List<ComEntity> getAll() {

        List<ComEntity> listCom = new ArrayList<ComEntity>();
        comRepository.findAll().forEach(listCom::add);
        return listCom;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<ComEntity> getAll(Pageable pageable) {
		Page<ComEntity> profPage = comRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}


    @Autowired
    TypeWalletRepository   typeWalletRepository ;
    
    @Autowired
    OperationRepository typeOpRepository;
    
    @Autowired
    TypeComRepository  typeComRepository;

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public ComEntity addFereignKCom(
        Long typeWalletId, 
        Long typeOpId, 
        Long typeComId, 
        Long comId)
            throws Exception {

        TypeWalletEntity  typeWallet = null;
        TypeOpEntity typeOp;
        TypeComEntity  typeCom;
        ComEntity com = null;

        try {
            if (!typeWalletRepository.findById(typeWalletId).isPresent())
                throw new Exception("Unable to find  type wallet with id " + typeWalletId);

            if (!typeOpRepository.findById(typeOpId).isPresent())
                throw new Exception("Unable to find type OP with id " + typeOpId);

            if (!typeComRepository.findById(typeComId).isPresent())
                throw new Exception("Unable to find type COM with id " + typeComId);

            if (!comRepository.findById(comId).isPresent())
                throw new Exception("Unable to find com with id " + comId);

            typeWallet = typeWalletRepository.getOne(typeWalletId);
            typeOp = typeOpRepository.getOne(typeOpId);
            typeCom = typeComRepository.getOne(typeComId);
            com = comRepository.getOne(comId);

            com.setTypeWallet(typeWallet);
            com.setTypeOp(typeOp);
            com.setTypeCom(typeCom);

            // ppRepository.save(pp);
        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return com;

    }



  
}