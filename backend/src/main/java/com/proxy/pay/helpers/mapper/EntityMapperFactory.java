package com.proxy.pay.helpers.mapper;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.ViremEntity;

public class EntityMapperFactory {
    private static final Map<Integer, Integer> SITUATION_ONE_PLAN = new LinkedHashMap<>();
    private static final Map<Integer, Integer> SITUATION_TWO_PLAN = new LinkedHashMap<>();
    private static final Map<Integer, Integer> SITUATION_THREE_PLAN = new LinkedHashMap<>();
    private static final Map<Integer, Integer> SITUATION_FOUR_PLAN = new LinkedHashMap<>();

    private static final Map<Integer, Integer> SITUATION_VIREM_2_FILE_PLAN= new LinkedHashMap<>();

    
    private static final Map<Integer, Integer> SITUATION_VIREM_2_FILE_PLAN_SENS_1= new LinkedHashMap<>();



    static {
       // SITUATION_ONE_PLAN.put(14, 05); //transDate
        SITUATION_ONE_PLAN.put(5, 12);
        SITUATION_ONE_PLAN.put(15, 07);
        SITUATION_ONE_PLAN.put(16, 28);
        SITUATION_ONE_PLAN.put(6, 31);
        SITUATION_ONE_PLAN.put(6, 35);
        SITUATION_ONE_PLAN.put(11, 33);
        SITUATION_ONE_PLAN.put(12, 34);
        SITUATION_ONE_PLAN.put(23, 44);
        SITUATION_ONE_PLAN.put(21, 52);
        SITUATION_ONE_PLAN.put(22, 54);
        SITUATION_ONE_PLAN.put(18, 66);
        SITUATION_ONE_PLAN.put(19, 82);
        SITUATION_ONE_PLAN.put(20, 86);
        SITUATION_ONE_PLAN.put(10, 89);
        SITUATION_ONE_PLAN.put(25, 93);
        SITUATION_ONE_PLAN.put(27, 98);
        SITUATION_ONE_PLAN.put(30, 101);
                
        SITUATION_VIREM_2_FILE_PLAN.put(6,  12);
        SITUATION_VIREM_2_FILE_PLAN.put(12,  2);
        SITUATION_VIREM_2_FILE_PLAN.put(14,	6);
        SITUATION_VIREM_2_FILE_PLAN.put(15,	4);
        SITUATION_VIREM_2_FILE_PLAN.put(16,	13);
        SITUATION_VIREM_2_FILE_PLAN.put(17,	14);
        SITUATION_VIREM_2_FILE_PLAN.put(18,	15);
        SITUATION_VIREM_2_FILE_PLAN.put(19,	17);
        SITUATION_VIREM_2_FILE_PLAN.put(20,	18);
        SITUATION_VIREM_2_FILE_PLAN.put(21,	11);
        SITUATION_VIREM_2_FILE_PLAN.put(22,	9);
        SITUATION_VIREM_2_FILE_PLAN.put(23,	22);


    }

    public static EntityMapper<ViremEntity, TransactionEntity> getVTMapper(MappingSituation situation) {
        switch (situation) {
            case SITUATION_ONE:
                return new SituationOneMapper();
            // case SITUATION_TWO:
            // return new SituationTwoMapper();
            // case SITUATION_THREE:
            // return new SituationThreeMapper();
            // case SITUATION_FOUR:
            // return new SituationFourMapper();         
            default:
                throw new IllegalArgumentException("Unknown mapping situation: " + situation);
        }
    }
    public static EntityMapper<ViremEntity, OrderedIndexedClass> getVFMapper(MappingSituation situation) {
        switch (situation) {

            case SITUATION_VIREM_2_FILE:
                return new SituationVirem2FileMapper();
    
            default:
                throw new IllegalArgumentException("Unknown mapping situation: " + situation);
        }
    }

    public static EntityMapper<OrderedIndexedClass,ViremEntity > getFVMapper(MappingSituation situation) {
        switch (situation) {

            case SITUATION_FILE_2_VIREM:
                return new SituationFile2ViremMapper();
    
            default:
                throw new IllegalArgumentException("Unknown mapping situation: " + situation);
        }
    }

    public static Map<Integer, Integer> getMappingPlan(MappingSituation situation) {
        switch (situation) {
            case SITUATION_ONE:
                return SITUATION_ONE_PLAN;
            case SITUATION_TWO:
                return SITUATION_TWO_PLAN;
            case SITUATION_THREE:
                return SITUATION_THREE_PLAN;
            case SITUATION_FOUR:
                return SITUATION_FOUR_PLAN;

            case SITUATION_FILE_2_VIREM:
                return SITUATION_VIREM_2_FILE_PLAN;

            case SITUATION_VIREM_2_FILE:
                return SITUATION_VIREM_2_FILE_PLAN;

                


            default:
                throw new IllegalArgumentException("Unknown mapping situation: " + situation);
        }
    }
}
