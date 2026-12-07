package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgregateurEntity;
import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.entities.StatutOperationEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.enums.CritereTypeEnum;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.NumToWords;
import com.proxy.pay.helpers.PaySmart;
import com.proxy.pay.models.InvoiceModel;
import com.proxy.pay.models.InvoiceModel.InvoiceModelBuilder;
import com.proxy.pay.repositories.AgregateurRepository;
import com.proxy.pay.repositories.FacturierRepository;
import com.proxy.pay.services.FacturierService;
import com.proxy.pay.services.UniquenessService;

import feign.Feign;
import feign.Response;
import feign.form.spring.SpringFormEncoder;
import feign.jackson.JacksonEncoder;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.json.JsonParseException;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class FacturierServiceImpl implements FacturierService, UniquenessService<FacturierEntity, FacturierRepository> {

    @Autowired
    private FacturierRepository facturierRepository;

    @Autowired
    private AgregateurRepository agregateurRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "facturier";

    @Override
    public FacturierEntity create(FacturierEntity e) throws Exception {
        // if
        // (!facturierRepository.findByFacturierInsFinCode(entity.getFacturierInsFinCode()).isEmpty())
        // throw new Exception("Code " +entity.getFacturierInsFinCode()+" dupliqué
        // ");//+ entityName);

        validateUniqueFields(e, facturierRepository, Map.of(
                "facturierInsFinCode", "findByFacturierInsFinCode",
                "facturierAgregateurCode", "findByFacturierAgregateurCode"

        ), entityName);

        return facturierRepository.save(e);
    }

    @Override
    public FacturierEntity update(Long id, FacturierEntity entity) throws Exception {
        // if (!facturierRepository.findById(id).isPresent())
        // throw new Exception("Unable to find " + entityName + " with id " + id);
        // if
        // ((!facturierRepository.findById(id).get().getFacturierInsFinCode().equals(entity.getFacturierInsFinCode()))
        // &&
        // !facturierRepository.findByFacturierInsFinCode(entity.getFacturierInsFinCode()).isEmpty()
        // )
        // throw new Exception("Code " +entity.getFacturierInsFinCode()+" dupliqué ");
        // //+ entityName);

        validateUniqueFieldsOnUpdate(id, entity, facturierRepository, Map.of(
                "facturierInsFinCode", "findByFacturierInsFinCode",
                "facturierAgregateurCode", "findFacturierAgregateurCode"

        ), entityName);

        entity.setFacturierId(id);
        return facturierRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        // if (!facturierRepository.findById(id).isPresent())
        // throw new Exception("Unable to find " + entityName + " with id " + id);
try {
        validateEntityExists(id, facturierRepository, entityName);
        facturierRepository.deleteById(id);
        return true;
} catch (DataIntegrityViolationException e) {
    // Catch constraint violation and throw MimException with CRUD 3
    throw new MimException("CRUD", 3);
}
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        facturierRepository.deleteFacturierByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public FacturierEntity getOne(Long id) throws Exception {
        if (!facturierRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return facturierRepository.findById(id).get();
    }

    @Override
    public List<FacturierEntity> getAll() {

        List<FacturierEntity> listFacturier = new ArrayList<FacturierEntity>();
        facturierRepository.findAll().forEach(listFacturier::add);
        return listFacturier;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<FacturierEntity> getAll(Pageable pageable) {
        Page<FacturierEntity> profPage = facturierRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Value("${url.paysmart}")
    String paysmart;

    @Override
    public List<InvoiceModel> extractInvoices(String biller, String objectReference, String clientCode,
                                              String paramName) throws MimException{

        PaySmart paySmart = Feign.builder()
                .encoder(new JacksonEncoder())
                .target(PaySmart.class, paysmart);

        Optional<String> _clientCode = Optional.ofNullable(clientCode);
        Optional<String> _objectReference = Optional.ofNullable(objectReference);

        String resp;
        try {
            resp = paySmart.extractWithOptionalParams(CritereTypeEnum.INVOICES.getValue(),
                    biller,
                    _objectReference,
                    _clientCode);
        } catch (Exception e) {
            log.error("Switch PaySmart ne répond pas: " + e.getMessage(), e);
            throw new MimException("BUSINESS", 9);
        }

        JsonParser parser = JsonParserFactory.getJsonParser();
        List<InvoiceModel> listInvoices = new ArrayList<>();

        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
        } catch (JsonParseException e) {
            response = null;
        }
        List<Object> dataArray = null;
        if (response != null) {
            dataArray = (List<Object>) response.get("objects");
            for (Object item : dataArray) {
                // Here you can map values from the array items as needed
                Map<String, Object> itemMap = (Map<String, Object>) item;
                String id = (String) itemMap.get("id");
                String clientName = (String) itemMap.get("clientName");
                String clientLastname = (String) itemMap.get("clientLastname");
                String objectOriginalAmount = (String) itemMap.get("objectOriginalAmount");
                String objectExpiryDate = (String) itemMap.get("objectExpiryDate");
                String objectRef = (String) itemMap.get("objectRef");

                Map<String, Object> objectPeriod = (Map<String, Object>) itemMap.get("objectPeriod");
                String fromDate = (String) objectPeriod.get("fromDate");
                String toDate = (String) objectPeriod.get("toDate");

                InvoiceModel invoice = InvoiceModel.builder().id(id)
                        .clientName(clientName)
                        .clientLastname(clientLastname)
                        .objectOriginalAmount(objectOriginalAmount)
                        .objectExpiryDate(objectExpiryDate)
                        .objectRef(objectRef)

                        .fromDate(fromDate)
                        .toDate(toDate)
                        .build();

                listInvoices.add(invoice);
            }
        }
        return listInvoices;
    }

    @Override
    public List<InvoiceModel> extractRecharges(String biller, String objectReference, String clientCode,
            String paramName) {

        PaySmart paySmart = Feign.builder()
                .encoder(new JacksonEncoder())
                .target(PaySmart.class, paysmart);

        Optional<String> _clientCode = Optional.ofNullable(clientCode);
        Optional<String> _objectReference = Optional.ofNullable(objectReference);

        String resp = paySmart.extractWithOptionalParams(CritereTypeEnum.RECHARGES.getValue(),
                biller,
                _objectReference,
                _clientCode);

        JsonParser parser = JsonParserFactory.getJsonParser();
        List<InvoiceModel> listInvoices = new ArrayList<>();

        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
        } catch (JsonParseException e) {

            response = null;
        }
        List<Object> dataArray = null;
        if (response != null) {
            dataArray = (List<Object>) response.get("objects");
            for (Object item : dataArray) {
                // Here you can map values from the array items as needed
                Map<String, Object> itemMap = (Map<String, Object>) item;
                String id = (String) itemMap.get("id");
                String clientName = (String) itemMap.get("clientName");
                String objectOriginalAmount = (String) itemMap.get("objectOriginalAmount");
                String objectExpiryDate = (String) itemMap.get("objectExpiryDate");
                String objectRef = (String) itemMap.get("objectRef");

                String clientMf = (String) itemMap.get("clientMf");

                InvoiceModel invoice = InvoiceModel.builder().id(id)
                        .clientName(clientName)
                        .objectOriginalAmount(objectOriginalAmount)
                        .objectExpiryDate(objectExpiryDate)
                        .objectRef(objectRef)

                        .clientMf(clientMf)

                        .build();

                listInvoices.add(invoice);
            }
        }
        return listInvoices;
    }

    @Override
    public Map<String, String> orderInvoice(String id, String paymentMean, String addedAmount) throws MimException {

        PaySmart paySmart = Feign.builder()
                .encoder(new JacksonEncoder())
                .target(PaySmart.class, paysmart);

        String resp = paySmart.order(CritereTypeEnum.INVOICES.getValue(),
                id, paymentMean, addedAmount);

        JsonParser parser = JsonParserFactory.getJsonParser();
        // List <InvoiceModel> listInvoices=new ArrayList<>();

        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
        } catch (JsonParseException e) {
            response = null;
        }
        Map<String, Object> itemMap = null;
        Map<String, String> responseToCaller = new HashMap<>();

        if (response == null || response.size() == 0) {
            log.info("Pas de facture");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PAS_DE_FACTURE);
        }

        try {
            itemMap = (Map<String, Object>) response.get("object");
            String idd = (String) itemMap.get("id");
            List<Object> acceptedPaymentModes = (List<Object>) itemMap.get("acceptedPaymentModes");

            List<Object> acceptedPaymentModesW = acceptedPaymentModes
                    .stream()
                    .filter(e -> ((Map<String, Object>) e).get("paymentMode").toString().equals("W") &&
                            ((Map<String, Object>) e).get("destinationAccount").toString().length() > 19)
                    .collect(Collectors.toList());

            String destinationAccount = "";
            if (acceptedPaymentModesW.size() > 0) {
                destinationAccount = ((Map<String, Object>) acceptedPaymentModesW.get(0)).get("destinationAccount")
                        .toString();
                responseToCaller.put("destinationAccount", destinationAccount);
            }
            String paymentStatus = (String) itemMap.get("paymentStatus");
            responseToCaller.put("paymentStatus", paymentStatus);
            String objectRef = (String) itemMap.get("objectRef");
            responseToCaller.put("objectRef", objectRef);
            String clientName = (String) itemMap.get("clientName");
            responseToCaller.put("clientName", clientName);
            String objectOriginalAmount = (String) itemMap.get("objectOriginalAmount");
            responseToCaller.put("objectOriginalAmount", objectOriginalAmount);
            String objectExpiryDate = (String) itemMap.get("objectExpiryDate");
            responseToCaller.put("objectExpiryDate", objectExpiryDate);

            ArrayList<String> list = (ArrayList<String>) itemMap.get("billerAuthIds");
            String billerAuthIds = list.stream()
                    .collect(Collectors.joining(";"));

            responseToCaller.put("billerAuthIds", billerAuthIds);

        } catch (Exception e) {

            log.info("Opération orderInvoice non réussit");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR);

        }

        return responseToCaller;
    }

    @Override
    public Map<String, String> orderRecharge(String id, String paymentMean, String addedAmount) throws MimException {

        PaySmart paySmart = Feign.builder()
                .encoder(new JacksonEncoder())
                .target(PaySmart.class, paysmart);

        String resp = paySmart.order(CritereTypeEnum.RECHARGES.getValue(),
                id, paymentMean, addedAmount);

        JsonParser parser = JsonParserFactory.getJsonParser();
        // List <InvoiceModel> listInvoices=new ArrayList<>();

        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
        } catch (JsonParseException e) {
            response = null;
        }
        Map<String, Object> itemMap = null;
        Map<String, String> responseToCaller = new HashMap<>();

        if (response == null || response.size() == 0) {
            log.info("Pas de facture");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PAS_DE_FACTURE);
        }
        try {
            itemMap = (Map<String, Object>) response.get("object");
            String idd = (String) itemMap.get("id");
            List<Object> acceptedPaymentModes = (List<Object>) itemMap.get("acceptedPaymentModes");

            List<Object> acceptedPaymentModesW = acceptedPaymentModes
                    .stream()
                    .filter(e -> ((Map<String, Object>) e).get("paymentMode").toString().equals("W") &&
                            ((Map<String, Object>) e).get("destinationAccount").toString().length() > 19)
                    .collect(Collectors.toList());

            String destinationAccount = "";
            if (acceptedPaymentModesW.size() > 0) {
                destinationAccount = ((Map<String, Object>) acceptedPaymentModesW.get(0)).get("destinationAccount")
                        .toString();
                responseToCaller.put("destinationAccount", destinationAccount);
            }
            String paymentStatus = (String) itemMap.get("paymentStatus");
            responseToCaller.put("paymentStatus", paymentStatus);

            String objectRef = (String) itemMap.get("objectRef");
            responseToCaller.put("objectRef", objectRef);

            String clientName = (String) itemMap.get("clientName");
            responseToCaller.put("clientName", clientName);

            String objectOriginalAmount = (String) itemMap.get("objectOriginalAmount");
            responseToCaller.put("objectOriginalAmount", objectOriginalAmount);

            String objectExpiryDate = (String) itemMap.get("objectExpiryDate");
            responseToCaller.put("objectExpiryDate", objectExpiryDate);

            String clientMf = (String) itemMap.get("clientMf");
            responseToCaller.put("clientMf", clientMf);

        } catch (Exception e) {
            log.info("Opération orderRecharge non réussit");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR);
        }

        return responseToCaller;
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public FacturierEntity addForeignKeys(Long agregateurId, Long facturierId) throws Exception {
        // TODO Auto-generated method stub

        FacturierEntity facturier = null;
        AgregateurEntity agregateur = null;

        try {
            if (!agregateurRepository.findById(agregateurId).isPresent())
                throw new Exception("Unable to find  Agregateur with id " + agregateurId);

            if (!facturierRepository.findById(facturierId).isPresent())
                throw new Exception("Unable to find facturier with id " + facturierId);

            agregateur = agregateurRepository.getOne(agregateurId);
            facturier = facturierRepository.getOne(facturierId);

            facturier.setAgregateur(agregateur);

        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return facturier;

    }

}