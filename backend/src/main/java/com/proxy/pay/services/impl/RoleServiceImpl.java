package com.proxy.pay.services.impl;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.RoleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;
    private  String entityName = "role" ;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    UniteGestionRepository uniteGestionRepository;

    @Autowired
    CaisseRepository caisseRepository;


    @Autowired
    AgentRepository agentRepository;


    private UniteGestionEntity resolveUniteGestion(UniteGestionEntity uniteGestion) throws MimException {
        if (uniteGestion != null && uniteGestion.getUniteGestionId() != null) {
            Optional<UniteGestionEntity> optionalUniteGestion = uniteGestionRepository.findById(uniteGestion.getUniteGestionId());
            return optionalUniteGestion.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }



    private CaisseEntity resolveCaisse(CaisseEntity caisse) throws MimException {
        if (caisse != null && caisse.getCaisseId() != null) {
            Optional<CaisseEntity> optionalCaisse = caisseRepository.findById(caisse.getCaisseId());
            return optionalCaisse.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

    
    private AgentEntity resolveAgent(AgentEntity agent) throws MimException {
        if (agent != null && agent.getAgentPaiId() != null) {
            Optional<AgentEntity> optionalAgent = agentRepository.findById(agent.getAgentPaiId());
            return optionalAgent.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }

 
    @Transactional
    @Override
    public RoleEntity create(RoleEntity role) throws Exception {

        UniteGestionEntity ug = resolveUniteGestion(role.getUniteGestion());

        CaisseEntity caisse = resolveCaisse(role.getCaisse());

        AgentEntity agent = resolveAgent(role.getAgentPai());

        RoleEntity managedRole;

        role.setUniteGestion(ug);
        role.setCaisse(caisse);
        role.setAgentPai(agent);
        
        if (roleRepository.findFirstByRoleMatricule(role.getRoleMatricule())!=null)
         throw new MimException("CRUD", 
            ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, role.getRoleMatricule()     );

        managedRole = entityManager.merge(role);
        return managedRole;
      
    }






  
    
    @Override
    public RoleEntity update(Long id, RoleEntity e) throws Exception {
        if (!roleRepository.findById(id).isPresent()){
            
            throw new MimException("CRUD", 
                                        ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                                        entityName, 
                                        id.toString()     );
        }
          
        if ((!roleRepository.findById(id).get().getRoleMatricule().equals(e.getRoleMatricule())) &&
        		!(roleRepository.findFirstByRoleMatricule(e.getRoleMatricule())!=null ))

            throw new MimException("CRUD", 
                ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE,entityName,e.getRoleMatricule()     );     
    
        e.setRoleId(id);
        return roleRepository.save(e);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!roleRepository.findById(id).isPresent())

        throw new MimException("CRUD", 
                                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, entityName, 
                                    id.toString()     );
        
        roleRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        roleRepository.deleteRoleByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public RoleEntity getOne(Long id) throws Exception {
        if (!roleRepository.findById(id).isPresent())
            throw new MimException("CRUD", 
                                            ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, 
                                            entityName, 
                                            id.toString()     );
        return roleRepository.findById(id).get();
    }


    @Override
    public List<RoleEntity> getAll() {

        List<RoleEntity> listRole = new ArrayList<RoleEntity>();
        roleRepository.findAll().forEach(listRole::add);
        return listRole;
    }
	
	@Override
	public Page<RoleEntity> getAll(Pageable pageable) {
		Page<RoleEntity> profPage = roleRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}  
}