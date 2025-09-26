package com.example.imagelabeling.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

/**
 * 웰컴 페이지 컨트롤러
 * 루트 경로(/)에서 테스트 페이지로 리다이렉트
 */
@Controller
public class WelcomeController {
    
    /**
     * 루트 경로에서 테스트 페이지로 리다이렉트
     */
    @GetMapping("/")
    public RedirectView welcome() {
        return new RedirectView("/test.html");
    }
    
    /**
     * 에러 페이지 처리
     */
    @GetMapping("/error")
    public RedirectView error() {
        return new RedirectView("/test.html");
    }
}
