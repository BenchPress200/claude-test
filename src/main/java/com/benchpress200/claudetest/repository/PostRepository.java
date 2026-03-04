package com.benchpress200.claudetest.repository;

import com.benchpress200.claudetest.domain.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
