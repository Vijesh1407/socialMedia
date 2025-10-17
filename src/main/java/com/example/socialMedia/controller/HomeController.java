package com.example.socialMedia.controller;

import com.example.socialMedia.model.User;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.Notification;
import com.example.socialMedia.service.UserService;
import com.example.socialMedia.service.PostService;
import com.example.socialMedia.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/home")
    public String showHomePage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Post> posts = postService.getPostsByFollowedUsers(userId);
        
        Map<Long, Boolean> likeStatusMap = new HashMap<>();
        Map<Long, Boolean> saveStatusMap = new HashMap<>();
        for (Post post : posts) {
            boolean isLiked = postService.isLikedByUser(post, user);
            boolean isSaved = postService.isSavedByUser(post, user);
            likeStatusMap.put(post.getId(), isLiked);
            saveStatusMap.put(post.getId(), isSaved);
        }
        
        long unreadCount = notificationService.getUnreadCount(user);
        
        model.addAttribute("user", user);
        model.addAttribute("posts", posts);
        model.addAttribute("likeStatusMap", likeStatusMap);
        model.addAttribute("saveStatusMap", saveStatusMap);
        model.addAttribute("unreadCount", unreadCount);
        return "home";
    }
    
    @GetMapping("/notifications")
    public String showNotifications(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId).orElseThrow();
        List<Notification> notifications = notificationService.getRecentNotifications(user);
        long unreadCount = notificationService.getUnreadCount(user);
        
        notificationService.markAllAsRead(user);
        
        model.addAttribute("user", user);
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        return "notifications";
    }

    // NEW ENDPOINT: Delete a notification
    @PostMapping("/notification/delete/{notificationId}")
    public String deleteNotification(@PathVariable Long notificationId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            notificationService.deleteNotification(notificationId, userId);
            return "redirect:/notifications";
        } catch (SecurityException e) {
            // Log or handle unauthorized deletion attempt
            e.printStackTrace();
            return "redirect:/notifications?error=unauthorized";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/notifications?error=delete_failed";
        }
    }
    
    @PostMapping("/post/{postId}/like")
    public String likePost(@PathVariable Long postId, 
                          @RequestParam(required = false) String returnUrl,
                          HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            Post post = postService.findById(postId).orElseThrow();
            
            if (postService.isLikedByUser(post, user)) {
                postService.unlikePost(post, user);
            } else {
                postService.likePost(post, user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/home";
    }
    
    @PostMapping("/post/{postId}/save")
    public String savePost(@PathVariable Long postId,
                          @RequestParam(required = false) String returnUrl,
                          HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            postService.toggleSavePost(postId, user);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/home";
    }
    
    @PostMapping("/post/{postId}/comment")
    public String postComment(@PathVariable Long postId, 
                             @RequestParam String content,
                             @RequestParam(required = false) String returnUrl,
                             HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            Post post = postService.findById(postId).orElseThrow();
            postService.addComment(post, user, content);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/home";
    }
}
