package com.example.socialMedia.repository;

import com.example.socialMedia.model.Notification;
import com.example.socialMedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    long countByUserAndIsRead(User user, boolean isRead);
    List<Notification> findTop10ByUserOrderByCreatedAtDesc(User user);
}