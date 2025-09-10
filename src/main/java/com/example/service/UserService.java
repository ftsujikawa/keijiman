package com.example.service;

import com.example.entity.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 全ユーザーを取得
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * IDでユーザーを取得
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * ユーザー名でユーザーを取得
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * ユーザー登録
     */
    public User registerUser(User user) {
        // ユーザー名の重複チェック
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("このユーザー名は既に使用されています");
        }
        
        // パスワードのハッシュ化（実際の実装では暗号化が必要）
        // 今回は簡単のため平文で保存
        return userRepository.save(user);
    }
    
    /**
     * ユーザー認証
     */
    public boolean authenticateUser(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            // 実際の実装ではパスワードのハッシュ値と比較
            return user.get().getPassword().equals(password);
        }
        return false;
    }
    
    /**
     * ログイン処理
     */
    public User login(String username, String password, HttpSession session) {
        if (authenticateUser(username, password)) {
            User user = getUserByUsername(username).get();
            session.setAttribute("currentUser", user);
            return user;
        }
        throw new RuntimeException("ユーザー名またはパスワードが正しくありません");
    }
    
    /**
     * ログアウト処理
     */
    public void logout(HttpSession session) {
        session.removeAttribute("currentUser");
        session.invalidate();
    }
    
    /**
     * 現在ログイン中のユーザーを取得
     */
    public User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }
    
    /**
     * ログイン状態の確認
     */
    public boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("currentUser") != null;
    }
    
    /**
     * ユーザー更新
     */
    public User updateUser(Long id, User updatedUser) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setDisplayName(updatedUser.getDisplayName());
            // パスワード更新の場合
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                user.setPassword(updatedUser.getPassword());
            }
            return userRepository.save(user);
        }
        throw new RuntimeException("ユーザーが見つかりません");
    }
    
    /**
     * ユーザー削除
     */
    public void deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("ユーザーが見つかりません");
        }
    }
    
    /**
     * ユーザー数を取得
     */
    public long getUserCount() {
        return userRepository.count();
    }
}
