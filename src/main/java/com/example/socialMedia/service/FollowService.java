package com.example.socialMedia.service;

import com.example.socialMedia.model.Follow;
import com.example.socialMedia.model.User;
import com.example.socialMedia.repository.FollowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FollowService {
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public void followUser(User follower, User following) {
        if (!followRepository.existsByFollowerAndFollowing(follower, following)) {
            Follow follow = new Follow();
            follow.setFollower(follower);
            follow.setFollowing(following);
            follow.setCreatedAt(LocalDateTime.now());
            followRepository.save(follow);
            
            // Create notification
            notificationService.createFollowNotification(follower, following);
        }
    }
    
    @Transactional
    public void unfollowUser(User follower, User following) {
        followRepository.findByFollowerAndFollowing(follower, following)
            .ifPresent(followRepository::delete);
    }
    
    public boolean isFollowing(User follower, User following) {
        return followRepository.existsByFollowerAndFollowing(follower, following);
    }
    
    public long getFollowersCount(User user) {
        return followRepository.countByFollowing(user);
    }
    
    public long getFollowingCount(User user) {
        return followRepository.countByFollower(user);
    }
    
    public List<User> getFollowers(User user) {
        return followRepository.findByFollowing(user).stream()
            .map(Follow::getFollower)
            .collect(Collectors.toList());
    }
    
    public List<User> getFollowing(User user) {
        return followRepository.findByFollower(user).stream()
            .map(Follow::getFollowing)
            .collect(Collectors.toList());
    }
}
