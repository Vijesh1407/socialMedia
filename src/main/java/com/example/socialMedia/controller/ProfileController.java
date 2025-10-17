// ========================================
// ProfileController.java - COMPLETE WORKING CODE
// ========================================
package com.example.socialMedia.controller;

import com.example.socialMedia.model.User;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.service.UserService;
import com.example.socialMedia.service.PostService;
import com.example.socialMedia.service.FollowService;
import com.example.socialMedia.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private FollowService followService;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Post> userPosts = postService.getUserPosts(user);
        long followersCount = followService.getFollowersCount(user);
        long followingCount = followService.getFollowingCount(user);
        long unreadCount = notificationService.getUnreadCount(user);
        
        model.addAttribute("user", user);
        model.addAttribute("currentUser", user);
        model.addAttribute("posts", userPosts);
        model.addAttribute("followersCount", followersCount);
        model.addAttribute("followingCount", followingCount);
        model.addAttribute("isOwnProfile", true);
        model.addAttribute("unreadCount", unreadCount);
        
        return "profile";
    }
    
    @GetMapping("/profile/edit")
    public String showEditProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        return "edit-profile";
    }
    
    @PostMapping("/profile/upload-picture")
    public String uploadProfilePicture(@RequestParam("profilePicture") MultipartFile file,
                                      HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        if (file.isEmpty()) {
            return "redirect:/profile/edit?error=no_file";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            
            String uploadDir = "src/main/resources/static/uploads/avatars/";
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            if (user.getProfilePicture() != null && !user.getProfilePicture().isEmpty()) {
                String oldImagePath = "src/main/resources/static" + user.getProfilePicture();
                File oldImageFile = new File(oldImagePath);
                if (oldImageFile.exists()) {
                    oldImageFile.delete();
                }
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            
            Path filePath = Paths.get(uploadDir + filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            String imageUrl = "/uploads/avatars/" + filename;
            user.setProfilePicture(imageUrl);
            userService.updateProfile(user);
            
            return "redirect:/profile";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/profile/edit?error=upload_failed";
        }
    }
    
    @PostMapping("/profile/update-bio")
    public String updateBio(@RequestParam("bio") String bio, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            user.setBio(bio);
            userService.updateProfile(user);
            return "redirect:/profile";
        } catch (Exception e) {
            return "redirect:/profile/edit?error=update_failed";
        }
    }
    
    @GetMapping("/profile/liked-posts")
    public String showLikedPosts(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId).orElseThrow();
        List<Post> likedPosts = postService.getLikedPosts(userId);
        
        Map<Long, Boolean> likeStatusMap = new HashMap<>();
        for (Post post : likedPosts) {
            likeStatusMap.put(post.getId(), true);
        }
        
        model.addAttribute("user", user);
        model.addAttribute("posts", likedPosts);
        model.addAttribute("likeStatusMap", likeStatusMap);
        model.addAttribute("pageTitle", "Liked Posts");
        return "liked-posts";
    }
    
    @GetMapping("/profile/saved-posts")
    public String showSavedPosts(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId).orElseThrow();
        List<Post> savedPosts = postService.getSavedPosts(userId);
        
        Map<Long, Boolean> likeStatusMap = new HashMap<>();
        for (Post post : savedPosts) {
            boolean isLiked = postService.isLikedByUser(post, user);
            likeStatusMap.put(post.getId(), isLiked);
        }
        
        model.addAttribute("user", user);
        model.addAttribute("posts", savedPosts);
        model.addAttribute("likeStatusMap", likeStatusMap);
        model.addAttribute("pageTitle", "Saved Posts");
        return "saved-posts";
    }
    
    @GetMapping("/profile/{username}")
    public String showUserProfile(@PathVariable String username, 
                                  HttpSession session, 
                                  Model model) {
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Post> userPosts = postService.getUserPosts(user);
        long followersCount = followService.getFollowersCount(user);
        long followingCount = followService.getFollowingCount(user);
        
        User currentUser = userService.findById(currentUserId).orElseThrow();
        boolean isFollowing = followService.isFollowing(currentUser, user);
        long unreadCount = notificationService.getUnreadCount(currentUser);
        
        model.addAttribute("user", user);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("posts", userPosts);
        model.addAttribute("followersCount", followersCount);
        model.addAttribute("followingCount", followingCount);
        model.addAttribute("isFollowing", isFollowing);
        model.addAttribute("isOwnProfile", currentUserId.equals(user.getId()));
        model.addAttribute("unreadCount", unreadCount);
        
        return "profile";
    }
    
    @PostMapping("/follow/{userId}")
    public String followUser(@PathVariable Long userId, 
                            @RequestParam(required = false) String returnUrl,
                            HttpSession session) {
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return "redirect:/login";
        }
        
        if (currentUserId.equals(userId)) {
            return returnUrl != null ? "redirect:" + returnUrl : "redirect:/home";
        }
        
        try {
            User currentUser = userService.findById(currentUserId).orElseThrow();
            User userToFollow = userService.findById(userId).orElseThrow();
            
            followService.followUser(currentUser, userToFollow);
            
            if (returnUrl != null) {
                return "redirect:" + returnUrl;
            }
            return "redirect:/profile/" + userToFollow.getUsername();
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/home";
        }
    }
    
    @PostMapping("/unfollow/{userId}")
    public String unfollowUser(@PathVariable Long userId,
                              @RequestParam(required = false) String returnUrl,
                              HttpSession session) {
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return "redirect:/login";
        }
        
        try {
            User currentUser = userService.findById(currentUserId).orElseThrow();
            User userToUnfollow = userService.findById(userId).orElseThrow();
            
            followService.unfollowUser(currentUser, userToUnfollow);
            
            if (returnUrl != null) {
                return "redirect:" + returnUrl;
            }
            return "redirect:/profile/" + userToUnfollow.getUsername();
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/home";
        }
    }
}