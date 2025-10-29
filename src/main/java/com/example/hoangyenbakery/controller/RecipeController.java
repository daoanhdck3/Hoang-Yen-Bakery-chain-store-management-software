package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Recipe;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Recipe>>> getAllRecipes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<Recipe>> result = recipeService.findAllRecipes(page, size);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Recipe>> getRecipeById(@PathVariable Long id) {
        ServiceResult<Recipe> result = recipeService.findByRecipeId(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/product-code/{code}")
    public ResponseEntity<ApiResponse<Recipe>> getByProductCode(@PathVariable String code) {
        ServiceResult<Recipe> result = recipeService.findByProductCode(code);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<Recipe>> getByName(@PathVariable String name) {
        ServiceResult<Recipe> result = recipeService.findByName(name);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/code/{recipeCode}")
    public ResponseEntity<ApiResponse<Recipe>> getByRecipeCode(@PathVariable String recipeCode) {
        ServiceResult<Recipe> result = recipeService.findByRecipeCode(recipeCode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Recipe>> createRecipe(@RequestBody Recipe recipe) {
        ServiceResult<Recipe> result = recipeService.createRecipe(recipe);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Recipe>> updateRecipe(@PathVariable Long id, @RequestBody Recipe recipe) {
        ServiceResult<Recipe> result = recipeService.updateRecipe(id, recipe);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteRecipe(@PathVariable Long id) {
        ServiceResult<String> result = recipeService.deleteRecipe(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
