package com.proxy.pay.services;

import java.util.List;
import com.proxy.pay.entities.StatutIndicCompteEntity;

public interface StatutIndicCompteService  {

    List<StatutIndicCompteEntity> getAll();

    StatutIndicCompteEntity create(StatutIndicCompteEntity entity);

    StatutIndicCompteEntity update(StatutIndicCompteEntity entity);

    void deleteById(Long id) throws Exception;  // Add throws Exception

    void deleteByIds(List<Long> ids);
}
