package com.example.repository;

import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * ユーザー名でユーザーを検索
     */
    Optional<User> findByUsername(String username);
    
    /**
     * ユーザー名の存在確認
     */
    boolean existsByUsername(String username);
    
    /**
     * 表示名でユーザーを検索
     */
    Optional<User> findByDisplayName(String displayName);
}
