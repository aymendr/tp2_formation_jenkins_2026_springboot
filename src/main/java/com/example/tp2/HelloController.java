package com.example.tp2;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello Spring boot! Hello Team";
       
    }
    
}

