package com.example.socialMedia.service;

import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.User;
import com.example.socialMedia.model.Like;
import com.example.socialMedia.model.Comment;
import com.example.socialMedia.model.SavedPost;
import com.example.socialMedia.repository.PostRepository;
import com.example.socialMedia.repository.LikeRepository;
import com.example.socialMedia.repository.CommentRepository;
import com.example.socialMedia.repository.SavedPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private LikeRepository likeRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private SavedPostRepository savedPostRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public Post createPost(User user, String caption, String imageUrl) {
        Post post = new Post();
        post.setUser(user);
        post.setCaption(caption);
        post.setImageUrl(imageUrl);
        post.setCreatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }
    
    @Transactional
    public void deletePost(Long postId) {
        postRepository.deleteById(postId);
    }
    
    public List<Post> getPostsByFollowedUsers(Long userId) {
        return postRepository.findAllPostsOrderedByFollowStatus(userId);
    }
    
    public List<Post> getUserPosts(User user) {
        return postRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Post> getLikedPosts(Long userId) {
        return postRepository.findLikedPostsByUser(userId);
    }
    
    public List<Post> getSavedPosts(Long userId) {
        return postRepository.findSavedPostsByUser(userId);
    }
    
    public Optional<Post> findById(Long postId) {
        return postRepository.findById(postId);
    }

    public Optional<Comment> findCommentById(Long commentId) {
        return commentRepository.findById(commentId);
    }
    
    public List<Like> getPostLikes(Post post) {
        return likeRepository.findByPostOrderByCreatedAtDesc(post);
    }
    
    public List<Comment> getPostComments(Post post) {
        return commentRepository.findByPostOrderByCreatedAtDesc(post);
    }
    
    @Transactional
    public void likePost(Post post, User user) {
        if (!likeRepository.existsByPostAndUser(post, user)) {
            Like like = new Like();
            like.setPost(post);
            like.setUser(user);
            like.setCreatedAt(LocalDateTime.now());
            likeRepository.save(like);
            
            notificationService.createLikeNotification(user, post);
        }
    }
    
    @Transactional
    public void unlikePost(Post post, User user) {
        likeRepository.findByPostAndUser(post, user)
            .ifPresent(likeRepository::delete);
    }
    
    public long getLikeCount(Post post) {
        return likeRepository.countByPost(post);
    }
    
    public boolean isLikedByUser(Post post, User user) {
        return likeRepository.existsByPostAndUser(post, user);
    }
    
    public boolean isSavedByUser(Post post, User user) {
        return savedPostRepository.existsByPostAndUser(post, user);
    }
    
    @Transactional
    public void toggleSavePost(Long postId, User user) {
        Post post = postRepository.findById(postId).orElseThrow();
        
        Optional<SavedPost> existingSave = savedPostRepository.findByPostAndUser(post, user);
        if (existingSave.isPresent()) {
            savedPostRepository.delete(existingSave.get());
        } else {
            SavedPost savedPost = new SavedPost();
            savedPost.setPost(post);
            savedPost.setUser(user);
            savedPost.setCreatedAt(LocalDateTime.now());
            savedPostRepository.save(savedPost);
        }
    }
    
    @Transactional
    public Comment addComment(Post post, User user, String content) {
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());
        Comment savedComment = commentRepository.save(comment);
        
        notificationService.createCommentNotification(user, post);
        
        return savedComment;
    }

    // NEW METHOD: Delete a comment
    @Transactional
    public void deleteComment(Long commentId, Long currentUserId) {
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isPresent()) {
            Comment comment = commentOpt.get();
            // Allow deletion if the user is the comment owner OR the post owner
            Long postOwnerId = comment.getPost().getUser().getId();

            if (comment.getUser().getId().equals(currentUserId) || postOwnerId.equals(currentUserId)) {
                commentRepository.delete(comment);
            } else {
                throw new SecurityException("User is not authorized to delete this comment.");
            }
        } else {
            throw new RuntimeException("Comment not found.");
        }
    }
}
