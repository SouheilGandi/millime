package com.proxy.pay.services;

import org.springframework.stereotype.Service;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.PaymentReferenceCalculator;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.PprRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReferenceGeneratorService {

    private final PprRepository pprRepository;

    public void populateReferences(Transaction2Model transaction, WalletContext walletContext) throws MimException {
        String codeOp = transaction.getCodeOperation();

        // Skip for MSADISPE / MSADISPR
        if ("MSADISPE".equals(codeOp) || "MSADISPR".equals(codeOp)) {
            transaction.setTransReference(RefCalculator.generateRef());
            return;
        }

        try {
            String ref = PaymentReferenceCalculator.generatePPR(pprRepository);
            String rpr = PaymentReferenceCalculator.generatePPR(pprRepository);

            transaction.setPaymentReference(ref);
            transaction.setReceiverReference(rpr);
        } catch (Exception e) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PAYMENT_REF_ERR);
        }

        transaction.setTransReference(RefCalculator.generateRef());
    }
}
