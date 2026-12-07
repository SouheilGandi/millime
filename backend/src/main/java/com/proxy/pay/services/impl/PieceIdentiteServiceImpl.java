package com.proxy.pay.services.impl;


import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.NationalitePaysEntity;
import com.proxy.pay.entities.PaysEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.NationalitePaysRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.PaysRepository;
import com.proxy.pay.services.PieceIdentiteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PieceIdentiteServiceImpl implements PieceIdentiteService, UniquenessService <PieceIdentiteEntity, PieceIdentiteRepository>  {

    @Autowired
    private PieceIdentiteRepository pieceIdentityRepository;
    
    @Autowired
    private NationalitePaysRepository nationalitePaysRepository;

    @PersistenceContext
    private EntityManager entityManager;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "pieceIdentity" ;   

    private NationalitePaysEntity resolveNationalite(NationalitePaysEntity nationalite) throws MimException {
        if (nationalite != null && nationalite.getNationalitePaysId() != null) {
            Optional<NationalitePaysEntity> optionalNationalite = nationalitePaysRepository.findById(nationalite.getNationalitePaysId());
            return optionalNationalite.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    @Transactional
    @Override
    public PieceIdentiteEntity create(PieceIdentiteEntity piece) throws Exception {

        if (piece == null) {
             throw new  MimException ("valeur nulle");
        }


        validateUniqueFields(piece, pieceIdentityRepository, Map.of(
            "pieceIdentiteCode", "findByPieceIdentiteCode" ), entityName);

        NationalitePaysEntity nationalite = resolveNationalite(piece.getNationalitePays());
        PieceIdentiteEntity managedNationalite;

        piece.setNationalitePays(null);

        managedNationalite = entityManager.merge(piece);
    
        managedNationalite.setNationalitePays(nationalite);
        return managedNationalite;
     
    }


    
    @Override
    public PieceIdentiteEntity update(Long id, PieceIdentiteEntity entity) throws Exception {
        if (!pieceIdentityRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!pieceIdentityRepository.findById(id).get().getPieceIdentiteCode().equals(entity.getPieceIdentiteCode())) &&
        		!pieceIdentityRepository.findByPieceIdentiteCode(entity.getPieceIdentiteCode()).isEmpty() )
            throw new Exception("Code " +entity.getPieceIdentiteCode()+" dupliqué "); //+ entityName);
        
       
        entity.setPieceIdentiteId(id);
        return pieceIdentityRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!pieceIdentityRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            pieceIdentityRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        pieceIdentityRepository.deletePieceIdentiteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public PieceIdentiteEntity getOne(Long id) throws Exception {
        if (!pieceIdentityRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return pieceIdentityRepository.findById(id).get();
    }


    @Override
    public List<PieceIdentiteEntity> getAll() {

        List<PieceIdentiteEntity> listPieceIdentite = new ArrayList<PieceIdentiteEntity>();
        pieceIdentityRepository.findAll().forEach(listPieceIdentite::add);
        return listPieceIdentite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<PieceIdentiteEntity> getAll(Pageable pageable) {
		Page<PieceIdentiteEntity> profPage = pieceIdentityRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}