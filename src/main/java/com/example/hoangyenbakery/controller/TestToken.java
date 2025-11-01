package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.service.UserService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class TestToken {

    private final ApproveMatrixService approveMatrixService;
    private final JwtService jwtService;
    private final UserService userService;

    @GetMapping("/test")
    public ResponseEntity<String> testToken(){
        return ResponseEntity.ok().body("test");
    }

    @GetMapping("/create")
    public void createApproveRequest(@RequestHeader("Authorization") String authHeader){
        User user = userService.findByUsername(jwtService.extractUsername(authHeader.substring(7)));
        Applications applications = new Applications();
//        approveMatrixService.createRequest(applications,authHeader, ModuleCode.POS);
    }
}
