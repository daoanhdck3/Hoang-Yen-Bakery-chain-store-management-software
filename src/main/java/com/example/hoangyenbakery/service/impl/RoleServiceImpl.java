package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.repository.RoleRepository;
import com.example.hoangyenbakery.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public Optional<Roles> findByName(String name) {
        return roleRepository.findByName(name);
    }
}
