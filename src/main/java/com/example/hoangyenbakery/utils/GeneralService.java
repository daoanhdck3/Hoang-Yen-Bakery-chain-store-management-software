package com.example.hoangyenbakery.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

@Service
public class GeneralService {
    @PersistenceContext
    private EntityManager entityManager;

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
}
