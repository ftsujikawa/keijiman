package com.example.integration;

import com.example.entity.Post;
import com.example.repository.PostRepository;
import com.example.service.PostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
public class PostIntegrationTest {

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    private Post testPost;

    @BeforeEach
    void setUp() {
        // テストデータをクリア
        postRepository.deleteAll();
        
        // テスト用の投稿を作成
        testPost = new Post();
        testPost.setTitle("統合テスト投稿");
        testPost.setAuthor("統合テストユーザー");
        testPost.setContent("これは統合テストの投稿内容です。");
    }

    @Test
    void 投稿の作成から削除まで一連の流れをテスト() {
        // 1. 投稿作成
        Post createdPost = postService.createPost(testPost);
        assertNotNull(createdPost.getId());
        assertEquals(testPost.getTitle(), createdPost.getTitle());

        // 2. 投稿取得
        Optional<Post> retrievedPost = postService.getPostById(createdPost.getId());
        assertTrue(retrievedPost.isPresent());
        assertEquals(createdPost.getTitle(), retrievedPost.get().getTitle());

        // 3. 投稿更新
        Post updateData = new Post();
        updateData.setTitle("更新されたタイトル");
        updateData.setAuthor("更新されたユーザー");
        updateData.setContent("更新された内容");

        Post updatedPost = postService.updatePost(createdPost.getId(), updateData);
        assertEquals("更新されたタイトル", updatedPost.getTitle());
        assertEquals("更新されたユーザー", updatedPost.getAuthor());

        // 4. 投稿削除
        postService.deletePost(createdPost.getId());
        Optional<Post> deletedPost = postService.getPostById(createdPost.getId());
        assertFalse(deletedPost.isPresent());
    }

    @Test
    void 複数投稿の検索機能をテスト() {
        // テストデータを複数作成
        Post post1 = new Post();
        post1.setTitle("Java入門");
        post1.setAuthor("プログラマーA");
        post1.setContent("Javaの基本について説明します。");

        Post post2 = new Post();
        post2.setTitle("Spring Boot入門");
        post2.setAuthor("プログラマーB");
        post2.setContent("Spring Bootの使い方を解説します。");

        Post post3 = new Post();
        post3.setTitle("データベース設計");
        post3.setAuthor("プログラマーA");
        post3.setContent("効率的なデータベース設計について。");

        postService.createPost(post1);
        postService.createPost(post2);
        postService.createPost(post3);

        // タイトル検索テスト
        List<Post> javaResults = postService.searchByTitle("Java");
        assertEquals(1, javaResults.size());
        assertEquals("Java入門", javaResults.get(0).getTitle());

        // 投稿者検索テスト
        List<Post> authorResults = postService.searchByAuthor("プログラマーA");
        assertEquals(2, authorResults.size());

        // キーワード検索テスト
        List<Post> keywordResults = postService.searchByKeyword("入門");
        assertEquals(2, keywordResults.size());

        // 全投稿取得テスト
        List<Post> allPosts = postService.getAllPosts();
        assertEquals(3, allPosts.size());

        // 投稿数確認テスト
        long postCount = postService.getPostCount();
        assertEquals(3L, postCount);
    }

    @Test
    void 存在しない投稿の操作で例外が発生することをテスト() {
        // 存在しないIDでの取得
        Optional<Post> nonExistentPost = postService.getPostById(999L);
        assertFalse(nonExistentPost.isPresent());

        // 存在しないIDでの更新
        Post updateData = new Post();
        updateData.setTitle("更新テスト");
        
        assertThrows(RuntimeException.class, () -> {
            postService.updatePost(999L, updateData);
        });

        // 存在しないIDでの削除
        assertThrows(RuntimeException.class, () -> {
            postService.deletePost(999L);
        });

        // 存在確認
        assertFalse(postService.existsById(999L));
    }
}
