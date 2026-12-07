package com.proxy.pay.helpers.mapper;

import java.util.Map;

import com.proxy.pay.entities.IndexedClass;


public interface EntityMapper<S extends IndexedClass, T extends IndexedClass> {
   // T map(S source, Map<Integer, Integer> mappingPlan);

    public default T map(S source, T target, Map<Integer, Integer> mappingPlan) {
        return applyMapping(source,target, mappingPlan);
    }

    default T applyMapping(S source, T target, Map<Integer, Integer> mappingPlan) {
        // Loop through each source-target field index in the mapping plan
        for (Map.Entry<Integer, Integer> entry : mappingPlan.entrySet()) {
            int sourceIndex = entry.getKey();
            int targetIndex = entry.getValue();

            // Set field values from source to target using reflection or direct field access
            // Assuming you have getter and setter methods like getField(int index) and setField(int index, Object value)
            Object value = source.getField(sourceIndex,true); // Get field from source based on index
            target.setField(targetIndex, value);         // Set field in target based on index
        }
        return target;
    }
    default T applyIdentity(S source, T target) {
        // Loop through each source-target field index in the mapping plan
        for (int i=0; i<source.getFieldsCount(); i++) {
          
            // Set field values from source to target using reflection or direct field access
            // Assuming you have getter and setter methods like getField(int index) and setField(int index, Object value)
            Object value = source.getField(i); // Get field from source based on index
            target.setField(i, value);         // Set field in target based on index
        }
        return target;
    }
}
