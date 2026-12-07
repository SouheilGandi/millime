package com.proxy.pay.services;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaseService<E, M,I> {

    E           create(E entity) throws Exception;
    E           update(I id, E entity) throws Exception;
    boolean     delete(I id) throws Exception;
    E           getOne(I id) throws Exception;
    default boolean     deleteIDS(Long[] ids) throws Exception {return false;};

    
   
    List<E>     getAll();
    public Page<E> getAll(Pageable pageable);
    default E patch(I id,Map<String, Object> updates) throws Exception {

        return null;
    };

    default M createFromModel(M model) throws Exception { return null; };
    default M updateFromModel(I id, M model) throws Exception  { return null;};

}