package com.proxy.pay.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "rib_sequence")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RibSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sequence_value", nullable = false)
    private Long sequenceValue;
}