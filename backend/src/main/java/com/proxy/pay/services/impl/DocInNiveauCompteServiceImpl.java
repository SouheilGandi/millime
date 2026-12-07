package com.proxy.pay.services.impl;


import java.util.*;
import java.util.List;

import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.entities.DocInNiveauCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.TypeOpEntity;

import java.sql.SQLException;

import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.DocInNiveauCompteRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.services.DocInNiveauCompteService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class  DocInNiveauCompteServiceImpl implements DocInNiveauCompteService {

    @Autowired
    private DocInNiveauCompteRepository docInNiveauCompteRepository;

    @Autowired
    private OperationRepository typeOpRepository;

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;


    @Autowired
    private DocInRepository docInRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "docInNiveauCompte" ;
     

    @Override
    public DocInNiveauCompteEntity create(DocInNiveauCompteEntity entity) throws Exception {
    
      
        return docInNiveauCompteRepository.save(entity);
    }
    
    @Override
    public DocInNiveauCompteEntity update(Long id, DocInNiveauCompteEntity entity) throws Exception {
        // if (!docInNiveauCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!docInNiveauCompteRepository.findById(id).get().getDocInNiveauCompteCode().equals(entity.getDocInNiveauCompteCode())) &&
        // 		!docInNiveauCompteRepository.findByDocInNiveauCompteCode(entity.getDocInNiveauCompteCode()).isEmpty() )
            // throw new Exception("Code " +entity.getDocInNiveauCompteCode()+" dupliqué "); //+ entityName);
        
       
        entity.setDocInNiveauCompteId(id);
        return docInNiveauCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!docInNiveauCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            docInNiveauCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }






    @Transactional( rollbackFor  = SQLException.class)
    @Override
   public  DocInNiveauCompteEntity addFereignKDocInNiveauCompte(Long docinId,Long niveauCompteId,Long docInNiveauCompteId)  throws Exception {

     
        NiveauCompteEntity nc=null ;
         DocInEntity docIn=null ;
        DocInNiveauCompteEntity docInNiveauCompte = null ;
           
        try{
            if (!docInNiveauCompteRepository.findById(docInNiveauCompteId).isPresent())
              throw new Exception("Unable to find  docInNiveauCompte with id " + docInNiveauCompteId);
          
           
             if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
                  throw new Exception("Unable to find niveauCompte with id " + niveauCompteId);
      
  
                   
                     if (!docInRepository.findById(docinId).isPresent())
                     throw new Exception("Unable to find docIn  with id " + docinId);      
          
           nc = niveauCompteRepository.getById(niveauCompteId);
          
           docIn = docInRepository.getById(docinId);
           docInNiveauCompte = docInNiveauCompteRepository.getById(docInNiveauCompteId);
           docInNiveauCompte.setDocIn(docIn);
          docInNiveauCompte.setNiveauCompte(nc);
  
          //DocInY1Repository.save(DocInY);
      }
      catch(SQLException sqlException){
      //    System.out.println(sqlException.getMessage());
      }
  
          return docInNiveauCompte;
  
    }


    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        docInNiveauCompteRepository.deleteDocInNiveauCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public DocInNiveauCompteEntity getOne(Long id) throws Exception {
        if (!docInNiveauCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return docInNiveauCompteRepository.findById(id).get();
    }


    @Override
    public List<DocInNiveauCompteEntity> getAll() {

        List<DocInNiveauCompteEntity> listDocInNiveauCompte = new ArrayList<DocInNiveauCompteEntity>();
        docInNiveauCompteRepository.findAll().forEach(listDocInNiveauCompte::add);
        return listDocInNiveauCompte;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<DocInNiveauCompteEntity> getAll(Pageable pageable) {
		Page<DocInNiveauCompteEntity> profPage = docInNiveauCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}
    //multiple',{docs:docinxCodes,nivs:niveauCodes,vals:boolValues});


   @Transactional
    public void savetMultipleDocInNiveauCompte(
        String[]    docs,
        String[]    nivs,
        Boolean[]   vals,
        String  typeOpCode
        
        ) throws Exception {
    
       
        
        for (int i=0 ;i < docs.length;i++){
         //docInRepository.getByCode(docs[i])
         DocInEntity doc= docInRepository.findFirstByDocInCode(docs[i]);
         NiveauCompteEntity niv= niveauCompteRepository.findFirstByNiveauCompteCode(nivs[i]);
         DocInNiveauCompteEntity docinNivCompte1=docInNiveauCompteRepository.findByDocInCodeAndNiveauCompte(typeOpCode,docs[i],nivs[i]);
         TypeOpEntity typeOp =typeOpRepository.findFirstByOperationCode(typeOpCode)  ;


         if ( vals[i] && docinNivCompte1==null){
         DocInNiveauCompteEntity docinNivCompte=new DocInNiveauCompteEntity( );
         DocInNiveauCompteEntity docinNiv = docInNiveauCompteRepository.save(docinNivCompte);

         docinNivCompte.setNiveauCompte(niv);
         docinNivCompte.setDocIn(doc);
         docinNivCompte.setOperation(typeOp);
         }
         else{
             if(docinNivCompte1 != null)
                docInNiveauCompteRepository.delete(docinNivCompte1);

         }

        }
    }

  
    
}
