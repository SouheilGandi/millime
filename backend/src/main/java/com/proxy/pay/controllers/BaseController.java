package com.proxy.pay.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.exception.MimException;

// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestParam;


import com.proxy.pay.services.BaseService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BaseController<E,M,I> {

    @Autowired
    private BaseService<E,M,I> baseService;
    
    @PostMapping({"", "/"})
    public ResponseEntity<Object> create(@RequestBody E entity) throws Exception{
    	Object lentity;		
		lentity = baseService.create(entity);      
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }



    @GetMapping({"", "/"})
    //@GetMapping
    //@PreAuthorize("hasRole('user')  ||  hasRole('admin')")
    public ResponseEntity<List<E>> findAll() {

        List<E> entitys = baseService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(entitys);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> findById(@PathVariable I id) throws Exception {
        E entity;
        try {
            entity = baseService.getOne(id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable I id) throws Exception{
     //   try {
            baseService.delete(id);
      //  } catch (Exception e) {
     //       return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
      //  }
        return ResponseEntity.status(HttpStatus.OK).body("Deleted success");
    }



    @DeleteMapping("/batch")
    public ResponseEntity<Object> deleteIDS(@RequestBody Long[] ids) {
        try {
            

            baseService.deleteIDS(ids);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable I id, @RequestBody E entity) throws Exception {
        E lentity;
    
       try {
            lentity = baseService.update(id, entity);
        } catch (AlreadyExistsException e) {
            log.info(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
		} 
    //     catch (Exception e) {


    //       return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
    //    }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(lentity);
    }




    @PatchMapping("/{id}")
    public ResponseEntity<Object> patch(@PathVariable I id,  @RequestBody Map<String, Object> updates) throws Exception {
        E lentity;
    
       try {
            lentity = baseService.patch(id, updates);

        } catch (AlreadyExistsException e) {
            log.info(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
		} catch (Exception e) {


          return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
       }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(lentity);
    }
    

	@GetMapping(value = "/pagination")
	public ResponseEntity<Page<E>> findAllPaginator(@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "4") int size) {
		
		Page<E> entitys = baseService.getAll(PageRequest.of(page, size));
        return ResponseEntity.status(HttpStatus.OK).body(entitys);
	}

    @PostMapping("/v2")
    public ResponseEntity<M> createFromModel(@RequestBody M model) throws MimException {
        try {
            M createdModel = baseService.createFromModel(model);

            return ResponseEntity.status(HttpStatus.CREATED).body(createdModel);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


}