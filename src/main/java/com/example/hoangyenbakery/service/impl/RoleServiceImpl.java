package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.RoleRepository;
import com.example.hoangyenbakery.service.RoleService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Optional<Roles> findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    public ServiceResult<Page<Roles>> findAllRoles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Roles> list = roleRepository.findAll(pageable);
        return ServiceResult.success(list, "Get all roles successfully");
    }

}
