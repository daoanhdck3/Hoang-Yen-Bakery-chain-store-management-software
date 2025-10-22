package com.example.hoangyenbakery.utils;

import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class GeneralService {
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    private UserRepository userRepository;

    public String generateEmployeeCode(String prefix) {
        String sequenceName = switch (prefix.toUpperCase()) {
            case "WH" -> "seq_employee_wh";
            case "POS" -> "seq_employee_pos";
            case "PO" -> "seq_employee_po";
            default -> throw new IllegalArgumentException("Invalid prefix: " + prefix);
        };

        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('" + sequenceName + "')")
                .getSingleResult()).longValue();

        return prefix + String.format("%06d", nextVal);
    }

    public User getCurrentUser(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails user = (UserDetails) auth.getPrincipal();

        return userRepository.findByUsername(user.getUsername()).orElseThrow(() -> new NotFound("Get User from token is invalid"));
    }
}
