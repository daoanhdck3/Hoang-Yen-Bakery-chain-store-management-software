package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Permissions;
import com.example.hoangyenbakery.repository.PermissionRepository;
import com.example.hoangyenbakery.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public Optional<Permissions> findPermissionsByName(String name) {
        return permissionRepository.findPermissionsByName(name);
    }

    @Override
    public List<Permissions> findPermissionsByName(List<String> name) {
        return permissionRepository.findByNameIn(name);
    }


}
