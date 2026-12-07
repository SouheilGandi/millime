package com.proxy.pay.services.impl;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CritereEntity;
import com.proxy.pay.entities.FacturierCritereEntity;
import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.entities.FavoriEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.FacturierCritereRepository;
import com.proxy.pay.repositories.FavoriRepository;
import com.proxy.pay.services.FavoriService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class FavoriServiceImpl implements FavoriService {

    @Autowired
    private FavoriRepository favoriRepository;
    @Autowired
    private FacturierCritereRepository facturierCritereRepository;
    @Autowired
    private CompteRepository compteRepository;
    // @Value("${entity.name.partenaire}")
    private  String entityName = "favori" ;
    @PersistenceContext
    private EntityManager entityManager;
    
    private FacturierCritereEntity resolveFacturierCritere(FacturierCritereEntity facturierCritere) throws MimException {
        if (facturierCritere != null && facturierCritere.getFacturierCritereId() != null) {
            Optional<FacturierCritereEntity> optionalFacturierCritere = facturierCritereRepository.findById(facturierCritere.getFacturierCritereId());
            return optionalFacturierCritere.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    private CompteEntity resolveCompte(CompteEntity compte) throws MimException {
        if (compte != null && compte.getCompteRib() != null) {
            Optional<CompteEntity> optionalCompte = compteRepository.findFirstByCompteRib2(compte.getCompteRib());
            return optionalCompte.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    @Transactional
    @Override
    public FavoriEntity create(FavoriEntity favori) throws Exception {
        if (favori == null) {
             throw new  MimException ("valeur facturier critère nulle");
        }
        if (!favoriRepository.findByFavoriNom(favori.getFavoriNom()).isEmpty())
            throw new Exception("Code " +favori.getFavoriNom()+" dupliqué ");

        CompteEntity compte = resolveCompte(favori.getCompte());
        FacturierCritereEntity facturierCritere = resolveFacturierCritere(favori.getFacturierCritere());
        FavoriEntity managedFavori;

        favori.setCompte(compte);
        favori.setFacturierCritere(facturierCritere);

        managedFavori = entityManager.merge(favori);
        return managedFavori;     
    }
        
     
    // @Override
    // public FavoriEntity create(FavoriEntity entity) throws Exception {
    //     if (!favoriRepository.findByFavoriNom(entity.getFavoriNom()).isEmpty())
    //         throw new Exception("Code " +entity.getFavoriNom()+" dupliqué ");//+ entityName);
      
    //     return favoriRepository.save(entity);
    // }
    
    @Override
    public FavoriEntity update(Long id, FavoriEntity entity) throws Exception {
        if (!favoriRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!favoriRepository.findById(id).get().getFavoriNom().equals(entity.getFavoriNom())) &&
        		!favoriRepository.findByFavoriNom(entity.getFavoriNom()).isEmpty() )
            throw new Exception("Code " +entity.getFavoriNom()+" dupliqué "); //+ entityName);
        
    
        entity.setFavoriId(id);
        return favoriRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!favoriRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            favoriRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        favoriRepository.deleteFavoriByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public FavoriEntity getOne(Long id) throws Exception {
        if (!favoriRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return favoriRepository.findById(id).get();
    }


    @Override
    public List<FavoriEntity> getAll() {

        List<FavoriEntity> listFavori = new ArrayList<FavoriEntity>();
        favoriRepository.findAll().forEach(listFavori::add);
        return listFavori;
    }
	
	@Override
	public Page<FavoriEntity> getAll(Pageable pageable) {
		Page<FavoriEntity> profPage = favoriRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Override
	public List<FavoriEntity> getByRibAndFacturier(String rib, String facturierCode)
    {		
        List<FavoriEntity> listFavori = new ArrayList<FavoriEntity>();
        favoriRepository.findByFacturierCritere_Facturier_FacturierAgregateurCodeAndCompte_CompteRib(facturierCode,rib).forEach(listFavori::add);

        
        //favoriRepository.findAll().forEach(listFavori::add);
        return listFavori;

    }






  
}