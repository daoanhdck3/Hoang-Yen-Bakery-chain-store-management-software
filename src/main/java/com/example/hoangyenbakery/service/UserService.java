package com.example.hoangyenbakery.service;


import com.example.hoangyenbakery.entity.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    User findByUsername(String username);
}
