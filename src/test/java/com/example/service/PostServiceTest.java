package com.example.service;

import com.example.entity.Post;
import com.example.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    private Post testPost;

    @BeforeEach
    void setUp() {
        testPost = new Post();
        testPost.setId(1L);
        testPost.setTitle("テスト投稿");
        testPost.setAuthor("テストユーザー");
        testPost.setContent("これはテスト投稿の内容です。");
        testPost.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void getAllPosts_正常に全投稿を取得() {
        // Given
        List<Post> expectedPosts = Arrays.asList(testPost);
        when(postRepository.findAllByOrderByCreatedAtDesc()).thenReturn(expectedPosts);

        // When
        List<Post> actualPosts = postService.getAllPosts();

        // Then
        assertEquals(expectedPosts.size(), actualPosts.size());
        assertEquals(expectedPosts.get(0).getTitle(), actualPosts.get(0).getTitle());
        verify(postRepository, times(1)).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void getPostById_存在する投稿を取得() {
        // Given
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        // When
        Optional<Post> result = postService.getPostById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testPost.getTitle(), result.get().getTitle());
        verify(postRepository, times(1)).findById(1L);
    }

    @Test
    void getPostById_存在しない投稿() {
        // Given
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Post> result = postService.getPostById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(postRepository, times(1)).findById(999L);
    }

    @Test
    void createPost_新しい投稿を作成() {
        // Given
        Post newPost = new Post();
        newPost.setTitle("新しい投稿");
        newPost.setAuthor("新しいユーザー");
        newPost.setContent("新しい内容");

        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        Post result = postService.createPost(newPost);

        // Then
        assertNotNull(result);
        assertEquals(testPost.getId(), result.getId());
        verify(postRepository, times(1)).save(newPost);
    }

    @Test
    void updatePost_存在する投稿を更新() {
        // Given
        Post updatedPost = new Post();
        updatedPost.setTitle("更新されたタイトル");
        updatedPost.setAuthor("更新されたユーザー");
        updatedPost.setContent("更新された内容");

        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        Post result = postService.updatePost(1L, updatedPost);

        // Then
        assertNotNull(result);
        verify(postRepository, times(1)).findById(1L);
        verify(postRepository, times(1)).save(testPost);
    }

    @Test
    void updatePost_存在しない投稿で例外発生() {
        // Given
        Post updatedPost = new Post();
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> postService.updatePost(999L, updatedPost));
        
        assertTrue(exception.getMessage().contains("投稿が見つかりません"));
        verify(postRepository, times(1)).findById(999L);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void deletePost_存在する投稿を削除() {
        // Given
        when(postRepository.existsById(1L)).thenReturn(true);

        // When
        postService.deletePost(1L);

        // Then
        verify(postRepository, times(1)).existsById(1L);
        verify(postRepository, times(1)).deleteById(1L);
    }

    @Test
    void deletePost_存在しない投稿で例外発生() {
        // Given
        when(postRepository.existsById(999L)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> postService.deletePost(999L));
        
        assertTrue(exception.getMessage().contains("投稿が見つかりません"));
        verify(postRepository, times(1)).existsById(999L);
        verify(postRepository, never()).deleteById(anyLong());
    }

    @Test
    void searchByTitle_タイトルで検索() {
        // Given
        List<Post> expectedPosts = Arrays.asList(testPost);
        when(postRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc("テスト"))
            .thenReturn(expectedPosts);

        // When
        List<Post> result = postService.searchByTitle("テスト");

        // Then
        assertEquals(expectedPosts.size(), result.size());
        verify(postRepository, times(1))
            .findByTitleContainingIgnoreCaseOrderByCreatedAtDesc("テスト");
    }

    @Test
    void searchByAuthor_投稿者で検索() {
        // Given
        List<Post> expectedPosts = Arrays.asList(testPost);
        when(postRepository.findByAuthorContainingIgnoreCaseOrderByCreatedAtDesc("テストユーザー"))
            .thenReturn(expectedPosts);

        // When
        List<Post> result = postService.searchByAuthor("テストユーザー");

        // Then
        assertEquals(expectedPosts.size(), result.size());
        verify(postRepository, times(1))
            .findByAuthorContainingIgnoreCaseOrderByCreatedAtDesc("テストユーザー");
    }

    @Test
    void existsById_投稿の存在確認() {
        // Given
        when(postRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = postService.existsById(1L);

        // Then
        assertTrue(result);
        verify(postRepository, times(1)).existsById(1L);
    }

    @Test
    void getPostCount_投稿数を取得() {
        // Given
        when(postRepository.count()).thenReturn(5L);

        // When
        long result = postService.getPostCount();

        // Then
        assertEquals(5L, result);
        verify(postRepository, times(1)).count();
    }
}
