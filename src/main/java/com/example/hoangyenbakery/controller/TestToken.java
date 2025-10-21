package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.service.UserService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestToken {

    @Autowired
    private ApproveMatrixService approveMatrixService;

    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public ResponseEntity<String> testToken(){
        return ResponseEntity.ok().body("test");
    }

    @GetMapping("/create")
    public void createApproveRequest(@RequestHeader("Authorization") String authHeader){
        User user = userService.findByUsername(jwtService.extractUsername(authHeader.substring(7)));
        Applications applications = new Applications();
        approveMatrixService.createRequest(applications,user.getId(), ModuleCode.POS);
    }
}
