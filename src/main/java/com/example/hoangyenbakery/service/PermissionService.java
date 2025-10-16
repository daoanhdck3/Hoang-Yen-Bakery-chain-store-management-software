package com.example.hoangyenbakery.service;


import com.example.hoangyenbakery.entity.Permissions;

import java.util.List;
import java.util.Optional;

public interface PermissionService {
    Optional<Permissions> findPermissionsByName(String name);

    List<Permissions> findPermissionsByName(List<String> name);
}
