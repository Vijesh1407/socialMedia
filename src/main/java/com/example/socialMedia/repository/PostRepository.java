package com.example.socialMedia.repository;

import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    List<Post> findByUserOrderByCreatedAtDesc(User user);
    
    // Feed: Followed users' posts first (excluding own posts), then others' posts (excluding own)
    @Query("SELECT p FROM Post p LEFT JOIN Follow f " +
           "ON p.user.id = f.following.id AND f.follower.id = :userId " +
           "WHERE p.user.id != :userId " +
           "ORDER BY CASE WHEN f.id IS NOT NULL THEN 0 ELSE 1 END, p.createdAt DESC")
    List<Post> findAllPostsOrderedByFollowStatus(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Post p WHERE p.user.id IN " +
           "(SELECT f.following.id FROM Follow f WHERE f.follower.id = :userId) " +
           "AND p.user.id != :userId " +
           "ORDER BY p.createdAt DESC")
    List<Post> findPostsByFollowedUsers(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Post p JOIN p.likes l WHERE l.user.id = :userId ORDER BY l.createdAt DESC")
    List<Post> findLikedPostsByUser(@Param("userId") Long userId);
    
    @Query("SELECT sp.post FROM SavedPost sp WHERE sp.user.id = :userId ORDER BY sp.createdAt DESC")
    List<Post> findSavedPostsByUser(@Param("userId") Long userId);
}