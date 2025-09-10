package com.example.repository;

import com.example.entity.Post;
import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    // 作成日時の降順で全ての投稿を取得
    List<Post> findAllByOrderByCreatedAtDesc();
    
    // タイトルで検索（部分一致）
    List<Post> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
    
    // 投稿者名で検索（部分一致）
    List<Post> findByAuthorContainingIgnoreCaseOrderByCreatedAtDesc(String author);
    
    // タイトルまたは内容で検索（部分一致）
    @Query("SELECT p FROM Post p WHERE " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY p.createdAt DESC")
    List<Post> findByTitleOrContentContainingIgnoreCase(@Param("keyword") String keyword);
    
    // ユーザーの投稿一覧を取得（作成日時の降順）
    List<Post> findByUserOrderByCreatedAtDesc(User user);
}
