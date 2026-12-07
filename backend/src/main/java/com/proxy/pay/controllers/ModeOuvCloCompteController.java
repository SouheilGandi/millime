package com.proxy.pay.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCloCompteEntity;

import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;
import com.proxy.pay.models.ModeOuvCloCompteModel;
import com.proxy.pay.models.NiveauCompteModel;
import com.proxy.pay.models.NiveauCptIndicCptModel;
import com.proxy.pay.repositories.NiveauCompteIndicCompteRepository;
import com.proxy.pay.services.ModeOuvCloCompteService;


 
@RestController
@CrossOrigin

@RequestMapping(value = "/modeOuvCloCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class ModeOuvCloCompteController extends BaseController<ModeOuvCloCompteEntity, ModeOuvCloCompteModel, Long>{
    @Autowired
    private ModeOuvCloCompteService modOuvCloCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ModeOuvCloCompteEntity>> getOne(@PathVariable String name) {
        List<ModeOuvCloCompteEntity> modOuvCloComptes =  modOuvCloCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(modOuvCloComptes);
    }


    @GetMapping("/modeouv/{modeOuvCode}")
    public ResponseEntity<List<NiveauCompteEntity>> getNiveauxPossibles(@PathVariable String modeOuvCode) {
        try{
        List<NiveauCompteEntity> niveauxPossibles = modOuvCloCompteService.getNiveauxPossibles(modeOuvCode);
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
            return ResponseEntity.status(HttpStatus.OK).body(niveauxPossibles);
        }catch (Exception e) { 
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(EMPTY_ARRAY);
        }
    }
    @Autowired
    NiveauCompteIndicCompteRepository  niveauCompteIndicCompteRepository ;
    
    @GetMapping("/niveau/{modeOuvCode}")
    public ResponseEntity<List<NiveauCompteModel>> getNiveauxfromIndicateurs(@PathVariable String modeOuvCode) {
        try{
        List<NiveauCompteEntity> niveauxPossibles = modOuvCloCompteService.getNiveauxPossibles(modeOuvCode);
        List<NiveauCompteModel> result=new ArrayList<>();
        for (int i=0; i<niveauxPossibles.size();i++){

            NiveauCompteIndicCompteEntity nivIndicCompteSolde=
            niveauCompteIndicCompteRepository.findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(niveauxPossibles.get(i), Constantes.MILLIMES_INDICATEUR_SOLDE_CODE);
            
            NiveauCompteIndicCompteEntity nivIndicComptePlafondTransactions=
            niveauCompteIndicCompteRepository.findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(niveauxPossibles.get(i), Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE);

            result.add(
            NiveauCompteModel.builder().niveauCompteCode(niveauxPossibles.get(i).getNiveauCompteCode())
                                       .niveauCompteDsg(niveauxPossibles.get(i).getNiveauCompteDsg())
                                       .build()
            );
            

        }
  
            return ResponseEntity.status(HttpStatus.OK).body(result);
        }catch (Exception e) { 
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(EMPTY_ARRAY2);
        }

    }
   
   
    @GetMapping("/niveauCompteIndicCompte/{modeOuvCode}")
    public ResponseEntity<List<NiveauCptIndicCptModel>> getNiveauCompteIndicCompte(@PathVariable String modeOuvCode) {
        try{
        List<NiveauCompteEntity> niveauxPossibles = modOuvCloCompteService.getNiveauxPossibles(modeOuvCode);
        List<NiveauCptIndicCptModel> result=new ArrayList<>();
        for (int i=0; i<niveauxPossibles.size();i++){

            niveauCompteIndicCompteRepository.findByNiveauCompte(niveauxPossibles.get(i)).stream()
        .filter(nivCptIndicCpt-> nivCptIndicCpt.getIndicCompte().getIndicCompteBoolRegulateur().equals('O'))
                            .limit(2)
                            .map(nivIndEntity->NiveauCptIndicCptModel.buildFromEntity(nivIndEntity) )
                            .collect(Collectors.toList()).forEach(result::add);            
        }
  
            return ResponseEntity.status(HttpStatus.OK).body(result);
        }catch (Exception e) { 
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(EMPTY_ARRAY3);
        }

    }
   
   
   
   
   
   
   
   
   
   
   
    private static final List<NiveauCompteEntity> EMPTY_ARRAY=null;
    private static final List<NiveauCompteModel> EMPTY_ARRAY2=null;
    private static final List<NiveauCptIndicCptModel> EMPTY_ARRAY3=null;

    
    @PutMapping("/{niveauCompteId}/{modeOuvCompteId}/{modeCloCompteId}/modeouvclo/{modeOuvCloId}")
    public ResponseEntity<Object> addForeignKMOCC(    
                                                    @PathVariable Long niveauCompteId,
                                                    @PathVariable Long modeOuvCompteId,
                                                    @PathVariable Long modeCloCompteId,
                                                    @PathVariable Long modeOuvCloId         
                                                ) throws Exception
    {
        ModeOuvCloCompteEntity entity;
       // try {
            entity = modOuvCloCompteService.addForeignKModeOCC(niveauCompteId,modeOuvCompteId,modeCloCompteId,modeOuvCloId);
        // } catch (Exception e) {
            
        //     return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
      
// modesCloture
// modesOuverture
// niveauCompteDsg
// niveauCompteId
// niveauComptePlafondSolde
// niveauComptePlafondSortie
    
    @PostMapping("/niveau")
    public ResponseEntity<Object> create2(  
                                            //@RequestAttribute String niveauCompteCode,
                                            // @RequestBody String niveauCompteDsg,
                                            // @RequestBody Long niveauComptePlafondSolde,
                                          //  @RequestParam Long niveauComptePlafondSortie

      //                                      @RequestBody String[] modesOuverture
                                        //@RequestParam Map<String,String> niveauCompteCode,
                                        //@ModelAttribute String niveauCompteCode
                                       @RequestBody dtoNiveau o
                                          //@RequestBody Object o2
                                            // @RequestBody NiveauCompteEntity niv,
                                            // @RequestBody ModeOuvCompteEntity[] ModesOuvs,
                                            // @RequestBody ModeCloCompteEntity[] modesClos
                                          
    
    ) throws Exception{
      
    	Object lentity=null;
		try {
			//lentity = baseService.create(entity);
		} catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
		}
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }
    
    
}

class dtoNiveau{


    List<ModeCloCompteEntity> modesCloture;
    
    List<String>modesOuverture;
    
    String niveauCompteCode;
    String niveauCompteDsg;
    String niveauComptePlafondSolde;
    String niveauComptePlafondSortie;

}