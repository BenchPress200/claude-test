package com.benchpress200.claudetest.service;

import com.benchpress200.claudetest.domain.Post;
import com.benchpress200.claudetest.dto.PostCreateRequest;
import com.benchpress200.claudetest.dto.PostPageResponse;
import com.benchpress200.claudetest.dto.PostResponse;
import com.benchpress200.claudetest.dto.PostUpdateRequest;
import com.benchpress200.claudetest.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostService 단위 테스트")
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("게시글 생성 성공 - 정상 요청 시 저장된 게시글 응답을 반환한다")
    void 게시글_생성_성공() {
        // given
        PostCreateRequest request = new PostCreateRequest("테스트 제목", "테스트 내용", "작성자");

        Post savedPost = Post.of("테스트 제목", "테스트 내용", "작성자");
        // 리플렉션으로 id를 설정할 수 없으므로 save가 반환하는 Post를 stubbing
        given(postRepository.save(any(Post.class))).willReturn(savedPost);

        // when
        PostResponse response = postService.create(request);

        // then
        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("테스트 제목");
        assertThat(response.content()).isEqualTo("테스트 내용");
        assertThat(response.author()).isEqualTo("작성자");
    }

    @Test
    @DisplayName("게시글 생성 시 postRepository.save()가 정확히 한 번 호출된다")
    void 게시글_생성시_save_한번_호출() {
        // given
        PostCreateRequest request = new PostCreateRequest("제목", "내용", "작성자");
        Post savedPost = Post.of("제목", "내용", "작성자");
        given(postRepository.save(any(Post.class))).willReturn(savedPost);

        // when
        postService.create(request);

        // then
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    @DisplayName("게시글 생성 성공 - 반환된 PostResponse의 필드가 요청값과 일치한다")
    void 게시글_생성_응답_필드_일치() {
        // given
        String title = "Spring Boot 학습";
        String content = "Spring Boot를 배우고 있습니다.";
        String author = "홍길동";
        PostCreateRequest request = new PostCreateRequest(title, content, author);

        Post savedPost = Post.of(title, content, author);
        given(postRepository.save(any(Post.class))).willReturn(savedPost);

        // when
        PostResponse response = postService.create(request);

        // then
        assertThat(response.title()).isEqualTo(title);
        assertThat(response.content()).isEqualTo(content);
        assertThat(response.author()).isEqualTo(author);
    }

    @Test
    @DisplayName("게시글 생성 시 PostRepository.save()에 올바른 Post 엔티티가 전달된다")
    void 게시글_생성_시_올바른_엔티티_전달() {
        // given
        PostCreateRequest request = new PostCreateRequest("제목", "내용", "작성자");
        Post savedPost = Post.of("제목", "내용", "작성자");
        given(postRepository.save(any(Post.class))).willReturn(savedPost);

        // when
        postService.create(request);

        // then
        verify(postRepository).save(argThat(post ->
                post.getTitle().equals("제목") &&
                post.getContent().equals("내용") &&
                post.getAuthor().equals("작성자")
        ));
    }

    @Test
    @DisplayName("게시글 상세 조회 성공 - 존재하는 id로 조회 시 올바른 PostResponse를 반환한다")
    void 게시글_상세조회_성공() {
        // given
        Long id = 1L;
        Post post = Post.of("조회 제목", "조회 내용", "조회 작성자");
        given(postRepository.findById(id)).willReturn(Optional.of(post));

        // when
        PostResponse response = postService.getPost(id);

        // then
        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("조회 제목");
        assertThat(response.content()).isEqualTo("조회 내용");
        assertThat(response.author()).isEqualTo("조회 작성자");
    }

    @Test
    @DisplayName("게시글 상세 조회 시 postRepository.findById()가 정확히 한 번 호출된다")
    void 게시글_상세조회_findById_한번_호출() {
        // given
        Long id = 1L;
        Post post = Post.of("제목", "내용", "작성자");
        given(postRepository.findById(id)).willReturn(Optional.of(post));

        // when
        postService.getPost(id);

        // then
        verify(postRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("존재하지 않는 게시글 조회 시 ResponseStatusException(404)이 발생한다")
    void 존재하지_않는_게시글_조회시_예외_발생() {
        // given
        Long id = 999L;
        given(postRepository.findById(id)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.getPost(id))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("게시글 페이지 조회 성공 - 게시글 목록과 페이지 정보가 올바르게 반환된다")
    void 게시글_페이지_조회_성공() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        List<Post> posts = List.of(
                Post.of("제목1", "내용1", "작성자1"),
                Post.of("제목2", "내용2", "작성자2")
        );
        Page<Post> postPage = new PageImpl<>(posts, pageable, 2);
        given(postRepository.findAll(pageable)).willReturn(postPage);

        // when
        PostPageResponse response = postService.getPosts(pageable);

        // then
        assertThat(response).isNotNull();
        assertThat(response.content()).hasSize(2);
        assertThat(response.totalElements()).isEqualTo(2);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.page()).isEqualTo(0);
        assertThat(response.size()).isEqualTo(10);
    }

    @Test
    @DisplayName("게시글 페이지 조회 - 데이터가 없으면 빈 리스트와 totalElements=0을 반환한다")
    void 게시글_페이지_조회_빈_결과() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        given(postRepository.findAll(pageable)).willReturn(emptyPage);

        // when
        PostPageResponse response = postService.getPosts(pageable);

        // then
        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("게시글 페이지 조회 시 postRepository.findAll(Pageable)이 정확히 한 번 호출된다")
    void 게시글_페이지_조회_findAll_한번_호출() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(), pageable, 0);
        given(postRepository.findAll(pageable)).willReturn(postPage);

        // when
        postService.getPosts(pageable);

        // then
        verify(postRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("게시글 수정 성공 - 수정된 제목과 내용이 반영된 PostResponse를 반환한다")
    void 게시글_수정_성공() {
        // given
        Long id = 1L;
        Post post = Post.of("원래 제목", "원래 내용", "작성자");
        PostUpdateRequest request = new PostUpdateRequest("수정된 제목", "수정된 내용");
        given(postRepository.findById(id)).willReturn(Optional.of(post));

        // when
        PostResponse response = postService.updatePost(id, request);

        // then
        assertThat(response.title()).isEqualTo("수정된 제목");
        assertThat(response.content()).isEqualTo("수정된 내용");
        assertThat(response.author()).isEqualTo("작성자");
    }

    @Test
    @DisplayName("게시글 수정 시 postRepository.findById()가 정확히 한 번 호출된다")
    void 게시글_수정_findById_한번_호출() {
        // given
        Long id = 1L;
        Post post = Post.of("제목", "내용", "작성자");
        PostUpdateRequest request = new PostUpdateRequest("수정 제목", "수정 내용");
        given(postRepository.findById(id)).willReturn(Optional.of(post));

        // when
        postService.updatePost(id, request);

        // then
        verify(postRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("존재하지 않는 게시글 수정 시 ResponseStatusException(404)이 발생한다")
    void 존재하지_않는_게시글_수정시_예외_발생() {
        // given
        Long id = 999L;
        PostUpdateRequest request = new PostUpdateRequest("제목", "내용");
        given(postRepository.findById(id)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.updatePost(id, request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("게시글 삭제 성공 - postRepository.delete()가 정확히 한 번 호출된다")
    void 게시글_삭제_성공() {
        // given
        Long id = 1L;
        Post post = Post.of("제목", "내용", "작성자");
        given(postRepository.findById(id)).willReturn(Optional.of(post));

        // when
        postService.deletePost(id);

        // then
        verify(postRepository, times(1)).delete(post);
    }

    @Test
    @DisplayName("존재하지 않는 게시글 삭제 시 ResponseStatusException(404)이 발생한다")
    void 존재하지_않는_게시글_삭제시_예외_발생() {
        // given
        Long id = 999L;
        given(postRepository.findById(id)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.deletePost(id))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }
}
