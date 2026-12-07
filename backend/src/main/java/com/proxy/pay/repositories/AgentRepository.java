package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;


public interface AgentRepository extends JpaRepository<AgentEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    // List<PPEntity> findByPpNom(@Param("nom") String name);

    AgentEntity findFirstByPersonnep(PPEntity personnep);

    AgentEntity findFirstByPersonnem(PMEntity personnem);

    AgentEntity findFirstByAgentPaiCodeRegulateur(String code);
    

    @Transactional
    @Modifying
    @Query("delete from AgentEntity u where u.agentPaiId in ?1")
    void deleteAgentByIds(List<Long> ids);
}