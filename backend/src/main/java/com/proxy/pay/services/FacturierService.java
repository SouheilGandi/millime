package com.proxy.pay.services;



import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.FacturierModel;
import com.proxy.pay.models.InvoiceModel;


public interface FacturierService extends BaseService<FacturierEntity, FacturierModel,Long> {

   List<InvoiceModel> extractInvoices(String biller, String objectReference, String clientCode, String paramName) throws  MimException;

   List<InvoiceModel> extractRecharges(String biller, String objectReference,String clientCode, String paramName);


   Map<String,String> orderInvoice(String id, String paymentMean, String addedAmount ) throws MimException;

   Map<String, String> orderRecharge(String id, String paymentMean, String addedAmount) throws MimException;

    public FacturierEntity addForeignKeys (Long agregateurId, Long facturierId)  throws Exception ;

}