package com.proxy.pay.services.impl;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.DemNewAdrTituEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.DemNewAdrTituRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.DemNewAdrTituService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemNewAdrTituServiceImpl implements DemNewAdrTituService {

    @Autowired
    private DemNewAdrTituRepository demNewAdrTituRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private PMRepository pmRepository;


    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    // @Autowired
    // private NiveauCompteRepository niveauCompteRepository;

    @Autowired
    private StatutDemandeRepository statutDemRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "demNewAdrTitu";

    @Override
    public DemNewAdrTituEntity create(DemNewAdrTituEntity entity) throws Exception {

        return demNewAdrTituRepository.save(entity);
    }

    @Override
    public DemNewAdrTituEntity update(Long id, DemNewAdrTituEntity entity) throws Exception {

        entity.setDemNewAdrTituId(id);
        return demNewAdrTituRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demNewAdrTituRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        demNewAdrTituRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        demNewAdrTituRepository.deleteDemNewAdrTituByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public DemNewAdrTituEntity getOne(Long id) throws Exception {
        if (!demNewAdrTituRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demNewAdrTituRepository.findById(id).get();
    }

    @Override
    public List<DemNewAdrTituEntity> getAll() {

        List<DemNewAdrTituEntity> listDemNewAdrTitu = new ArrayList<DemNewAdrTituEntity>();
        demNewAdrTituRepository.findAll().forEach(listDemNewAdrTitu::add);
        return listDemNewAdrTitu;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<DemNewAdrTituEntity> getAll(Pageable pageable) {
        Page<DemNewAdrTituEntity> profPage = demNewAdrTituRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemNewAdrTituEntity addFereignKDemOuvCompteMand(
         Long      niveau,
         String    typePersonne,
         Long      tituId, 
         Long      mandId, 

         Long      statutDemId, 
         Long      uniteGestionId,
         List<DemOuvCompteMandDocEntity> docs,
         Long      demId

    ) throws Exception {

        UniteGestionEntity uniteGestion = null;
        PPEntity personnep = null;
        PMEntity personnem = null;
        PPEntity personnepMand = null;

        StatutDemandeEntity statutDem= null;

        DemNewAdrTituEntity demNewAdrTitu = null;

        try {

            //throw new SQLException();
            if (typePersonne.equals("P")) {
                if (!ppRepository.findById(tituId).isPresent())
                    throw new Exception("Unable to find personne physique with id " +
                    tituId);

            }
            if (typePersonne.equals("M")) {
                if (!pmRepository.findById(tituId).isPresent())
                    throw new Exception("Unable to find personne morale with id " + tituId);
            }

            if (!ppRepository.findById(mandId).isPresent())
            throw new Exception("Unable to find personne Ph Mand with id " + mandId);


            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
            throw new Exception("Unable to find uniteGestion with id " + uniteGestionId);


            // if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
            // throw new Exception("Unable to find niveauCompte with id " + niveauCompteId);

            if
            (!statutDemRepository.findById(statutDemId).isPresent())
            throw new Exception("Unable to find statutDem with id " +
            statutDemId);

            if (typePersonne.equals("P"))
                personnep = ppRepository.getById(tituId);
            if (typePersonne.equals("M"))
                personnem = pmRepository.getById(tituId);

            personnepMand=ppRepository.getById(mandId);

            uniteGestion = uniteGestionRepository.getById(uniteGestionId);
           
            statutDem = statutDemRepository.getById(statutDemId);
            demNewAdrTitu = demNewAdrTituRepository.getById(demId);


            if (typePersonne.equals("M"))
                demNewAdrTitu.setPersonnemTitu(personnem);
            if (typePersonne.equals("P"))
                demNewAdrTitu.setPersonnepTitu(personnep);

            demNewAdrTitu.setPersonnepMand(personnepMand);


            demNewAdrTitu.setUniteGestion(uniteGestion);
            demNewAdrTitu.setStatutDemande(statutDem);

   
            String pieceIdentiteCode = typePersonne.equals("P") && personnep !=null
            ? personnep.getPieceIdentite().getPieceIdentiteCode()
            : personnem.getPieceIdentite().getPieceIdentiteCode();

            String pieceIdentiteNo = typePersonne.equals("P")
            ? personnep.getPpNoPieceIdentite()
            : personnem.getPmNoPieceIdentite();

        if (docs != null && docs.size()>0)  {
            for (int j = 0; j < docs.size(); j++) {
     
                docs.get(j).setDemNewAdrTitu(demNewAdrTitu);

                Path f = Path.of("wdocuments", pieceIdentiteCode, pieceIdentiteNo,docs.get(j).getDocInx().getDocInCode());

                if (Files.exists(f, LinkOption.NOFOLLOW_LINKS))
                    Files.write(f, docs.get(j).getDocInImageScan()  );
                else {
                    Files.createDirectories(f.getParent());
                    Files.createFile(f);
                    Files.write(f, docs.get(j).getDocInImageScan() );
                }
                docs.get(j).setDocInImageScanPath(f.toString());

                if (typePersonne.equals("P")){

                    docs.get(j).setDocInTituPpPieceIdentiteCode(pieceIdentiteCode);
                    docs.get(j).setDocInTituPpPieceIdentiteNo(pieceIdentiteNo);

                }
                else{

                    docs.get(j).setDocInTituPmPieceIdentiteCode(pieceIdentiteCode);
                    docs.get(j).setDocInTituPmPieceIdentiteNo(pieceIdentiteNo);

                }
 
                
                   

                
            }
            
        } else {
            System.out.println("Empty fileNames !!! ");
            StatutDemandeEntity statut;
               
            if (niveau ==1)
                {

                    if (typePersonne.equals("M"))
                   personnem.setPmAdresse(demNewAdrTitu.getDemNewAdrTituNewAdr());
                    if (typePersonne.equals("P"))
                    personnep.setPpAdresse(demNewAdrTitu.getDemNewAdrTituNewAdr());
                    
                    statut = statutDemRepository.findFirstByStatutDemandeCode(Constantes.MILLIMES_DEMANDE_DEPOSEE);
                    
        
                    demNewAdrTitu.setStatutDemande(statut);
                }
        }
        demNewAdrTitu.setDemNewAdrTituDocs(docs);

        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return demNewAdrTitu;

    }

}