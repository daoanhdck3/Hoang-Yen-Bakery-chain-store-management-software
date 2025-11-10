package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.RecipeDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeDetailRepository extends JpaRepository<RecipeDetail, Long> {

    List<RecipeDetail> findByRecipeIdIn(Collection<Long> recipeIds);

    List<RecipeDetail> findByRecipeId(Long recipeIds );

    List<RecipeDetail> findByIsDeletedIsFalseAndRecipeDetailIdIn(Collection<Long> recipeDetailIds);
}
