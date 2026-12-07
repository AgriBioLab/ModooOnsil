package kr.swdl.modooonsil.member.controller;

import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberController {

    @GetMapping("/login")
    public String login() {
        return "forward:/member/login.html";
    }

    @GetMapping("/signup")
    public String signup() {
        return "forward:/member/signup.html";
    }

    @GetMapping("/mypage")
    public String mypage(@AuthenticationPrincipal CustomUserDetails user) {
        if (user == null) {
            return "redirect:/login";
        }
        return "forward:/member/mypage.html";
    }
}
