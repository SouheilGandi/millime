package com.proxy.pay.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.CommEntity;



public interface CommRepository extends JpaRepository<CommEntity,Long> {

}