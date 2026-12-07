package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DemCloCompteEntity;
import com.proxy.pay.entities.DemNewMandEntity;
import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.entities.MotifCloCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DemCloCompteRepository;
import com.proxy.pay.repositories.ModeCloCompteRepository;
import com.proxy.pay.repositories.ModeOuvCloCompteRepository;
import com.proxy.pay.repositories.MotifCloCompteRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemCloCompteService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DemCloCompteServiceImpl implements DemCloCompteService {

    @Autowired
    private DemCloCompteRepository demCloCompteRepository;
    @Autowired 
    private UniteGestionRepository uniteGestionRepository;
    @Autowired
    private CompteRepository compteRepository;
    @Autowired
    private ModeCloCompteRepository modeCloCompteRepository;
    @Autowired
    private ModeOuvCloCompteRepository modeOuvCloCompteRepository;

    @Autowired
    private MotifCloCompteRepository motifCloCompteRepository;
    @Autowired
    private StatutDemandeRepository statutDemandeRepository;

    @Autowired
    private StatutCompteRepository statutCompteRepository;
    @Autowired
    private StatutWalletRepository statutWalletRepository;

    @Autowired
    private CompteService compteService;

    // @Value("${entity.name.partenaire}")
     private  String entityName = "demCloCompte" ;

    @Override
    public DemCloCompteEntity create(DemCloCompteEntity entity) throws Exception {
        // if (!demCloCompteRepository.findByDemCloCompteCode(entity.getDemCloCompteCode()).isEmpty())
        //     throw new Exception("Code " +entity.getDemCloCompteCode()+" dupliqué ");//+ entityName);
      
        return demCloCompteRepository.save(entity);
    }
    
    @Override
    public DemCloCompteEntity update(Long id, DemCloCompteEntity entity) throws Exception {
        if (!demCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!demCloCompteRepository.findById(id).get().getDemCloCompteCode().equals(entity.getDemCloCompteCode())) &&
        // 		!demCloCompteRepository.findByDemCloCompteCode(entity.getDemCloCompteCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getDemCloCompteCode()+" dupliqué "); //+ entityName);
        
    
        entity.setDemCloCompteId(id);
        return demCloCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            demCloCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        demCloCompteRepository.deleteDemCloCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public DemCloCompteEntity getOne(Long id) throws Exception {
        if (!demCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demCloCompteRepository.findById(id).get();
    }


    @Override
    public List<DemCloCompteEntity> getAll() {

        List<DemCloCompteEntity> listDemCloCompte = new ArrayList<DemCloCompteEntity>();
        demCloCompteRepository.findAll().forEach(listDemCloCompte::add);
        return listDemCloCompte;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<DemCloCompteEntity> getAll(Pageable pageable) {
		Page<DemCloCompteEntity> profPage = demCloCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}


    private DemCloCompteEntity resolveDemCloCompteById(Long id) throws MimException {
        if (id != null) {
            Optional<DemCloCompteEntity> optionalDemNewMand = demCloCompteRepository.findById(id);
            return optionalDemNewMand.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemCloCompteEntity addForeignKDemCloCompte(Long statusDemandeId,
                                                     Long uniteGestionId,
                                                     Long compteId,
                                                     Long motifCloCompteId,
                                                     Long modeCloCompteId,
                                                     Long demCloCompteId)
                                                throws Exception {

        UniteGestionEntity uniteGestion = null;
      
        StatutDemandeEntity statutDem= null;
        ModeCloCompteEntity modeCloCompte= null;
        CompteEntity compte= null;
        MotifCloCompteEntity motifCloCompte= null;
        ModeOuvCloCompteEntity modeOuvCloCompte= null;

        DemCloCompteEntity demCloCompte = null;

        try {
            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
            throw new Exception("Unable to find uniteGestion with id " + uniteGestionId);

            if (!compteRepository.findById(compteId).isPresent()){
                throw new Exception("Unable to find compte with id " + compteId);
            }else{
                       
                compte = compteRepository.getById(compteId);
                if ( compte !=null ){
                    demCloCompte= demCloCompteRepository.findFirstByComptey_CompteRib( compte.getCompteRib() );
                    if (demCloCompte != null){
                        demCloCompteRepository.deleteById(demCloCompteId);
                        log.info("Une demande est déja déposée pour le RIB " + compte.getCompteRib());

                        throw new Exception("Une demande est déja déposée pour le RIB  " + compte.getCompteRib());
                    }
                }

            }
            if (!motifCloCompteRepository.findById(motifCloCompteId).isPresent())
            throw new Exception("Unable to find motifCloCompte with id " + motifCloCompteId);


            if (!modeCloCompteRepository.findById(modeCloCompteId).isPresent())
            throw new Exception("Unable to find modeCloCompte with id " + modeCloCompteId);

            if
            (!statutDemandeRepository.findById(statusDemandeId).isPresent())
            throw new Exception("Unable to find statusDemande with id " +
            statusDemandeId);

            uniteGestion = uniteGestionRepository.getById(uniteGestionId);
            statutDem = statutDemandeRepository.getById(statusDemandeId);
            modeCloCompte = modeCloCompteRepository.getById(modeCloCompteId);
            
            motifCloCompte = motifCloCompteRepository.getById(motifCloCompteId);
            demCloCompte = demCloCompteRepository.getById(demCloCompteId);

            demCloCompte.setUniteGestion(uniteGestion);
            demCloCompte.setStatutDemande(statutDem);
            demCloCompte.setModeCloCompte(modeCloCompte);
            demCloCompte.setComptey(compte);
            demCloCompte.setMotifCloCompte(motifCloCompte);

        } catch (SQLException sqlException) {
            log.info(sqlException.getMessage());
        }

        return demCloCompte;
  
}

    @Override
    public DemCloCompteEntity validate(Long id) throws MimException{

        StatutDemandeEntity statut=null; 
        DemCloCompteEntity dem = resolveDemCloCompteById(id);
 
        compteService.cloturerCompte(dem.getComptey().getCompteRib(), dem.getModeCloCompte().getModeCloCompteId());

        statut = statutDemandeRepository.findFirstByStatutDemandeCode(Constantes.MILLIMES_DEMANDE_DEPOSEE);      
        dem.setStatutDemande(statut);
        return demCloCompteRepository.save(dem);
    }
}