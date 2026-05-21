package com.example.bada;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@SpringBootApplication
@Controller
public class BadaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BadaApplication.class, args);
    }
    
    @GetMapping("/")
    public String index(
            @RequestParam(value = "name", defaultValue = "World") String name,
            Model model
    ) {
        model.addAttribute("name", name);
        return "index";
    }
}
