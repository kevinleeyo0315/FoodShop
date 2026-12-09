package com.demo.controller;

import com.demo.entity.User;
import com.demo.repository.MemberRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/member")
public class MemberController {
    private final MemberRepository memberRepository;
    private final BCryptPasswordEncoder encoder;

    public MemberController(MemberRepository memberRepository, BCryptPasswordEncoder encoder){
        this.memberRepository=memberRepository;
        this.encoder=encoder;
    }

    @GetMapping("/login") public String loginPage(){return "member/login";}

    @PostMapping("/login")
    // 功能：驗證登入資料。
    public String login(@RequestParam String username,@RequestParam String password,HttpSession session,Model model){
        User m=memberRepository.findByUsername(username).orElse(null);
        if(m!=null&&encoder.matches(password,m.getPassword())){
            session.setAttribute("loginMember",m);
            return "redirect:/";
        }
        model.addAttribute("error","帳號或密碼錯誤");
        return "member/login";
    }

    @GetMapping("/register")
    // 功能：建立新使用者帳號。
    public String registerPage(Model model){
        model.addAttribute("member",new User());
        return "member/register";
    }

    @PostMapping("/register")
    // 功能：建立新使用者帳號。
    public String register(@ModelAttribute User m,Model model){
        if(memberRepository.existsByUsername(m.getUsername())){
            model.addAttribute("error","此帳號已存在");
            return "member/register";
        }
        m.setPassword(encoder.encode(m.getPassword()));
        memberRepository.save(m); // CREATE
        return "redirect:/member/login?registered=1";
    }

    @GetMapping("/center")
    // 功能：執行「center」這個步驟並回傳處理結果。
    public String center(HttpSession s,Model model){
        User m=(User)s.getAttribute("loginMember");
        if(m==null)return "redirect:/member/login";
        model.addAttribute("member",memberRepository.findById(m.getId()).orElse(null)); // READ
        return "member/center";
    }

    @GetMapping("/edit")
    // 功能：執行「edit」這個步驟並回傳處理結果。
    public String edit(HttpSession s,Model model){
        User m=(User)s.getAttribute("loginMember");
        if(m==null)return "redirect:/member/login";
        model.addAttribute("member",memberRepository.findById(m.getId()).orElse(null));
        return "member/edit";
    }

    @PostMapping("/edit")
    // 功能：更新既有資料。
    public String update(@ModelAttribute User form,HttpSession s){
        User login=(User)s.getAttribute("loginMember");
        if(login==null)return "redirect:/member/login";

        User current=memberRepository.findById(login.getId()).orElseThrow();
        current.setName(form.getName());
        current.setAddress(form.getAddress());
        current.setPhone(form.getPhone());
        User saved=memberRepository.save(current); // UPDATE
        s.setAttribute("loginMember",saved);
        return "redirect:/member/center";
    }

    @PostMapping("/delete")
    // 功能：刪除指定資料。
    public String delete(HttpSession s){
        User login=(User)s.getAttribute("loginMember");
        if(login!=null){
            memberRepository.deleteById(login.getId()); // DELETE
            s.invalidate();
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    // 功能：登出並清除登入資訊。
    public String logout(HttpSession s){s.invalidate();return "redirect:/";}
}
