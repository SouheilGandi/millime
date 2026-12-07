package com.proxy.pay.services.impl;



import com.fasterxml.jackson.databind.JsonNode;

import com.proxy.pay.entities.*;

import com.proxy.pay.models.RechargeRequestDTO;
import com.proxy.pay.models.RechargeResponseDto;
import com.proxy.pay.repositories.*;
import com.proxy.pay.utils.ChifcoClient;
import com.proxy.pay.utils.RechargeUtils;
import com.proxy.pay.utils.TicketCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientRechargeService {

    private final ChifcoClient chifcoClient;
    private final TypeRechargeRepository typeRechargeRepository;
    private final CompteRechargeRepository compteRechargeRepository;
    private final RechargeClientRepository rechargeClientRepository;
    private final RechargeInsFinRepository rechargeInsFinRepository;
    private final DeviseRepository deviseRepository;

    private static final BigDecimal TVA_RATE = BigDecimal.valueOf(0.19);

    @Transactional
    public RechargeResponseDto processRecharge(RechargeRequestDTO request) {
        validateClientRequest(request);

        TypeRechargeEntity typeRecharge = typeRechargeRepository
                .findByTelecomOpAndCategorieAndValeurUnitFace(
                        request.getOperator(), "TICKET", request.getAmount())
                .orElseThrow(() -> new IllegalArgumentException("No matching product found"));

        if ("LIGHT".equals(request.getRechargeType())) {
            return processLightRecharge(request, typeRecharge);
        } else {
            return processTicketRecharge(request, typeRecharge);
        }
    }

    private RechargeResponseDto processLightRecharge(RechargeRequestDTO request, TypeRechargeEntity typeRecharge) {
        // 1. Call Chifco
        JsonNode response = chifcoClient.topUpSale(request.getPhoneNumber(), request.getOperator(), request.getAmount());
        int responseCode = response.get("ResponseCode").asInt();
        if (responseCode != 0) {
            throw new RuntimeException("Chifco error: " + response.get("ResponseMessage").asText());
        }

        // 2. Save client transaction (no batch)
        RechargeClientEntity clientTx = createClientTransaction(request, typeRecharge, null, null);

        // 3. Build response
        RechargeResponseDto dto = buildResponse(clientTx, null);
        dto.setSuccess(true);
        dto.setChifcoReference(response.has("Reference") ? response.get("Reference").asText() : null);
        return dto;
    }

    private RechargeResponseDto processTicketRecharge(RechargeRequestDTO request, TypeRechargeEntity typeRecharge) {
        // 1. Check overall stock
        CompteRechargeEntity compte = compteRechargeRepository.findByXTypeRecharge(typeRecharge)
                .orElseThrow(() -> new IllegalArgumentException("Stock account not found"));
        int stock = compte.getZCompteRechargeCumulQteAchat() - compte.getZCompteRechargeCumulQteVente();
        if (stock < request.getNumberOfVouchers()) {
            throw new IllegalArgumentException("Insufficient stock: only " + stock + " tickets available");
        }

        // 2. Find a batch with available tickets (FIFO)
        List<RechargeInsFinEntity> batches = rechargeInsFinRepository.findBatchesWithAvailableTickets(typeRecharge);
        if (batches.isEmpty()) {
            throw new IllegalStateException("No batch with available tickets");
        }
        RechargeInsFinEntity batch = batches.get(0);
        int availableInBatch = batch.getZRechargeInsFinNbrTicket() - batch.getZRechargeInsFinSold();
        if (availableInBatch < request.getNumberOfVouchers()) {
            // This should not happen because the query guarantees at least one batch with enough.
            // For safety, we could loop to the next batch, but we'll keep it simple.
            throw new IllegalStateException("Batch does not have enough tickets");
        }

        // 3. Generate the next codes from this batch
        List<String> generatedCodes = TicketCodeGenerator.generateNextCodes(
                batch.getZRechargeInsFinTicketFirstNumber(),
                batch.getZRechargeInsFinSold(),
                request.getNumberOfVouchers()
        );

        // 4. Save sale (link to batch, store ticket codes)
        RechargeClientEntity clientTx = createClientTransaction(request, typeRecharge, batch, generatedCodes);

        // 5. Update batch sold count
        batch.setZRechargeInsFinSold(batch.getZRechargeInsFinSold() + request.getNumberOfVouchers());
        rechargeInsFinRepository.save(batch);

        // 6. Update stock account (increment sold quantity)
        compte.setZCompteRechargeCumulQteVente(compte.getZCompteRechargeCumulQteVente() + request.getNumberOfVouchers());
        compteRechargeRepository.save(compte);

        // 7. Build response
        RechargeResponseDto dto = buildResponse(clientTx, generatedCodes);
        dto.setSuccess(true);
        return dto;
    }

    private RechargeClientEntity createClientTransaction(RechargeRequestDTO request,
                                                         TypeRechargeEntity typeRecharge,
                                                         RechargeInsFinEntity batch,
                                                         List<String> ticketCodes) {
        RechargeClientEntity entity = new RechargeClientEntity();
        entity.setXTypeRecharge(typeRecharge);
        entity.setBatch(batch);
        entity.setZRechargeClientRef(RechargeUtils.generateReference("RCH-"));
        entity.setZRechargeClientDate(LocalDate.now().format(RechargeUtils.DATE_FORMAT));
        entity.setZRechargeClientCanal(determineCanal(request));
        entity.setZRechargeClientNoAppel(request.getPhoneNumber());
        entity.setZRechargeClientNbrTicket(BigDecimal.valueOf(request.getNumberOfVouchers()));

        // Format ticket plage
        if (ticketCodes != null && !ticketCodes.isEmpty()) {
            // For a real system, store the expiry date in the batch (add a column) or derive it.
            // Here we use a dummy expiry.
            String expiry = "20000000";
            entity.setZRechargeClientPlageTicket(TicketCodeGenerator.formatForPlage(ticketCodes, expiry));
        } else {
            entity.setZRechargeClientPlageTicket(""); // Light recharge
        }

        // Amounts
        BigDecimal unitSale = typeRecharge.getXTypeRechargePrixUnitVente();
        BigDecimal totalSale = unitSale.multiply(BigDecimal.valueOf(request.getNumberOfVouchers()));
        entity.setZRechargeClientMontant(totalSale);

        // Commission
        BigDecimal margin = computeMargin(typeRecharge, request.getNumberOfVouchers());
        BigDecimal commissionHt = margin.divide(BigDecimal.ONE.add(TVA_RATE), 2, RoundingMode.HALF_UP);
        BigDecimal tva = margin.subtract(commissionHt);
        entity.setZRechargeClientCommHt(commissionHt);
        entity.setZRechargeClientTva(tva.intValue());
        entity.setZRechargeClientCommTtc(margin.intValue());

        // Devise (assume TND)
        DeviseEntity tnd = deviseRepository.findFirstByDeviseCodeAlpha("TND");entity.setXDevise(tnd);


        // Audit
        entity.setSysDate(LocalDateTime.now());
        entity.setSysUser("CLIENT");
        entity.setSysAction("SALE");
        entity.setSysAdresseIp("127.0.0.1"); // replace with real IP

        return rechargeClientRepository.save(entity);
    }

    private RechargeResponseDto buildResponse(RechargeClientEntity clientTx, List<String> ticketCodes) {
        RechargeResponseDto dto = new RechargeResponseDto();
        dto.setReference(clientTx.getZRechargeClientRef());
        dto.setCommissionHt(clientTx.getZRechargeClientCommHt());
        dto.setCommissionTtc(BigDecimal.valueOf(clientTx.getZRechargeClientCommTtc()));
        dto.setTva(BigDecimal.valueOf(clientTx.getZRechargeClientTva()));
        dto.setTicketCodes(ticketCodes);
        return dto;
    }

    private void validateClientRequest(RechargeRequestDTO request) {
        if (request.getAmount().compareTo(BigDecimal.ONE) < 0 || request.getAmount().compareTo(BigDecimal.valueOf(200)) > 0) {
            throw new IllegalArgumentException("Amount must be between 1 and 200 TND");
        }
        if (request.getAmount().remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Amount must be a multiple of 1 TND");
        }
        if (!List.of("TT", "OD", "OT").contains(request.getOperator())) {
            throw new IllegalArgumentException("Invalid operator");
        }
        if (!List.of("LIGHT", "TICKET").contains(request.getRechargeType())) {
            throw new IllegalArgumentException("Invalid recharge type");
        }
        if ("TICKET".equals(request.getRechargeType())) {
            if (request.getNumberOfVouchers() == null || request.getNumberOfVouchers() < 1 || request.getNumberOfVouchers() > 5) {
                throw new IllegalArgumentException("Number of tickets must be between 1 and 5");
            }
        }
    }

    private String determineCanal(RechargeRequestDTO request) {
        if (request.getWalletId() != null) return "Mobile";
        if (request.getAgentId() != null) return "Agent";
        if (request.getAgencyId() != null) return "Agence";
        return "Mobile";
    }

    private BigDecimal computeMargin(TypeRechargeEntity typeRecharge, int quantity) {
        BigDecimal unitSale = typeRecharge.getXTypeRechargePrixUnitVente();
        BigDecimal unitPurchase = typeRecharge.getXTypeRechargePrixUnitAchat();
        return unitSale.subtract(unitPurchase).multiply(BigDecimal.valueOf(quantity));
    }
}