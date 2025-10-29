package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.Recipe;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.RecipeRepository;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class RecipeServiceImpl implements RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ProductCodeService productCodeService;

    @Override
    public ServiceResult<Page<Recipe>> findAllRecipes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("recipeId").descending());
        Page<Recipe> recipes = recipeRepository.findByIsDeletedFalse(pageable);

        return ServiceResult.success(recipes, "Get All Recipes Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByRecipeId(Long recipeId) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndRecipeId(recipeId)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByProductCode(String productCode) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndProductCode(productCode)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByName(String name) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndName(name)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByRecipeCode(String recipeCode) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndRecipeCode(recipeCode)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));

        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> createRecipe(Recipe recipe) {
        ProductCode productCode = productCodeService.findByProductCode(recipe.getProductCode()).getData();
        if (findByRecipeCode(recipe.getRecipeCode()) != null) throw  new ResourceExistException("Recipe Already Exist");

        Recipe newRecipe = Recipe.builder()
                .productCode(productCode.getProductCode())
                .name(recipe.getName())
                .recipeCode(recipe.getRecipeCode())
                .build();
        recipeRepository.save(newRecipe);

        return ServiceResult.success(newRecipe, "Create Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> updateRecipe(Long recipeId, Recipe recipe) {
        ServiceResult<Recipe> serviceResult = findByRecipeId(recipeId);

        Recipe recipeExist = serviceResult.getData();

        findByRecipeCode(recipe.getRecipeCode());
        recipeExist.setRecipeCode(recipe.getRecipeCode());
        recipeExist.setName(recipe.getName());
        recipeExist.setUpdatedAt(recipe.getUpdatedAt());

        recipeRepository.save(recipeExist);
        return  serviceResult.success(recipeExist, "Update Recipe Successfully");
    }

    @Override
    public ServiceResult<String> deleteRecipe(Long recipeId) {
        ServiceResult<Recipe> serviceResult = findByRecipeId(recipeId);

        Recipe recipeExist = serviceResult.getData();

        recipeExist.setIsDeleted(true);

        recipeRepository.save(recipeExist);
        return ServiceResult.deleteSuccess("Delete Recipe Successfully");
    }
}
