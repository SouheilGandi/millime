package com.proxy.pay.services.impl;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.MotifOppEntity;
import com.proxy.pay.entities.OppEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.MotifOppRepository;
import com.proxy.pay.repositories.OppRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.OppService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class OppServiceImpl implements OppService {

    @Autowired
    private OppRepository oppRepository;
    @Autowired
    private MotifOppRepository motifOppRepository;
    @Autowired
    private WalletRepository walletRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "opp" ;
 
    @PersistenceContext
    private EntityManager entityManager;


    private MotifOppEntity resolveMotifOpp(MotifOppEntity motifOpp) throws MimException {
        if (motifOpp != null && motifOpp.getMotifOppId() != null) {
            Optional<MotifOppEntity> optionalMotifOpp = motifOppRepository.findById(motifOpp.getMotifOppId());
            return optionalMotifOpp.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    private WalletEntity resolveWallet(WalletEntity wallet) throws MimException {
        if (wallet != null && wallet.getWalletId() != null) {
            Optional<WalletEntity> optionalWallet = walletRepository.findById(wallet.getWalletId());
            return optionalWallet.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    @Transactional
    @Override
    public OppEntity create(OppEntity opp) throws Exception {

        if (opp == null) {
             throw new  MimException ("Opp nulle");
        }
        MotifOppEntity motifOpp = resolveMotifOpp(opp.getMotifOpp());
        WalletEntity wallet = resolveWallet(opp.getWallet());
        OppEntity managedOpp;

        opp.setMotifOpp(null);
        opp.setWallet(null);

        managedOpp = entityManager.merge(opp);
    
        managedOpp.setMotifOpp(motifOpp);
        managedOpp.setWallet(wallet);

        return managedOpp;
     
    }
    

    
    @Override
    public OppEntity update(Long id, OppEntity entity) throws Exception {
        if (!oppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
       
        entity.setOppId(id);
        return oppRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!oppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            oppRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        oppRepository.deleteOppByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public OppEntity getOne(Long id) throws Exception {
        if (!oppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return oppRepository.findById(id).get();
    }


    @Override
    public List<OppEntity> getAll() {

        List<OppEntity> listOpp = new ArrayList<OppEntity>();
        oppRepository.findAll().forEach(listOpp::add);
        return listOpp;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<OppEntity> getAll(Pageable pageable) {
		Page<OppEntity> profPage = oppRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}