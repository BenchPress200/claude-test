package com.benchpress200.claudetest.repository;

import com.benchpress200.claudetest.domain.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@DisplayName("PostRepository 단위 테스트")
class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    @DisplayName("게시글 저장 성공 - save 후 id가 부여된다")
    void 게시글_저장_성공() {
        Post post = Post.of("제목", "내용", "작성자");

        Post savedPost = postRepository.save(post);

        assertThat(savedPost.getId()).isNotNull();
        assertThat(savedPost.getTitle()).isEqualTo("제목");
        assertThat(savedPost.getContent()).isEqualTo("내용");
        assertThat(savedPost.getAuthor()).isEqualTo("작성자");
    }

    @Test
    @DisplayName("id로 게시글 조회 성공 - 저장한 게시글과 필드가 일치한다")
    void id로_게시글_조회_성공() {
        Post savedPost = postRepository.save(Post.of("조회 제목", "조회 내용", "조회 작성자"));

        Optional<Post> found = postRepository.findById(savedPost.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("조회 제목");
        assertThat(found.get().getContent()).isEqualTo("조회 내용");
        assertThat(found.get().getAuthor()).isEqualTo("조회 작성자");
    }

    @Test
    @DisplayName("존재하지 않는 id로 조회 시 빈 Optional을 반환한다")
    void 존재하지_않는_id로_조회시_빈_Optional_반환() {
        Optional<Post> found = postRepository.findById(-1L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("게시글 전체 조회 - 저장한 게시글 수만큼 반환된다")
    void 게시글_전체_조회() {
        postRepository.save(Post.of("제목1", "내용1", "작성자1"));
        postRepository.save(Post.of("제목2", "내용2", "작성자2"));

        List<Post> posts = postRepository.findAll();

        assertThat(posts.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("게시글 삭제 성공 - deleteById 후 findById가 empty를 반환한다")
    void 게시글_삭제_성공() {
        Post savedPost = postRepository.save(Post.of("삭제 제목", "삭제 내용", "삭제 작성자"));
        Long id = savedPost.getId();

        postRepository.deleteById(id);

        assertThat(postRepository.findById(id)).isEmpty();
    }
}
