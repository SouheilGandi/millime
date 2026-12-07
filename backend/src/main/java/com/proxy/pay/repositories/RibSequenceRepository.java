package com.proxy.pay.repositories;

import com.proxy.pay.entities.RibSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RibSequenceRepository extends JpaRepository<RibSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RibSequence r WHERE r.id = 1")
    RibSequence findForUpdate();
}