package com.proxy.pay.services.impl;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.FormeJuridiqueEntity;
import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.FormeJuridiqueRepository;
import com.proxy.pay.repositories.MessageErreurRepository;
import com.proxy.pay.services.MessageErreurService;
import com.proxy.pay.services.UniquenessService;

@Service
public class MessageErreurServiceImpl implements MessageErreurService , UniquenessService <MessageErreurEntity, MessageErreurRepository> {
    
    @Autowired
    private MessageErreurRepository messageErreurRepository;

    private  String entityName = "MessageErreur";

    // Check for uniqueness of language, famille, and order excluding the current entity
    Boolean CheckUniqueness (MessageErreurEntity e){
            return messageErreurRepository.findFirstByMessageErreurFamilleAndMessageErreurNoOrdreAndMessageErreurLangue(
                e.getMessageErreurFamille(), 
                e.getMessageErreurNoOrdre(), 
                e.getMessageErreurLangue()).isPresent();
    }

    @Override
    public MessageErreurEntity create(MessageErreurEntity e) throws Exception {
   

   
        if (CheckUniqueness (e)) {
            throw new MimException(
                "CRUD", 
                ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, 
                e.getMessageErreurFamille().toString(), 
                e.getMessageErreurNoOrdre().toString(), 
                e.getMessageErreurLangue().toString()
            );
        
    } 
      
        return messageErreurRepository.save(e);
    }


    @Override
    public MessageErreurEntity update(Long id, MessageErreurEntity e) throws Exception {
        // Check if the entity with the given id exists
        if (!messageErreurRepository.findById(id).isPresent()) {
            throw new MimException("CRUD", 
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString() );
            }
    
        // If another entity with the same combination exists, throw a BusinessException
        if (CheckUniqueness (e)) {
            if (!e.getMessageErreurId().equals(id)) {
                throw new MimException(
                    "CRUD", 
                    ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, 
                    e.getMessageErreurFamille().toString(), 
                    e.getMessageErreurNoOrdre().toString(), 
                    e.getMessageErreurLangue().toString()
                );
            }
        }            
        // Update the entity ID and save
        e.setMessageErreurId(id);
        return messageErreurRepository.save(e);
    }
    

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!messageErreurRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            messageErreurRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        messageErreurRepository.deleteMessageErreurByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public MessageErreurEntity getOne(Long id) throws Exception {
        if (!messageErreurRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return messageErreurRepository.findById(id).get();
    }

    @Override
    public List<MessageErreurEntity> getAll() {

        List<MessageErreurEntity> listMessageErreur = new ArrayList<MessageErreurEntity>();
        messageErreurRepository.findAll().forEach(listMessageErreur::add);
        return listMessageErreur;
    }

    @Override
	public Page<MessageErreurEntity> getAll(Pageable pageable) {
		Page<MessageErreurEntity> profPage = messageErreurRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Override
    public List<MessageErreurEntity> getByMimException(MimException bex) {

    List<MessageErreurEntity> listOfmsgError = messageErreurRepository.findByMessageErreurFamilleAndMessageErreurNoOrdre(bex.getFamille(),bex.getNoOrdre());

    if (listOfmsgError.isEmpty() )
     return Arrays.asList(  "ar","fr","en").stream()
                                  .map(lg->MessageErreurEntity.builder()
                                  .messageErreurFamille(bex.getFamille())                                 
                                  .messageErreurLangue(lg)
                                  .messageErreurDsg(bex.getFamille())
                                  .build())
                                  .collect(Collectors.toList());
    
    for (int i = 0; i < listOfmsgError.size(); i++) {
        String description = listOfmsgError.get(i).getMessageErreurDsg();
        listOfmsgError.get(i).setMessageErreurDsg(MessageFormat.format(description, bex.getCustomParameters()));
    }

    return listOfmsgError;
    }
}
