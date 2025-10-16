package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Permissions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permissions, Long> {
    Optional<Permissions> findPermissionsByName(String name);

    List<Permissions> findByNameIn(List<String> names);
}
