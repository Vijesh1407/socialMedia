package com.example.socialMedia.repository;

import com.example.socialMedia.model.Like;
import com.example.socialMedia.model.Post;
import com.example.socialMedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByPostAndUser(Post post, User user);
    boolean existsByPostAndUser(Post post, User user);
    long countByPost(Post post);
    List<Like> findByPostOrderByCreatedAtDesc(Post post);
}