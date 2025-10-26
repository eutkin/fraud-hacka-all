package com.example.admin_back.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@Entity
@Table(name = "correlation_function")
@AllArgsConstructor
@NoArgsConstructor
public class CorrelationFunctionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name; // "COUNT", "SUM", "AVG", "MAX", "MIN"
}