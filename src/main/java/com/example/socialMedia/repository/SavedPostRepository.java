package com.example.socialMedia.repository;

import com.example.socialMedia.model.SavedPost;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SavedPostRepository extends JpaRepository<SavedPost, Long> {
    Optional<SavedPost> findByPostAndUser(Post post, User user);
    boolean existsByPostAndUser(Post post, User user);
}