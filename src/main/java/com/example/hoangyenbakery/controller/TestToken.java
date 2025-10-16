package com.example.hoangyenbakery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestToken {

    @GetMapping("/test")
    public ResponseEntity<String> testToken(){
        return ResponseEntity.ok().body("test");
    }
}
