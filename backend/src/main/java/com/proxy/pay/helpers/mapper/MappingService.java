package com.proxy.pay.helpers.mapper;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.proxy.pay.entities.IndexedClass;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.ViremEntity;
import com.proxy.pay.entities.ViremHistEntity;

@Service
public class MappingService {

    public TransactionEntity mapVTEntity(ViremEntity source, TransactionEntity target, MappingSituation situation) {
        EntityMapper<ViremEntity, TransactionEntity> mapper = EntityMapperFactory.getVTMapper(situation);
        Map<Integer, Integer> mappingPlan = EntityMapperFactory.getMappingPlan(situation);
        return mapper.map(source, target, mappingPlan);
    }

///// V <=====> F
    public OrderedIndexedClass mapVFEntity(ViremEntity source, OrderedIndexedClass target, MappingSituation situation) {
        EntityMapper<ViremEntity, OrderedIndexedClass> mapper = EntityMapperFactory.getVFMapper(situation);
        Map<Integer, Integer> mappingPlan = EntityMapperFactory.getMappingPlan(situation);
        return mapper.map(source, target, mappingPlan);
    }
///// F <=====> V
    public ViremEntity mapFVEntity(OrderedIndexedClass source, ViremEntity target, MappingSituation situation) {
        EntityMapper<OrderedIndexedClass, ViremEntity> mapper = EntityMapperFactory.getFVMapper(situation);
        Map<Integer, Integer> mappingPlan = EntityMapperFactory.getMappingPlan(situation);

        return mapper.map(source, target, ReverseMap (mappingPlan));
    }


    public IndexedClass mapIdentity(ViremEntity source, ViremHistEntity target) {
        EntityMapper<IndexedClass, IndexedClass> mapper = new IdentityMapper();
        return mapper.applyIdentity(source, target);
    }

    Map<Integer, Integer> ReverseMap(Map<Integer, Integer> originalMap) {

        // Create a new map to store the reversed key-value pairs
        Map<Integer, Integer> reversedMap = new HashMap<>();

        // Iterate over the original map and swap keys and values
        for (Map.Entry<Integer, Integer> entry : originalMap.entrySet()) {
            reversedMap.put(entry.getValue(), entry.getKey());
        }

        // Print the reversed map
        return reversedMap;
    }

}
