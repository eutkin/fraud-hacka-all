package com.example.admin_back.repository;

import com.example.admin_back.dto.NotificationChannel;
import com.example.admin_back.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {

    List<NotificationEntity> findAllByChannel(NotificationChannel channel);


}
