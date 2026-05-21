package com.example.bada.controller;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BeforeLoginController {
    @GetMapping("/index")
    public String stronaGlowna() {
        return "index";
    }
}
