package com.example.productivity_app;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeRedirectController {

    @GetMapping({"/", "/index.html"})
    public String redirectToVercel() {
        return "redirect:https://studenlockin.vercel.app";
    }
}
