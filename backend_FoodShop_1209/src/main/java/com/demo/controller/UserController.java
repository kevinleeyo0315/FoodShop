package com.demo.controller;

import com.demo.entity.User;
import com.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
public class UserController {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    public UserController(UserRepository userRepository, BCryptPasswordEncoder encoder){
        this.userRepository=userRepository;
        this.encoder=encoder;
    }

    @GetMapping("/login") public String loginPage(){return "user/login";}

    @PostMapping("/login")
    // 功能：驗證登入資料。
    public String login(@RequestParam String username,@RequestParam String password,HttpSession session,Model model){
        User m=userRepository.findByUsername(username).orElse(null);
        if(m!=null&&encoder.matches(password,m.getPassword())){
            session.setAttribute("loginUser",m);
            return "redirect:/";
        }
        model.addAttribute("error","帳號或密碼錯誤");
        return "user/login";
    }

    @GetMapping("/register")
    // 功能：建立新使用者帳號。
    public String registerPage(Model model){
        model.addAttribute("user",new User());
        return "user/register";
    }

    @PostMapping("/register")
    // 功能：建立新使用者帳號。
    public String register(@ModelAttribute User m,Model model){
        if(userRepository.existsByUsername(m.getUsername())){
            model.addAttribute("error","此帳號已存在");
            return "user/register";
        }
        m.setPassword(encoder.encode(m.getPassword()));
        userRepository.save(m); // CREATE
        return "redirect:/user/login?registered=1";
    }

    @GetMapping("/center")
    // 功能：執行「center」這個步驟並回傳處理結果。
    public String center(HttpSession s,Model model){
        User m=(User)s.getAttribute("loginUser");
        if(m==null)return "redirect:/user/login";
        model.addAttribute("user",userRepository.findById(m.getId()).orElse(null)); // READ
        return "user/center";
    }

    @GetMapping("/edit")
    // 功能：執行「edit」這個步驟並回傳處理結果。
    public String edit(HttpSession s,Model model){
        User m=(User)s.getAttribute("loginUser");
        if(m==null)return "redirect:/user/login";
        model.addAttribute("user",userRepository.findById(m.getId()).orElse(null));
        return "user/edit";
    }

    @PostMapping("/edit")
    // 功能：更新既有資料。
    public String update(@ModelAttribute User form,HttpSession s){
        User login=(User)s.getAttribute("loginUser");
        if(login==null)return "redirect:/user/login";

        User current=userRepository.findById(login.getId()).orElseThrow();
        current.setName(form.getName());
        current.setAddress(form.getAddress());
        current.setPhone(form.getPhone());
        User saved=userRepository.save(current); // UPDATE
        s.setAttribute("loginUser",saved);
        return "redirect:/user/center";
    }

    @PostMapping("/delete")
    // 功能：刪除指定資料。
    public String delete(HttpSession s){
        User login=(User)s.getAttribute("loginUser");
        if(login!=null){
            userRepository.deleteById(login.getId()); // DELETE
            s.invalidate();
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    // 功能：登出並清除登入資訊。
    public String logout(HttpSession s){s.invalidate();return "redirect:/";}
}
