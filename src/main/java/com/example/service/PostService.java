package com.example.service;

import com.example.entity.Post;
import com.example.entity.User;
import com.example.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    /**
     * 全ての投稿を取得（作成日時の降順）
     */
    public List<Post> getAllPosts() {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        System.out.println("Retrieved " + posts.size() + " posts from database");
        return posts;
    }
    
    /**
     * IDで投稿を取得
     */
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }
    
    /**
     * 新しい投稿を作成
     */
    public Post createPost(Post post) {
        System.out.println("Creating post: " + post.getTitle() + " by " + post.getAuthor());
        Post savedPost = postRepository.save(post);
        System.out.println("Saved post with ID: " + savedPost.getId());
        return savedPost;
    }
    
    /**
     * ユーザー付きで新しい投稿を作成
     */
    public Post createPost(Post post, User user) {
        post.setUser(user);
        // 投稿者名をユーザーの表示名に設定
        post.setAuthor(user.getDisplayName());
        System.out.println("Creating post: " + post.getTitle() + " by " + post.getAuthor());
        Post savedPost = postRepository.save(post);
        System.out.println("Saved post with ID: " + savedPost.getId());
        return savedPost;
    }
    
    /**
     * 投稿を更新
     */
    public Post updatePost(Long id, Post updatedPost) {
        Optional<Post> existingPost = postRepository.findById(id);
        if (existingPost.isPresent()) {
            Post post = existingPost.get();
            post.setTitle(updatedPost.getTitle());
            post.setAuthor(updatedPost.getAuthor());
            post.setContent(updatedPost.getContent());
            return postRepository.save(post);
        }
        throw new RuntimeException("投稿が見つかりません。ID: " + id);
    }
    
    /**
     * 投稿を削除
     */
    public void deletePost(Long id) {
        if (postRepository.existsById(id)) {
            postRepository.deleteById(id);
        } else {
            throw new RuntimeException("投稿が見つかりません。ID: " + id);
        }
    }
    
    /**
     * タイトルで検索
     */
    public List<Post> searchByTitle(String title) {
        return postRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(title);
    }
    
    /**
     * 投稿者名で検索
     */
    public List<Post> searchByAuthor(String author) {
        return postRepository.findByAuthorContainingIgnoreCaseOrderByCreatedAtDesc(author);
    }
    
    /**
     * タイトルまたは内容でキーワード検索
     */
    public List<Post> searchByKeyword(String keyword) {
        return postRepository.findByTitleOrContentContainingIgnoreCase(keyword);
    }
    
    /**
     * 投稿の存在確認
     */
    public boolean existsById(Long id) {
        return postRepository.existsById(id);
    }
    
    /**
     * 投稿数を取得
     */
    public long getPostCount() {
        return postRepository.count();
    }
    
    /**
     * ユーザーが投稿の所有者かどうかを確認
     */
    public boolean isPostOwner(Long postId, User user) {
        if (user == null) {
            return false;
        }
        Optional<Post> post = postRepository.findById(postId);
        return post.isPresent() && post.get().getUser() != null && 
               post.get().getUser().getId().equals(user.getId());
    }
    
    /**
     * ユーザーの投稿一覧を取得
     */
    public List<Post> getPostsByUser(User user) {
        return postRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
