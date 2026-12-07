package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.proxy.pay.exception.MimException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CategorieAgentPaiRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.AgentService;
import com.proxy.pay.services.CompteService;

@Service
public class AgentServiceImpl implements AgentService {
   
    @Autowired
    private AgentRepository agentRepository;
    @Autowired
    private PMRepository personnemRepository;
    
    @Autowired
    private CategorieAgentPaiRepository categorieAgentPaiRepository;
    @Autowired
    private PPRepository personnepRepository;

    @Autowired
    private StatutWalletRepository statutWalletRepo;

    @Autowired
    private WalletRepository walletRepo;

    @Autowired
    private DocInYRepository docInYRepo;

    @Autowired
    CompteService compteService;

    @Autowired
    CompteRepository compteRepo;

    @Autowired
    StatutCompteRepository statutCompteRepo;
    // @Value("${entity.name.partenaire}")
     private  String entityName = "agent" ;
    
    @Override
    public AgentEntity create(AgentEntity entity) throws Exception {
        // if (!AgentRepository.findBy(entity.getCode(), entity.getTypePartenaire()).isEmpty())
        //     throw new Exception("The Code " +entity.getCode()+" is already used for "+ entityName);
        // if (entity.getAgentPaiDateDebRelation().isAfter(entity.getAgentPaiDateFinRelation())){
        //     System.out.println("Date de début de relation doit être inférieure à la date de fin de relation");

        //     throw new Exception("Date de début de relation doit être inférieure à la date de fin de relation");
        // }
        
        // PPEntity pp =   entity.getPersonnep();
        // PMEntity pm =   entity.getPersonnem();
        // AgentEntity ag =null;

        // if (pp!=null)
        //     ag=agentRepository.findFirstByPersonnep(pp);
        // else if (pm !=null)
        //     ag=agentRepository.findFirstByPersonnem(pm);

        // if (ag != null && pp!=null )
        //     throw new AlreadyExistsException ("Agent Dupliqué pour noPiece",pp.getPpNoPieceIdentite());

        // if (ag != null && pm!=null )
        //     throw new AlreadyExistsException ("Agent Dupliqué pour noPiece",pm.getPmNoPieceIdentite());


        return agentRepository.save(entity);
    }
    
    @Autowired
    RoleRepository roleRepository;

    
    @Override
    public AgentEntity update(Long id, AgentEntity ag) throws Exception {
        if (!agentRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);




        if (ag!= null && ag.getAgentPaiDateFinRelation() != null) {
            
            //ag.getRoles().forEach(r->r.setRoleBoolStatut(false));
            List <RoleEntity > operateurs=roleRepository.findByAgentPai(ag);
            if (operateurs!=null)
                    operateurs.forEach(r->r.setRoleBoolStatut(false));

            DocInYEntity docInY=null;
            if (ag.getPersonnep() != null)
                docInY=docInYRepo.findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(ag.getPersonnep(), "FERME");
            else if (ag.getPersonnem() != null)
               docInY=  docInYRepo.findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(ag.getPersonnem(), "FERME");

            
            // System.out.println(cpte.getPersonneP().getPpNom());
            if (docInY != null) {
                CompteEntity cpte=docInY.getComptey();
                WalletEntity wallet = walletRepo.findFirstByCompte(cpte);

               // WalletEntity wallet = cpte.getWallet();
                StatutCompteEntity statuCompteFerme = statutCompteRepo.findFirstByStatutCompteCode("SUSP");
                List<StatutWalletEntity> statuWalletFerme = statutWalletRepo.findByStatutWalletCode("SUSP");

                cpte.setCompteCloDate(LocalDate.now());
                cpte.setCompteCloMotif("Fin de Relation");
                cpte.setStatutCompte(statuCompteFerme);

                compteRepo.save(cpte);

                wallet.setStatutWallet(statuWalletFerme.get(0));
                walletRepo.save(wallet);
            }

        }





        ag.setAgentPaiId(id);
        return agentRepository.save(ag);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!agentRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            agentRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public AgentEntity getOne(Long id) throws Exception {
        if (!agentRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return agentRepository.findById(id).get();
    }


    
    @Override
    public List<AgentEntity> getAll() {

        List<AgentEntity> listAgent = new ArrayList<AgentEntity>();
        agentRepository.findAll().forEach(listAgent::add);
        return listAgent;
    }

	// @Override
	// public List<AgentEntity> findByNomAgent(String nom) {
	// 	return AgentRepository.findByNom(nom);
	// }
	
	@Override
	public Page<AgentEntity> getAll(Pageable pageable) {
		Page<AgentEntity> personneAgentage = agentRepository.findAll(pageable);
		return new PageImpl<>(personneAgentage.getContent(), pageable, personneAgentage.getTotalElements());

    }


 



    @Transactional( rollbackFor  = SQLException.class)
    @Override
    public AgentEntity addFereignKAgent(    Long personneId,
                                             Long categorieId,
                                            String typeP,
                                            Long agentId
                                            )  throws Exception {

     
        PPEntity personnep=null ;
        PMEntity personnem=null ;
        AgentEntity agent = null ;
        CategorieAgentPaiEntity categorie =null;
           
        try{
            if (!agentRepository.findById(agentId).isPresent())
              throw new Exception("Unable to find  agentId with id " + agentId);

              
              if (!categorieAgentPaiRepository.findById(categorieId).isPresent())
              throw new Exception("Unable to find  agentId with id " + categorieId);
          
              if (typeP.equals("P"))
              {
                  if (!personnepRepository.findById(personneId).isPresent())
                  throw new Exception("Unable to find personne physique with id " + personneId);
      
  
                    }
                    if (typeP.equals("M"))
                    {
                     if (!personnemRepository.findById(personneId).isPresent())
                     throw new Exception("Unable to find personne morale  with id " + personneId);
                    }
  
          
  
        AgentEntity ag =null;
           if (typeP.equals("P"))
           {
            
            personnep = personnepRepository.getById(personneId);
            ag= agentRepository.findFirstByPersonnep(personnep);
            if (ag != null )
           throw new AlreadyExistsException ("Agent Dupliqué pour noPiece",personnep.getPpNoPieceIdentite());

            
           }
           
           if (typeP.equals("M"))
           {
            personnem = personnemRepository.getById(personneId);
            ag= agentRepository.findFirstByPersonnem(personnem);
            if (ag != null  )
            throw new AlreadyExistsException ("Agent Dupliqué pour noPiece",personnem.getPmNoPieceIdentite());
 

           }                                   
           agent = agentRepository.getById(agentId);              
           categorie = categorieAgentPaiRepository.getById(categorieId);
          agent.setCategorieAgentPai(categorie);          

          if (typeP.equals("M"))
          agent.setPersonnem(personnem);
          if (typeP.equals("P"))
          agent.setPersonnep(personnep);
  
          //DocInY1Repository.save(DocInY);
      }
      catch(SQLException sqlException){
     System.out.println(sqlException.getMessage());
      }
  
          return agent;
  
    }
    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        agentRepository.deleteAgentByIds(Arrays.asList(ids));
        return true;


    }

}
