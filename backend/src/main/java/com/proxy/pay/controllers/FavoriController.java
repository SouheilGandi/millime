package com.proxy.pay.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.FavoriEntity;
import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.FavoriModel;
import com.proxy.pay.repositories.FavoriRepository;
import com.proxy.pay.services.FavoriService;

import lombok.extern.slf4j.Slf4j;

 
@RestController
@CrossOrigin
@RequestMapping(value = "/favori", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class FavoriController extends BaseController<FavoriEntity, FavoriModel, Long>{
    @Autowired
    private FavoriService favoriService;

    @Autowired
    private FavoriRepository favoriRepository;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<FavoriEntity>> getOne(@PathVariable String name) {
        List<FavoriEntity> favoris =  favoriService.getAll();
        // FavoriModel=new ArrayList<FavoriEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(favoris);
    }

    @PostMapping("/create")
    public ResponseEntity<List<FavoriEntity>> createAndGetAll(@RequestBody FavoriEntity fav) throws Exception{
		try {
			fav = favoriService.create(fav);        
        }  catch (AlreadyExistsException e) {    
            log.info("Erreur d'insetion: doublons");     
            throw new MimException("BUSINESS", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE);
		} 
            catch (Exception e) {

          log.info("Erreur d'insetion");

          throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR);

		}
        //return ResponseEntity.status(HttpStatus.CREATED).body(favoriService.getAll());
        return ResponseEntity.status(HttpStatus.OK).body(favoriService.getByRibAndFacturier(
            fav.getCompte().getCompteRib(),// rib,
            fav.getFacturierCritere().getFacturier().getFacturierAgregateurCode()// facturier
            ));
    } 


    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable Long id) {
        try {
            FavoriEntity favori =favoriRepository.findById(id).orElseThrow(() ->{
                log.info("Favori non trouvé");
                return new MimException("BUSINESS", ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE);
            });
            favoriService.delete(id);

            return ResponseEntity.status(HttpStatus.OK).body(favoriService.getByRibAndFacturier(
                favori.getCompte().getCompteRib(),// rib,
                favori.getFacturierCritere().getFacturier().getFacturierAgregateurCode()// facturier
                ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
       
    }

    @GetMapping("/byrib")
    public ResponseEntity<List<FavoriEntity>> findAll(@RequestParam String rib,@RequestParam String facturier) {
  
          return ResponseEntity.status(HttpStatus.OK).body(favoriService.getByRibAndFacturier(rib,facturier));
    }

    
    
}