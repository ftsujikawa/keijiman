package com.example.controller;

import com.example.entity.User;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * ユーザー登録フォーム表示
     */
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "users/register";
    }
    
    /**
     * ユーザー登録処理
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute User user, 
                             BindingResult bindingResult, 
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "users/register";
        }
        
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "ユーザー登録が完了しました。ログインしてください。");
            return "redirect:/users/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users/register";
        }
    }
    
    /**
     * ログインフォーム表示
     */
    @GetMapping("/login")
    public String showLoginForm(HttpSession session) {
        // 既にログイン済みの場合はトップページにリダイレクト
        if (userService.isLoggedIn(session)) {
            return "redirect:/";
        }
        return "users/login";
    }
    
    /**
     * ログイン処理
     */
    @PostMapping("/login")
    public String login(@RequestParam String username, 
                       @RequestParam String password, 
                       HttpSession session, 
                       RedirectAttributes redirectAttributes) {
        try {
            userService.login(username, password, session);
            redirectAttributes.addFlashAttribute("successMessage", "ログインしました。");
            return "redirect:/";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users/login";
        }
    }
    
    /**
     * ログアウト処理
     */
    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        userService.logout(session);
        redirectAttributes.addFlashAttribute("successMessage", "ログアウトしました。");
        return "redirect:/";
    }
    
    /**
     * ユーザープロフィール表示
     */
    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        User currentUser = userService.getCurrentUser(session);
        model.addAttribute("user", currentUser);
        return "users/profile";
    }
    
    /**
     * ユーザープロフィール編集フォーム表示
     */
    @GetMapping("/profile/edit")
    public String showEditProfileForm(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        User currentUser = userService.getCurrentUser(session);
        model.addAttribute("user", currentUser);
        return "users/edit-profile";
    }
    
    /**
     * ユーザープロフィール更新処理
     */
    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute User user, 
                              BindingResult bindingResult, 
                              HttpSession session, 
                              RedirectAttributes redirectAttributes) {
        if (!userService.isLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です。");
            return "redirect:/users/login";
        }
        
        if (bindingResult.hasErrors()) {
            return "users/edit-profile";
        }
        
        try {
            User currentUser = userService.getCurrentUser(session);
            User updatedUser = userService.updateUser(currentUser.getId(), user);
            // セッションの情報も更新
            session.setAttribute("currentUser", updatedUser);
            redirectAttributes.addFlashAttribute("successMessage", "プロフィールを更新しました。");
            return "redirect:/users/profile";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users/profile/edit";
        }
    }
}
