package com.example.bada.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorController {

    @GetMapping("/brak-uprawnien")
    public String brakUprawnien() {
        return "403";
    }
}