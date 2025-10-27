package com.example.hoangyenbakery.service;


import com.example.hoangyenbakery.entity.Roles;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    Optional<Roles> findByName(String name);

    ServiceResult<Page<Roles>> findAllRoles(int page, int size);
}
