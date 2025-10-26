package com.example.admin_back.repository;

import com.example.admin_back.entity.RuleEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleRepository extends JpaRepository<RuleEntity, UUID> {
    @Query(value = "SELECT MAX(r.number) FROM RuleEntity r")
    Optional<Integer> findMaxNumber();

    @Modifying
    @Query("UPDATE RuleEntity r SET r.priority = r.priority + 1 WHERE r.priority >= :priority")
    void incrementPriorityFrom(@Param("priority") Integer priority);

    List<RuleEntity> findByIsActiveTrue(Sort sort);

    List<RuleEntity> findByIsActive(Boolean isActive, Sort sort);
}