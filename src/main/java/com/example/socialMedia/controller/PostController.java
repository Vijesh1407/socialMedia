package com.example.socialMedia.controller;

import com.example.socialMedia.model.User;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.Comment;
import com.example.socialMedia.model.Like;
import com.example.socialMedia.service.PostService;
import com.example.socialMedia.service.UserService;
import com.example.socialMedia.service.NotificationService;
import com.example.socialMedia.service.FollowService; // Added FollowService
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/post")
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private FollowService followService; // Injected FollowService
    
    @GetMapping("/create")
    public String showCreatePostPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "create-post";
    }
    
    @PostMapping("/create")
    public String createPost(@RequestParam("image") MultipartFile file,
                            @RequestParam(value = "caption", defaultValue = "") String caption,
                            HttpSession session,
                            Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        if (file.isEmpty()) {
            User user = userService.findById(userId).orElseThrow();
            model.addAttribute("user", user);
            model.addAttribute("error", "Please select an image");
            return "create-post";
        }
        
        try {
            User user = userService.findById(userId).orElseThrow();
            
            String uploadDir = "src/main/resources/static/uploads/posts/";
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            
            Path filePath = Paths.get(uploadDir + filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            String imageUrl = "/uploads/posts/" + filename;
            postService.createPost(user, caption, imageUrl);
            
            return "redirect:/profile";
        } catch (IOException e) {
            e.printStackTrace();
            User user = userService.findById(userId).orElseThrow();
            model.addAttribute("user", user);
            model.addAttribute("error", "Failed to upload image: " + e.getMessage());
            return "create-post";
        }
    }
    
    @GetMapping("/{postId}")
    public String showPostDetails(@PathVariable Long postId, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findById(userId).orElseThrow();
        Post post = postService.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        
        List<Like> likes = postService.getPostLikes(post);
        List<Comment> comments = postService.getPostComments(post);
        boolean isLiked = postService.isLikedByUser(post, currentUser);
        boolean isSaved = postService.isSavedByUser(post, currentUser);
        long unreadCount = notificationService.getUnreadCount(currentUser);
        
        model.addAttribute("user", currentUser);
        model.addAttribute("post", post);
        model.addAttribute("likes", likes);
        model.addAttribute("comments", comments);
        model.addAttribute("isLiked", isLiked);
        model.addAttribute("isSaved", isSaved);
        model.addAttribute("unreadCount", unreadCount);
        
        return "post-details";
    }

    // NEW HANDLER: Show a dedicated page for post likes
    @GetMapping("/{postId}/likes")
    public String showPostLikes(@PathVariable Long postId, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findById(userId).orElseThrow();
        Post post = postService.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        
        List<Like> likes = postService.getPostLikes(post);
        
        // Prepare follow status map for liked users
        Map<Long, Boolean> followStatusMap = new HashMap<>();
        for (Like like : likes) {
            if (!like.getUser().getId().equals(currentUser.getId())) {
                boolean isFollowing = followService.isFollowing(currentUser, like.getUser());
                followStatusMap.put(like.getUser().getId(), isFollowing);
            } else {
                followStatusMap.put(like.getUser().getId(), false);
            }
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("post", post);
        model.addAttribute("likes", likes);
        model.addAttribute("followStatusMap", followStatusMap);
        
        return "post-likes";
    }

    // NEW HANDLER: Show a dedicated page for post comments
    @GetMapping("/{postId}/comments")
    public String showPostComments(@PathVariable Long postId, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        User currentUser = userService.findById(userId).orElseThrow();
        Post post = postService.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));

        List<Comment> comments = postService.getPostComments(post);
        
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        
        return "post-comments";
    }
    
    @PostMapping("/{postId}/comment/delete/{commentId}") // <-- Corrected path mapping
    public String deleteComment(@PathVariable Long postId, 
                                @PathVariable Long commentId,
                                @RequestParam(required = false) String returnUrl,
                                HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            postService.deleteComment(commentId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            // In a real application, you might add an error message to the model
        }

        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/post/" + postId + "/comments";
    }
    
    @PostMapping("/delete/{postId}")
    public String deletePost(@PathVariable Long postId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        try {
            Post post = postService.findById(postId).orElseThrow();
            
            if (!post.getUser().getId().equals(userId)) {
                return "redirect:/profile?error=unauthorized";
            }
            
            if (post.getImageUrl() != null && !post.getImageUrl().isEmpty()) {
                String imagePath = "src/main/resources/static" + post.getImageUrl();
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    imageFile.delete();
                }
            }
            
            postService.deletePost(postId);
            
            return "redirect:/profile";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/profile?error=delete_failed";
        }
    }
}
