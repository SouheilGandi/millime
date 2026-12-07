package com.proxy.pay.services.impl;

import java.io.FileReader;
import java.util.*;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.proxy.pay.entities.BlackListEntity;


import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.BlackListRepository;
import com.proxy.pay.services.BlackListService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class BlackListServiceImpl implements BlackListService {

    @Autowired
    private BlackListRepository blackListRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "blackList" ;
     

    @Override
    public BlackListEntity create(BlackListEntity entity) throws Exception {
        if (!blackListRepository.findByBlackListPieceIdentiteNo(entity.getBlackListPieceIdentiteNo()).isEmpty())
            throw new Exception("Code " +entity.getBlackListPieceIdentiteNo()+" dupliqué ");//+ entityName);
      
        return blackListRepository.save(entity);
    }
    
    @Override
    public BlackListEntity update(Long id, BlackListEntity entity) throws Exception {
        if (!blackListRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!blackListRepository.findById(id).get().getBlackListPieceIdentiteNo().equals(entity.getBlackListPieceIdentiteNo())) &&
        		!blackListRepository.findByBlackListPieceIdentiteNo(entity.getBlackListPieceIdentiteNo()).isEmpty() )
            throw new Exception("Code " +entity.getBlackListPieceIdentiteNo()+" dupliqué "); //+ entityName);
        
    
        entity.setBlackListId(id);
        return blackListRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!blackListRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            blackListRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        blackListRepository.deleteBlackListByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public BlackListEntity getOne(Long id) throws Exception {
        if (!blackListRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return blackListRepository.findById(id).get();
    }


    @Override
    public List<BlackListEntity> getAll() {

        List<BlackListEntity> listBlackList = new ArrayList<BlackListEntity>();
        blackListRepository.findAll().forEach(listBlackList::add);
        return listBlackList;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<BlackListEntity> getAll(Pageable pageable) {
		Page<BlackListEntity> profPage = blackListRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}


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

    @Override
    public boolean isBlackListed(String codePiece, String numPiece) throws Exception {
        // Query the database for a blacklisted entry matching the identity document type and number
        List<BlackListEntity> blackListed = blackListRepository.findByPieceIdentite_PieceIdentiteCodeAndBlackListPieceIdentiteNo(codePiece, numPiece);

        if (!blackListed.isEmpty()) {
            System.out.println("Black listed Person !!!!");
        }

        return false;
    }




  
}