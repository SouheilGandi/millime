package com.proxy.pay.services;


import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.Transaction2Model;

import feign.Response;


public interface TransactionService extends BaseService< TransactionEntity,  Transaction2Model,Long> {



public List<TransactionEntity> getAllByCurrentOperator() throws Exception  ;
Response getCashInReceipt       (Map<String, String> queryMap);
Response getTransFondsReceipt   (Map<String, String> queryMap);
String getMontantEnLettres    (Map<String, String> queryMap) ;
Response getReceipt2t   (Map<String, String> queryMap);

public List<TransactionEntity> getAllTransByUser(String don, String ben) throws Exception ;
public List<TransactionEntity> getAllTransAndOtpByUser(String don, String ben) throws Exception ;
public List<TransactionEntity> getAllTransOtpAndReclamByUser(String don, String ben) throws Exception;


public List<TransactionEntity> getAllTransByUserNMothsAgo(String don, String ben, int months) throws Exception ;

public List<TransactionEntity> getTransactionsNDaysAgo(String don, String ben,int days) throws Exception ;

public List<TransactionEntity> getAllTransactions() throws Exception ;

void notifierUtilisateur(Transaction2Model transaction) throws MimException;

public  Transaction2Model getCommissions( Transaction2Model transaction) throws MimException ;
public  Transaction2Model getCommissionsATM( Transaction2Model transaction) throws MimException ;

// public Transaction2Model process(Transaction2Model transaction2) throws MimException;
// public ResponseEntity<Object> handleTransaction(Transaction2Model transaction);



        
	
}