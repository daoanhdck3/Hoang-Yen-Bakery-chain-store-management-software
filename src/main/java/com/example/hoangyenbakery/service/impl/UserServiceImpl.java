package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.repository.UserRepository;
import com.example.hoangyenbakery.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
