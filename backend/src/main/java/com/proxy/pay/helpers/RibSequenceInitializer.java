package com.proxy.pay.helpers;

import com.proxy.pay.entities.RibSequence;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.RibSequenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RibSequenceInitializer {

    private final RibSequenceRepository ribSequenceRepository;
    private final CompteRepository compteRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initRibSequence() {
        // Ensure the counter row exists (without lock, safe at startup)
        if (ribSequenceRepository.count() == 0) {
            ribSequenceRepository.save(RibSequence.builder().sequenceValue(1L).build());
            log.info("Created rib_sequence row with initial value 1");
        }

        // Get the maximum sequence number already used in existing RIBs
        Long maxUsedSeq = compteRepository.getMaxRibSequence();
        if (maxUsedSeq != null && maxUsedSeq > 0) {
            // Use simple find (no lock needed at startup)
            RibSequence seq = ribSequenceRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException("RIB sequence not found"));

            if (seq.getSequenceValue() <= maxUsedSeq) {
                seq.setSequenceValue(maxUsedSeq + 1);
                ribSequenceRepository.save(seq);
                log.info("Updated rib_sequence to {} based on existing accounts", maxUsedSeq + 1);
            }
        }
    }
}