package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByIsDeletedFalseAndProductIdIn(Collection<Long> productIds);
}
