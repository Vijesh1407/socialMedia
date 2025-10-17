package com.example.socialMedia.service;

import com.example.socialMedia.model.Notification;
import com.example.socialMedia.model.User;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Transactional
    public void createLikeNotification(User actor, Post post) {
        // Don't notify if user likes their own post
        if (actor.getId().equals(post.getUser().getId())) {
            return;
        }
        
        Notification notification = new Notification();
        notification.setUser(post.getUser());
        notification.setActor(actor);
        notification.setPost(post);
        notification.setType("LIKE");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createCommentNotification(User actor, Post post) {
        // Don't notify if user comments on their own post
        if (actor.getId().equals(post.getUser().getId())) {
            return;
        }
        
        Notification notification = new Notification();
        notification.setUser(post.getUser());
        notification.setActor(actor);
        notification.setPost(post);
        notification.setType("COMMENT");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createFollowNotification(User actor, User targetUser) {
        Notification notification = new Notification();
        notification.setUser(targetUser);
        notification.setActor(actor);
        notification.setType("FOLLOW");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
    
    public List<Notification> getRecentNotifications(User user) {
        return notificationRepository.findTop10ByUserOrderByCreatedAtDesc(user);
    }
    
    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndIsRead(user, false);
    }
    
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
        for (Notification notification : notifications) {
            notification.setRead(true);
        }
        notificationRepository.saveAll(notifications);
    }

    // NEW METHOD: Delete a notification
    @Transactional
    public void deleteNotification(Long notificationId, Long currentUserId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            // Only allow the recipient to delete the notification
            if (notification.getUser().getId().equals(currentUserId)) {
                notificationRepository.delete(notification);
            } else {
                throw new SecurityException("User is not authorized to delete this notification.");
            }
        }
    }
}