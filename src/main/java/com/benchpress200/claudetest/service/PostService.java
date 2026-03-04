package com.benchpress200.claudetest.service;

import com.benchpress200.claudetest.domain.Post;
import com.benchpress200.claudetest.dto.PostCreateRequest;
import com.benchpress200.claudetest.dto.PostPageResponse;
import com.benchpress200.claudetest.dto.PostResponse;
import com.benchpress200.claudetest.dto.PostUpdateRequest;
import com.benchpress200.claudetest.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;

    @Transactional
    public PostResponse create(PostCreateRequest request) {
        Post post = Post.of(request.title(), request.content(), request.author());
        Post savedPost = postRepository.save(post);
        return PostResponse.from(savedPost);
    }

    public PostResponse getPost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        return PostResponse.from(post);
    }

    public PostPageResponse getPosts(Pageable pageable) {
        Page<PostResponse> postPage = postRepository.findAll(pageable)
                .map(PostResponse::from);
        return PostPageResponse.from(postPage);
    }

    @Transactional
    public PostResponse updatePost(Long id, PostUpdateRequest request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        post.update(request.title(), request.content());
        return PostResponse.from(post);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        postRepository.delete(post);
    }
}
