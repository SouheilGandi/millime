package com.proxy.pay.helpers.mapper;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import com.proxy.pay.entities.ViremPermEntity;
import com.proxy.pay.models.ViremPermModel;

public class ViremPermMapper {

    // Convert ViremPermModel to ViremPermEntity
    public static ViremPermEntity toEntity(ViremPermModel model) {
        if (model == null) {
            return null;
        }

        return ViremPermEntity.builder()
                .viremPermId(model.getViremPermId())
                .viremPermNo(model.getViremPermNo())
                .viremPermCanal(model.getViremPermCanal())

                .viremPermDoRib(model.getViremPermDoRib())
                .viremPermDoNom(model.getViremPermDoNom())
                .viremPermDoPrenom(model.getViremPermDoPrenom())
                .viremPermBenRib(model.getViremPermBenRib())
                .viremPermBenNom(model.getViremPermBenNom())
                .viremPermBenPrenom(model.getViremPermBenPrenom())

                .viremPermMont(model.getViremPermMont())                
                .deviseCodeNum(model.getDeviseCodeNum())
                
                .viremPermDateDeb(LocalDateTime.parse(model.getViremPermDateDeb()).toLocalDate() )
                .viremPermDateFin(LocalDateTime.parse(model.getViremPermDateFin()).toLocalDate() )
                .viremPermPeriodicite(model.getViremPermPeriodicite())

                .sysUser(model.getSysUser())
                .sysAction(model.getSysAction())
                .sysAdresseIp(model.getSysAdresseIp())
                .sysDate(model.getSysDate())
                .build();
    }

    // Convert ViremPermEntity to ViremPermModel
    public static ViremPermModel toModel(ViremPermEntity entity) {
        if (entity == null) {
            return null;
        }

        return ViremPermModel.builder()
                .viremPermId(entity.getViremPermId())
                .viremPermNo(entity.getViremPermNo())
                .viremPermDoRib(entity.getViremPermDoRib())
                .viremPermDoNom(entity.getViremPermDoNom())
                .viremPermDoPrenom(entity.getViremPermDoPrenom())
                .viremPermBenRib(entity.getViremPermBenRib())
                .viremPermBenNom(entity.getViremPermBenNom())
                .viremPermBenPrenom(entity.getViremPermBenPrenom())
                .viremPermMont(entity.getViremPermMont())
                .deviseCodeNum(entity.getDeviseCodeNum())
                .viremPermDateDeb(entity.getViremPermDateDeb().toString())
                .viremPermDateFin(entity.getViremPermDateFin().toString())
                .viremPermPeriodicite(entity.getViremPermPeriodicite())
                .sysUser(entity.getSysUser())
                .sysAction(entity.getSysAction())
                .sysAdresseIp(entity.getSysAdresseIp())
                .sysDate(entity.getSysDate())
                .build();
    }
}
