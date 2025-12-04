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
    List<Recipe> findByIsDeletedFalseAndStatusAndProductCodeIn(String status,Collection<String> productCodes);

    Page<Recipe> findByIsDeletedFalseAndStatus(String status, Pageable pageable);

    Optional<Recipe> findByIsDeletedFalseAndRecipeId(Long recipeId);
    Optional<Recipe> findByIsDeletedFalseAndProductCodeAndStatus(String productCode,String status);
    Optional<Recipe> findByIsDeletedFalseAndNameAndStatus(String name,String status);
    Optional<Recipe> findByIsDeletedFalseAndRecipeCodeAndStatus(String recipeCode,String status);

}
