package com.example.socialMedia.controller;

import com.example.socialMedia.model.User;
import com.example.socialMedia.service.UserService;
import com.example.socialMedia.service.FollowService;
import com.example.socialMedia.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/search")
public class SearchController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FollowService followService;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping
    public String searchUsers(@RequestParam(required = false, defaultValue = "") String query, 
                             HttpSession session, 
                             Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findById(userId).orElseThrow();
        long unreadCount = notificationService.getUnreadCount(currentUser);
        
        model.addAttribute("user", currentUser);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("query", query);
        
        // Only search if query is not empty
        if (query != null && !query.trim().isEmpty()) {
            List<User> users = userService.searchUsersEntity(query.trim());
            
            // Remove current user from results
            List<User> filteredUsers = new ArrayList<>();
            for (User user : users) {
                if (!user.getId().equals(userId)) {
                    filteredUsers.add(user);
                }
            }
            
            // Build follow status map
            Map<Long, Boolean> followStatusMap = new HashMap<>();
            for (User user : filteredUsers) {
                boolean isFollowing = followService.isFollowing(currentUser, user);
                followStatusMap.put(user.getId(), isFollowing);
            }
            
            model.addAttribute("users", filteredUsers);
            model.addAttribute("followStatusMap", followStatusMap);
        } else {
            model.addAttribute("users", new ArrayList<>());
            model.addAttribute("followStatusMap", new HashMap<>());
        }
        
        return "search";
    }
}