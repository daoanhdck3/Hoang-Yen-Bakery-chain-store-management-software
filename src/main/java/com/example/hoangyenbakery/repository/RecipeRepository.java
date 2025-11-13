package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByIsDeletedFalseAndProductCodeIn(Collection<String> productCodes);

    Page<Recipe> findByIsDeletedFalse(Pageable pageable);

    Optional<Recipe> findByIsDeletedFalseAndRecipeId(Long recipeId);
    Optional<Recipe> findByIsDeletedFalseAndProductCode(String productCode);
    Optional<Recipe> findByIsDeletedFalseAndName(String name);
    Optional<Recipe> findByIsDeletedFalseAndRecipeCode(String recipeCode);

}
