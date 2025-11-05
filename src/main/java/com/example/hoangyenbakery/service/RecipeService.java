package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Recipe;
import com.example.hoangyenbakery.entity.dto.request.CreateRecipeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateRecipeReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface RecipeService {
    ServiceResult<Page<Recipe>> findAllRecipes(int page, int size);
    ServiceResult<Recipe> findByRecipeId(Long recipeId);
    ServiceResult<Recipe> findByProductCode(String productCode);
    ServiceResult<Recipe> findByName(String name);
    ServiceResult<Recipe> findByRecipeCode(String recipeCode);

    ServiceResult<Recipe> createRecipe(CreateRecipeReq recipe);
    ServiceResult<Recipe> updateRecipe(Long recipeId, UpdateRecipeReq recipe);
    ServiceResult<String> deleteRecipe(Long recipeId);
}
