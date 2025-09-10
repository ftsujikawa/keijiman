package com.example.controller;

import com.example.entity.Post;
import com.example.entity.User;
import com.example.service.PostService;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/")
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 掲示板のトップページ（投稿一覧）
     */
    @GetMapping
    public String index(Model model, @RequestParam(required = false) String keyword, HttpSession session) {
        List<Post> posts;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            posts = postService.searchByKeyword(keyword.trim());
            model.addAttribute("keyword", keyword);
        } else {
            posts = postService.getAllPosts();
        }
        
        model.addAttribute("posts", posts);
        model.addAttribute("postCount", postService.getPostCount());
        
        // ログイン状態とユーザー情報をモデルに追加
        User currentUser = userService.getCurrentUser(session);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isLoggedIn", userService.isLoggedIn(session));
        
        return "index";
    }
    
    /**
     * 新規投稿フォーム表示
     */
    @GetMapping("/new")
    public String newPost(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "投稿するにはログインが必要です。");
            return "redirect:/users/login";
        }
        
        model.addAttribute("post", new Post());
        User currentUser = userService.getCurrentUser(session);
        model.addAttribute("currentUser", currentUser);
        return "new";
    }
    
    /**
     * 新規投稿作成処理
     */
    @PostMapping("/posts")
    public String createPost(@Valid @ModelAttribute Post post, 
                           BindingResult bindingResult, 
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "投稿するにはログインが必要です。");
            return "redirect:/users/login";
        }
        
        if (bindingResult.hasErrors()) {
            return "new";
        }
        
        try {
            User currentUser = userService.getCurrentUser(session);
            postService.createPost(post, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "投稿が正常に作成されました。");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "投稿の作成に失敗しました。");
        }
        
        return "redirect:/";
    }
    
    /**
     * 投稿詳細表示
     */
    @GetMapping("/posts/{id}")
    public String showPost(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Optional<Post> post = postService.getPostById(id);
        
        if (post.isPresent()) {
            model.addAttribute("post", post.get());
            
            // ログイン状態とユーザー情報をモデルに追加
            User currentUser = userService.getCurrentUser(session);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("isLoggedIn", userService.isLoggedIn(session));
            
            // 投稿の所有者かどうかを確認
            boolean isOwner = postService.isPostOwner(id, currentUser);
            model.addAttribute("isOwner", isOwner);
            
            return "show";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "指定された投稿が見つかりません。");
            return "redirect:/";
        }
    }
    
    /**
     * 投稿編集フォーム表示
     */
    @GetMapping("/posts/{id}/edit")
    public String editPost(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        User currentUser = userService.getCurrentUser(session);
        if (!postService.isPostOwner(id, currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "自分の投稿のみ編集できます。");
            return "redirect:/posts/" + id;
        }
        
        Optional<Post> post = postService.getPostById(id);
        
        if (post.isPresent()) {
            model.addAttribute("post", post.get());
            model.addAttribute("currentUser", currentUser);
            return "edit";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "指定された投稿が見つかりません。");
            return "redirect:/";
        }
    }
    
    /**
     * 投稿更新処理
     */
    @PostMapping("/posts/{id}")
    public String updatePost(@PathVariable Long id, 
                           @Valid @ModelAttribute Post post, 
                           BindingResult bindingResult,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        User currentUser = userService.getCurrentUser(session);
        if (!postService.isPostOwner(id, currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "自分の投稿のみ編集できます。");
            return "redirect:/posts/" + id;
        }
        
        if (bindingResult.hasErrors()) {
            post.setId(id); // IDを設定し直す
            return "edit";
        }
        
        try {
            postService.updatePost(id, post);
            redirectAttributes.addFlashAttribute("successMessage", "投稿が正常に更新されました。");
            return "redirect:/posts/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "投稿の更新に失敗しました。");
            return "redirect:/posts/" + id + "/edit";
        }
    }
    
    /**
     * 投稿削除処理
     */
    @PostMapping("/posts/{id}/delete")
    public String deletePost(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        User currentUser = userService.getCurrentUser(session);
        if (!postService.isPostOwner(id, currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "自分の投稿のみ削除できます。");
            return "redirect:/posts/" + id;
        }
        
        try {
            postService.deletePost(id);
            redirectAttributes.addFlashAttribute("successMessage", "投稿が正常に削除されました。");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "投稿の削除に失敗しました。");
        }
        
        return "redirect:/";
    }
}
