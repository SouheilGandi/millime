package com.proxy.pay.refacor;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.repositories.DeviseRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApplicationCurrencyProvider {

    private final DeviseRepository deviseRepository;

    @Value("${app.devise.codeAlpha}")
    private String codeAlpha;

    @Value("${app.devise.langue}")
    private String langue;

    private DeviseEntity cachedDevise;

    public DeviseEntity loadDevise() {

        cachedDevise = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue(codeAlpha, langue);

        if (cachedDevise == null) {
            throw new IllegalStateException("Default devise not found: " + codeAlpha + "/" + langue);
        }
        return cachedDevise;
    }

    public DeviseEntity get() {

        if (cachedDevise !=null)
            return cachedDevise;
        else
            return loadDevise() ;
    }
}
