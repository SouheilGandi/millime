package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.proxy.pay.entities.StatutIndicCompteEntity;
import com.proxy.pay.services.StatutIndicCompteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/statutIndicCompte")
@RequiredArgsConstructor
@CrossOrigin
public class StatutIndicCompteController {

    private final StatutIndicCompteService service;

    @GetMapping
    public List<StatutIndicCompteEntity> getAll() {
        return service.getAll();
    }

    @PostMapping
    public StatutIndicCompteEntity create(
            @RequestBody StatutIndicCompteEntity entity) {
        return service.create(entity);
    }

    @PutMapping
    public StatutIndicCompteEntity update(
            @RequestBody StatutIndicCompteEntity entity) {
        return service.update(entity);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) throws Exception {
        service.deleteById(id);
    }

    @PostMapping("/deleteByIds")
    public void deleteByIds(@RequestBody List<Long> ids) {
        service.deleteByIds(ids);
    }
}
