package com.example.admin_back.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "correlation")
@AllArgsConstructor
@NoArgsConstructor
public class CorrelationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Version
    private Long version; // Добавляем поле для оптимистичной блокировки

    @Column(nullable = false)
    private String name;

    @Column(name = "calculation_function", nullable = false)
    private String calculationFunction;

    @Column(name = "corr_attribute", nullable = false)
    private String corrAttribute;

    @Column(name = "time_window_seconds")
    private Integer timeWindowSeconds;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private AbstractConditionEntity historyFilter;
}