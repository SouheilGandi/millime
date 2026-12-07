package com.proxy.pay.services.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import com.proxy.pay.entities.*;
import com.proxy.pay.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.services.ReclamService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ReclamServiceImpl implements ReclamService {

    @Autowired
    private ReclamRepository reclamRepository;
    @Autowired
    private TypeReclamRepository typeReclamRepository;

    @Autowired
    private UniteGestionRepository ugRepository;
    @Autowired
    private AgentRepository agRepository;
    @Autowired
    private TransactionRepository trRepository;
    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private StatutReclamRepository statutReclamRepository;

    // @Value("${entity.name.partenaire}")
     private  String entityName = "reclam" ;

     @PersistenceContext
     private EntityManager entityManager;


     @Transactional
     @Override
     public ReclamEntity patch(Long id,Map<String, Object> updates) throws Exception {
       
        LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
     
 
//  final String repondant ;
//  String reponse ;
        ReclamEntity rec = reclamRepository.findById(id)
        .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        rec.setReclamReponseDate(localDateTimeNow);
        updates.forEach((key, value) -> {
            switch (key) {
                case "reclamRepondant":
                rec.setReclamRepondant(value.toString());
                    break;
                 case "reclamReponseTexte":
                 rec.setReclamReponseTexte(value.toString());

                    break;
                // Add more cases for other fields if needed
                default:
                    // Ignore unknown fields or throw an exception
                    break;
            }
        });          
        //rec.setReclamRepondant(repondant);
         StatutReclamEntity statutTraitee = statutReclamRepository.findByStatutReclamCode("TRAITEE")
                 .orElseThrow(() -> new MimException("CRUD", "Statut TRAITEE not found in database"));
         rec.setStatutReclam(statutTraitee);
       
        return reclamRepository.save(rec);
       

     }

    @Transactional
    @Override
    public ReclamEntity create(ReclamEntity reclam) throws Exception {


        if (reclam == null) {
            throw new  MimException ("Reclam cannot be null");
        }
    
        TypeReclamEntity typeReclam=null ;  
        UniteGestionEntity ug =null ;  
        AgentEntity ag =null ;  
        TransactionEntity tr =null ; 
        ReclamEntity managedReclam=null ;  
        WalletEntity wallet  =null ;
        StatutReclamEntity statutReclam = null;
        Long idTypeReclam;
      
       if (reclam.getTypeReclam() != null && reclam.getTypeReclam().getTypeReclamId() != null) {
           idTypeReclam= reclam.getTypeReclam().getTypeReclamId();
           typeReclam = typeReclamRepository.findById(idTypeReclam)
                                    .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
           reclam.setTypeReclam(null);

       }
        if (reclam.getUniteGestion() != null && reclam.getUniteGestion().getUniteGestionId() != null) {
             ug = ugRepository.findById(reclam.getUniteGestion().getUniteGestionId())
                                    .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));     
             reclam.setUniteGestion(null);
         }
         if (reclam.getAgentPai() != null && reclam.getAgentPai().getAgentPaiId() != null) {
             ag = agRepository.findById(reclam.getAgentPai().getAgentPaiId())
                                    .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));     
             reclam.setAgentPai(null);
         }
         if (reclam.getTrans() != null && reclam.getTrans().getTransId() != null) {
             tr = trRepository.findById(reclam.getTrans().getTransId())
                                    .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));     
             reclam.setTrans(null);
         }

         if (reclam.getWallet() != null && reclam.getWallet().getWalletId() != null) {
             wallet = walletRepository.findById(reclam.getWallet().getWalletId())
                                    .orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));     
             reclam.setWallet(null);
         }
        if (reclam.getStatutReclam() != null && reclam.getStatutReclam().getStatutReclamId() != null) {
            statutReclam = statutReclamRepository.findById(reclam.getStatutReclam().getStatutReclamId())
                    .orElse(null);
        }
        if (statutReclam == null) {
            // Default status "EN_COURS"
            statutReclam = statutReclamRepository.findByStatutReclamCode("ENCOURS")
                    .orElseThrow(() -> new MimException("CRUD", "Statut ENCOURS not found in database"));
        }
        reclam.setStatutReclam(statutReclam);

        // --- Duplicate check: existing reclamation with same transRef and status "EN_COURS" ---
        String transRef = reclam.getTransRef();
        if (transRef != null && !transRef.trim().isEmpty()) {
            boolean alreadyExists = reclamRepository.existsByTransRefAndStatutReclamStatutReclamCode(transRef, "ENCOURS");
            if (alreadyExists) {
                throw new MimException("BUSINESS", 100,transRef);
            }
        }
        String reclamNo =RefCalculator.generateReclamRef();
        log.info(reclamNo);
        reclam.setReclamNo(reclamNo);



        LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
        reclam.setReclamEmisDate(localDateTimeNow);

         if (!entityManager.contains(reclam)) {
            managedReclam = entityManager.merge(reclam);
        }else managedReclam=reclam;
    

         managedReclam.setTypeReclam(typeReclam);
         managedReclam.setUniteGestion(ug);
         managedReclam.setAgentPai(ag);
         managedReclam.setTrans(tr);
         managedReclam.setWallet(wallet);
         managedReclam.setStatutReclam(statutReclam);

         

        return managedReclam;
    }

    

    
    @Override
    public ReclamEntity update(Long id, ReclamEntity entity) throws Exception {
        if (!reclamRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
            entity.setReclamReponseDate(localDateTimeNow);
    
        entity.setReclamId(id);
        return reclamRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
         try {
        if (!reclamRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            reclamRepository.deleteById(id);
        return true;
         } catch (DataIntegrityViolationException e) {
             // Catch constraint violation and throw MimException with CRUD 3
             throw new MimException("CRUD", 3);
         }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        reclamRepository.deleteReclamByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ReclamEntity getOne(Long id) throws Exception {
        if (!reclamRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return reclamRepository.findById(id).get();
    }


    @Override
    public List<ReclamEntity> getAll() {

        List<ReclamEntity> listReclam = new ArrayList<ReclamEntity>();
        reclamRepository.findAll().forEach(listReclam::add);
        return listReclam;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<ReclamEntity> getAll(Pageable pageable) {
		Page<ReclamEntity> profPage = reclamRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}


    public List<ReclamEntity> getReclamsByTel(String tel) throws Exception {

        List<ReclamEntity> reclams = reclamRepository.findByWallet_WalletNoTelGestion(tel);
		return reclams;
    }


  
}