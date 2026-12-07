package com.proxy.pay.services.impl;


import com.fasterxml.jackson.databind.JsonNode;

import com.proxy.pay.entities.*;

import com.proxy.pay.models.TicketPurchaseRequestDto;
import com.proxy.pay.repositories.CompteRechargeRepository;
import com.proxy.pay.repositories.RechargeInsFinRepository;
import com.proxy.pay.repositories.TypeRechargeRepository;
import com.proxy.pay.utils.ChifcoClient;
import com.proxy.pay.utils.RechargeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminRechargeService {

    private final ChifcoClient chifcoClient;
    private final TypeRechargeRepository typeRechargeRepository;
    private final RechargeInsFinRepository rechargeInsFinRepository;
    private final CompteRechargeRepository compteRechargeRepository;

    @Transactional
    public void purchaseTickets(TicketPurchaseRequestDto request) {
        // 1. Find product
        TypeRechargeEntity typeRecharge = typeRechargeRepository
                .findByTelecomOpAndCategorieAndValeurUnitFace(
                        request.getOperator(), "TICKET", request.getAmount())
                .orElseThrow(() -> new IllegalArgumentException("No matching product found"));

        // 2. Call Chifco
        JsonNode response = chifcoClient.buyRechargeCode(
                "+21600000000", request.getOperator(), request.getAmount(), request.getNumberOfVouchers());

        int responseCode = response.get("ResponseCode").asInt();
        if (responseCode != 0) {
            throw new RuntimeException("Chifco purchase failed: " + response.get("ResponseMessage").asText());
        }

        // 3. Parse cards
        JsonNode cardsArray = response.get("cardsArray");
        List<JsonNode> cards = new ArrayList<>();
        cardsArray.forEach(cards::add);
        if (cards.isEmpty()) {
            throw new RuntimeException("No cards returned");
        }

        // 4. Determine first and last numbers (serial + card)
        String firstNumber = cards.get(0).get("SerialNumber").asText() + cards.get(0).get("Card").asText();
        String lastNumber = cards.get(cards.size()-1).get("SerialNumber").asText() + cards.get(cards.size()-1).get("Card").asText();

        // 5. Save batch
        RechargeInsFinEntity insFin = new RechargeInsFinEntity();
        insFin.setXTypeRecharge(typeRecharge);
        insFin.setZRechargeInsFinRef(
                request.getPurchaseReference() != null ?
                        request.getPurchaseReference() : RechargeUtils.generateReference("PURCHASE-"));
        insFin.setZRechargeInsFinDate(LocalDate.now().format(RechargeUtils.DATE_FORMAT));
        insFin.setZRechargeInsFinNoAppel("+21600000000");
        insFin.setZRechargeInsFinNbrTicket(request.getNumberOfVouchers());
        insFin.setZRechargeInsFinTicketFirstNumber(firstNumber);
        insFin.setZRechargeInsFinTicketLastNumber(lastNumber);
        insFin.setZRechargeInsFinSold(0);
        insFin.setSysDate(LocalDateTime.now());
        insFin.setSysUser("ADMIN");
        insFin.setSysAction("PURCHASE");
        rechargeInsFinRepository.save(insFin);

        // 6. Update stock account (increment purchase quantity)
        CompteRechargeEntity compte = compteRechargeRepository.findByXTypeRecharge(typeRecharge)
                .orElseThrow(() -> new IllegalStateException("No stock account for this product"));
        compte.setZCompteRechargeCumulQteAchat(compte.getZCompteRechargeCumulQteAchat() + request.getNumberOfVouchers());
        compteRechargeRepository.save(compte);
    }
}