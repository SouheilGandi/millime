package com.proxy.pay.services.impl;

import java.time.LocalDate;
import java.util.List;

import com.proxy.pay.exception.MimException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.StatutIndicCompteEntity;
import com.proxy.pay.repositories.StatutIndicCompteRepository;
import com.proxy.pay.services.StatutIndicCompteService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StatutIndicCompteServiceImpl
        implements StatutIndicCompteService {

    private final StatutIndicCompteRepository repository;

    @Override
    public List<StatutIndicCompteEntity> getAll() {
        return repository.findAll();
    }

    @Override
    public StatutIndicCompteEntity create(StatutIndicCompteEntity entity) {

        if (repository.existsByStatutIndicCompteCode(
                entity.getStatutIndicCompteCode())) {
            throw new RuntimeException("CODE_ALREADY_EXISTS");
        }

        entity.setSysDate(LocalDate.now());
        return repository.save(entity);
    }

    @Override
    public StatutIndicCompteEntity update(StatutIndicCompteEntity entity) {

        StatutIndicCompteEntity db = repository.findById(
                        entity.getStatutIndicCompteId())
                .orElseThrow(() -> new RuntimeException("NOT_FOUND"));

        db.setStatutIndicCompteDsg(entity.getStatutIndicCompteDsg());
        db.setSysAction(entity.getSysAction());
        db.setSysUser(entity.getSysUser());
        db.setSysAdresseIp(entity.getSysAdresseIp());

        return repository.save(db);
    }

    @Override
    public void deleteById(Long id) throws MimException {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new MimException("CRUD", 3);
        } catch (Exception e) {
            // Don't throw generic Exception, rethrow as MimException or handle differently
            throw new MimException("SYSTEM", 999);
        }
    }
    @Override
    public void deleteByIds(List<Long> ids) {
        repository.deleteAllById(ids);
    }
}
