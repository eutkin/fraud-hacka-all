package com.example.admin_back.repository;

import com.example.admin_back.entity.RuleHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RuleHistoryRepository extends JpaRepository<RuleHistoryEntity, UUID> {
    List<RuleHistoryEntity> findByRuleIdOrderByUpdatedAtDesc(UUID ruleId);
    List<RuleHistoryEntity> findByRuleNumberOrderByUpdatedAtDesc(Integer ruleNumber);
}
