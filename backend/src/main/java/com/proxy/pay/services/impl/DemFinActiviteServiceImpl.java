package com.proxy.pay.services.impl;

import java.io.FileReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.proxy.pay.exception.MimException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DemFinActiviteEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DemFinActiviteRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemFinActiviteService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;

@Service
public class DemFinActiviteServiceImpl implements DemFinActiviteService {
    @Autowired
    private DemFinActiviteRepository demFinActiviteRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private PMRepository pmRepository;

    @Autowired
    private ModeOuvCompteRepository modeOuvCompteRepository;

    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;
    @Autowired
    private StatutDemandeRepository statutDemOuvCompteMandRepository;
    @Autowired
    private PPService ppService;
    @Autowired
    private PMService pmService;
    @Autowired
    private CompteService compteService;
    @Autowired
    private WalletService walletService;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    StatutDemandeRepository repo;

    @Autowired
    private DocInYRepository docInYRepository;


    @Autowired
    private CompteRepository compteRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "DemOuvCompteMand";
    private static final String DATE_FORMAt = "dd/MM/yyyy";

    private CSVReader csvReader;

    @Transactional
    @Override
    public DemFinActiviteEntity create(DemFinActiviteEntity entity) throws Exception {

        return demFinActiviteRepository.save(entity);
    }

    // Java code to illustrate reading a
    // all data at once
    public static List<String[]> readAllDataAtOnce(String file) {
        List<String[]> allData = null;
        try {

            CSVParser parser = new CSVParserBuilder().withSeparator(';').build();
            FileReader filereader = new FileReader(file);
            CSVReader csvReader = new CSVReaderBuilder(filereader)
                    .withSkipLines(1)
                    .withCSVParser(parser)
                    .build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return allData;
    }

    // @Override
    // public DemFinActiviteEntity update(Long id, DemFinActiviteEntity entity) throws
    // Exception {

    // if (!demFinActiviteRepository.findById(id).isPresent())
    // throw new Exception("Unable to find " + entityName + " with id " + id);

    // DemFinActiviteEntity dema = demFinActiviteRepository.findById(id).get();

    // entity.setDemFinActivite(dema.getDemFinActiviteId());
    // entity.setDemFinActiviteId(id);
    // return demFinActiviteRepository.save(entity);
    // }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demFinActiviteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        demFinActiviteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public DemFinActiviteEntity getOne(Long id) throws Exception {
        if (!demFinActiviteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demFinActiviteRepository.findById(id).get();
    }

    @Override
    public List<DemFinActiviteEntity> getAll() {

        List<DemFinActiviteEntity> listDemFinActivite = new ArrayList<DemFinActiviteEntity>();
        demFinActiviteRepository.findAll().forEach(listDemFinActivite::add);
        return listDemFinActivite;
    }

    @Override
    public Page<DemFinActiviteEntity> getAll(Pageable pageable) {
        Page<DemFinActiviteEntity> profPage = demFinActiviteRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Override
    public DemFinActiviteEntity update(Long id, DemFinActiviteEntity entity) throws Exception {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public DemFinActiviteEntity updateStatutDemOuvCompteMand(Long statutDemOuvCompteMandId, Long demOuvCompteMandId)
            throws Exception {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean isBlackListed(String codePiece, String numPiece) throws Exception {
        // TODO Auto-generated method stub
        return false;
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemFinActiviteEntity addFereignKDemFinActivite( 
    Long       statutDemOuvCompteMandId,
    Long       uniteGestionId, 
    String     typePersonne,
    Long       idFkPmPp, 
    Long       demFinActiviteId
    
    ) throws Exception {

        StatutDemandeEntity statutDemFinActivite = null;
        UniteGestionEntity uniteGestion = null;
        PPEntity personnep = null;        
        PMEntity personnem = null;

        DemFinActiviteEntity demFinActivite = null;

        try {
            if (typePersonne.equals("P"))
            {
                if (!ppRepository.findById(idFkPmPp).isPresent())
                    throw new Exception("Unable to find personne physique with id " + idFkPmPp);

            }
            if (typePersonne.equals("M"))
            {
                if (!pmRepository.findById(idFkPmPp).isPresent())
                    throw new Exception("Unable to find personne morale with id " + idFkPmPp);
            }
            
            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
                throw new Exception("Unable to find  uniteGestion with id " + uniteGestionId);

            if (!statutDemOuvCompteMandRepository.findById(statutDemOuvCompteMandId).isPresent())
                throw new Exception("Unable to find statutDemOuvCompteMand with id " + statutDemOuvCompteMandId);
   
            else{

               DemFinActiviteEntity dem=  null; //demFinActiviteRepository.findFirstByCompte_CompteRib(compte.getCompteRib());
               if (dem!=null){
                demFinActivite = demFinActiviteRepository.getById(demFinActiviteId);
                demFinActiviteRepository.delete(demFinActivite);
                throw new Exception("Une demande existe" );
               }
            }
                              
            if (typePersonne.equals("P")){
                personnep = ppRepository.getById(idFkPmPp);
            }
            if (typePersonne.equals("M")){
                personnem = pmRepository.getById(idFkPmPp);
            }
            uniteGestion = uniteGestionRepository.getById(uniteGestionId);
            statutDemFinActivite = statutDemOuvCompteMandRepository.getById(statutDemOuvCompteMandId);
            demFinActivite = demFinActiviteRepository.getById(demFinActiviteId);

            if (typePersonne.equals("M"))
                demFinActivite.setPersonnem(personnem);
            if (typePersonne.equals("P"))
                demFinActivite.setPersonnep(personnep);

            demFinActivite.setUniteGestion(uniteGestion);
            demFinActivite.setStatutDemande(statutDemFinActivite);

        } catch (SQLException sqlException) {
            // System.out.println(sqlException.getMessage());
        }

        return demFinActivite;

    }



public DemFinActiviteEntity findFirstByPpPm(String  typePersonne ,  String codePiece,  String numPiece )  
 {


    PPEntity personnep = null;        
    PMEntity personnem = null;
    DemFinActiviteEntity demFinActivity = null;

    if (typePersonne.equals("P")){
        personnep = ppRepository.findByPpNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(numPiece,codePiece);
        demFinActivity = demFinActiviteRepository.findFirstByPersonnep(personnep);
    }
    else
    if (typePersonne.equals("M")){
        personnem = pmRepository.findByPmNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(numPiece, codePiece);
        demFinActivity = demFinActiviteRepository.findFirstByPersonnem(personnem);
    }




    return demFinActivity;

 }
}