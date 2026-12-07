package com.proxy.pay.helpers;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.PalierEntity;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.repositories.PalierRepository;

import lombok.Data;

@Service
@Data
public class IntervalManager {

    private List<PalierEntity> intervals;

    private PalierRepository palierRepository;

    @Autowired
    private ComRepository comRepository;

    public IntervalManager() {
        intervals = new ArrayList<>();
    }
    public IntervalManager(List<PalierEntity> intervals,PalierRepository palierRepository) {
        this.intervals = intervals;
        this.palierRepository=palierRepository;
    }

    public List<PalierEntity> getIntervals() {
        return intervals;
    }

    public PalierEntity getInterval(int index) {
        return intervals.get(index);
    }






    @Transactional
    public PalierEntity checkIntervals(PalierEntity interval) {

        List<PalierEntity> intervals = new ArrayList<>();
        ComEntity com =interval.getCom();
        intervals= palierRepository.findByComOrderByComPalierNo(interval.getCom());

       
        System.out.println( intervals.get(  intervals.size()-1));

        PalierEntity retPalier=null,lastPalier = intervals.get(  intervals.size()-1);
        BigDecimal typeOpMontMaxAutorise=com.getTypeOp().getTypeOpMontMaxAutorise();

        if ( typeOpMontMaxAutorise.compareTo( lastPalier.getComPalierBorneSup() ) >0 ){

        PalierEntity newInterval=PalierEntity.builder()
        .comPalierBorneInf(lastPalier.getComPalierBorneSup().add( BigDecimal.valueOf(1L)))
        .comPalierBorneSup(typeOpMontMaxAutorise)
        .comPalierCoefDirect(lastPalier.getComPalierCoefDirect())
        .comPalierConstante(lastPalier.getComPalierConstante())
        .comPalierNo(lastPalier.getComPalierNo()+1)
        .build();

        retPalier=palierRepository.save(newInterval);
        retPalier.setCom(com);


        }
        return retPalier;



    }

    @Transactional
    public PalierEntity addInterval(PalierEntity interval) {
        // remove overlapping intervals
        List<PalierEntity> toRemove = new ArrayList<>();
        ComEntity com =null;
        // for (PalierEntity existingInterval : intervals) {
        //     if (existingInterval.intersects(interval) && interval.getComPalierId() != existingInterval.getComPalierId()) {
        //         toRemove.add(existingInterval);
        //     }
        // }
        System.out.println("Removing : "+toRemove);
        List <Long> ids = toRemove.stream().map(e->e.getComPalierId()).collect( Collectors.toList());
        palierRepository.deletePalierByIds(ids );
        intervals.removeAll(toRemove);

        //intervals.add(interval);
        palierRepository.save(interval);

        // fill the gap
       //Collections.sort(intervals);
       PalierEntity retPalier=null;
        for (int i = 1; i < intervals.size(); i++) {
            System.out.println("i== "+i);

            PalierEntity previousInterval = intervals.get(i - 1);
            PalierEntity currentInterval = intervals.get(i);
            double gap = Math.floor((currentInterval.getComPalierBorneInf().floatValue() - previousInterval.getComPalierBorneSup().floatValue())*1000) / 1000;
            //System.out.println(previousInterval);
            if (gap > 0) {
                if (gap < 0.001) {
                    previousInterval.setComPalierBorneSup(currentInterval.getComPalierBorneSup());
                    intervals.remove(i);

                    System.out.println("i=="+i+"  removed, gap is == "+gap);  
                    //i--;
                } else {

                    
                double newComPalierBorneInf=previousInterval.getComPalierBorneSup().floatValue() + 0.001;
                double newComPalierBorneSup=currentInterval.getComPalierBorneInf().floatValue() - 0.001;
                if (Math.floor((newComPalierBorneSup-newComPalierBorneInf)*1000)/1000>0.001) {
                    com = comRepository.getById(interval.getCom().getComId());
                    PalierEntity newInterval=PalierEntity.builder().comPalierBorneInf( BigDecimal.valueOf (newComPalierBorneInf))
                                                                   .comPalierBorneSup( BigDecimal.valueOf(newComPalierBorneSup)  )
                                                                   .comPalierCoefDirect(previousInterval.getComPalierCoefDirect())
                                                                   .comPalierConstante(previousInterval.getComPalierConstante())
                                                                   .comPalierNo(previousInterval.getComPalierNo()+1)
                                                                  // .com(interval.getCom())
                                                                   .build();

                    //interval.getCom().getPaliers().add(newInterval);                                                                   
                    intervals.add(i, newInterval);
                    retPalier=palierRepository.save(newInterval);
                    retPalier.setCom(com);
                }
                break;

                }
            }
            
        }
       updateNoPaliersOf(com);

        // if (retPalier != null)
        // retPalier.setCom(interval.getCom());
        return retPalier;
    }
    void updateNoPaliersOf(ComEntity com){
        List<PalierEntity> paliers = null;
        paliers= palierRepository.findByComOrderByComPalierNo(com);

        Collections.sort(paliers, (p1, p2) -> {
            return p2.getComPalierBorneInf().compareTo ( p1.getComPalierBorneInf())> 0 ?-1:1;
        });

        for (int i = 0; i < paliers.size(); i++) {
            paliers.get(i).setComPalierNo(i+1);
            palierRepository.save(paliers.get(i));
        }        
    }
    @Override
    public String toString() {
        return intervals.stream().map(ii->ii.toString())
                                 .reduce("", (a, b) -> a + b);
     
    }

    @Transactional
    public PalierEntity updateInterval(PalierEntity interval) {

       final PalierEntity pa=interval;
       PalierEntity nextInterval=null;
       PalierEntity old=null;


       old=intervals.stream().filter(i -> i.getComPalierId()==pa.getComPalierId())
                                            .findFirst()
                                            .get();
                                            
        BigDecimal oldbornesup =old.getComPalierBorneSup();                                            
                                            
       interval=palierRepository.save(interval);
       int i=intervals.indexOf(interval);
       if (interval.getComPalierBorneSup().compareTo(oldbornesup) !=0 && i < intervals.size()-1 ){
        
        nextInterval = intervals.get(i + 1);
        nextInterval.setComPalierBorneInf(interval.getComPalierBorneSup().add( BigDecimal.valueOf(1 )));
       }          
        return interval;
    }

    
}
