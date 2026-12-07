package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.ActiviteRepository;
import com.proxy.pay.services.ActiviteService;
import com.proxy.pay.services.Transaction2Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class Transaction2ServiceImpl implements Transaction2Service {

    @Override
    public Transaction2Model create(Transaction2Model entity) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    @Override
    public Transaction2Model update(Long id, Transaction2Model entity) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public boolean delete(Long id) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public Transaction2Model getOne(Long id) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getOne'");
    }

    @Override
    public List<Transaction2Model> getAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }

    @Override
    public Page<Transaction2Model> getAll(Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }


  
}