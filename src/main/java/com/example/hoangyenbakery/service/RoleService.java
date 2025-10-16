package com.example.hoangyenbakery.service;


import com.example.hoangyenbakery.entity.Roles;

import java.util.Optional;

public interface RoleService {
    Optional<Roles> findByName(String name);
}
