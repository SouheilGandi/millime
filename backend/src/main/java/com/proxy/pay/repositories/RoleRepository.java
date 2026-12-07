package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.RoleEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface RoleRepository extends JpaRepository<RoleEntity,Long> {
// public interface RoleRepository extends PagingAndSortingRepository <RoleEntity, Long> {
   RoleEntity findFirstByRoleMatricule(String Code);

   Integer countByUniteGestion_UniteGestionCode(String Code);

   List<RoleEntity> findByAgentPai(AgentEntity ag);

   Integer countByAgentPai(AgentEntity agent);



   @Transactional
   @Modifying
   @Query("delete from RoleEntity u where u.roleId in ?1")
   void deleteRoleByIds(List<Long> ids);
}